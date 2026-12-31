package com.guidonunes.cachingproxy.http;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProxyHandlerIT {
    @Test
    void returnsFixedResponseToLocalGet() throws IOException, InterruptedException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 16);
        try {
            server.createContext("/", new ProxyHandler());
            server.start();

            URI uri = URI.create("http://127.0.0.1:" + server.getAddress().getPort()
                    + "/products/1");
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();

            try (HttpClient client = HttpClient.newBuilder()
                    .proxy(HttpClient.Builder.NO_PROXY)
                    .connectTimeout(Duration.ofSeconds(3))
                    .build()) {
                HttpResponse<String> response =
                        client.send(request, HttpResponse.BodyHandlers.ofString());

                assertEquals(200, response.statusCode());
                assertEquals("text/plain; charset=utf-8",
                        response.headers().firstValue("Content-Type").orElseThrow());
                assertEquals("Caching Proxy\n", response.body());
            }
        } finally {
            server.stop(0);
        }
    }
}
