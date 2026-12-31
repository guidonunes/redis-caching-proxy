package com.guidonunes.cachingproxy;

import com.guidonunes.cachingproxy.config.ProxyConfig;
import com.guidonunes.cachingproxy.http.ProxyHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class ProxyApplication implements AutoCloseable {
    private static final int WORKER_THREADS = 4;
    private static final int REQUEST_QUEUE_CAPACITY = 32;
    private static final int TCP_BACKLOG = 16;

    private final HttpServer server;
    private final ThreadPoolExecutor workers;

    private ProxyApplication(HttpServer server, ThreadPoolExecutor workers) {
        this.server = server;
        this.workers = workers;
    }

    public static ProxyApplication start(String bindAddress, int port) throws IOException {
        ThreadPoolExecutor workers = new ThreadPoolExecutor(
                WORKER_THREADS, WORKER_THREADS, 0, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(REQUEST_QUEUE_CAPACITY));

        HttpServer server = null;
        try {
            server = HttpServer.create(new InetSocketAddress(bindAddress, port), TCP_BACKLOG);
            server.createContext("/", new ProxyHandler());
            server.setExecutor(workers);
            server.start();
            return new ProxyApplication(server, workers);
        } catch (IOException | RuntimeException failure) {
            stop(server, workers);
            throw failure;
        }
    }

    public static InetSocketAddress startForProcess(ProxyConfig config) throws IOException {
        ProxyApplication app = start(config.bindAddress(), config.port());
        try {
            Runtime.getRuntime().addShutdownHook(new Thread(app::close, "proxy-shutdown"));
        } catch (RuntimeException failure) {
            app.close();
            throw failure;
        }
        return app.address();
    }

    public InetSocketAddress address() {
        return server.getAddress();
    }

    @Override
    public void close() {
        stop(server, workers);
    }

    private static void stop(HttpServer server, ThreadPoolExecutor workers) {
        try {
            if (server != null) {
                server.stop(0);
            }
        } finally {
            workers.shutdownNow();
        }
    }
}

