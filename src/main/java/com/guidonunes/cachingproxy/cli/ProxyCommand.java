package com.guidonunes.cachingproxy.cli;

import com.guidonunes.cachingproxy.config.Origin;
import com.guidonunes.cachingproxy.config.ProxyConfig;
import com.guidonunes.cachingproxy.config.RedisEndpoint;
import picocli.CommandLine;
import picocli.CommandLine.Spec;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Command;
import com.guidonunes.cachingproxy.ProxyApplication;

import java.io.IOException;
import java.net.InetSocketAddress;


import java.util.List;
import java.util.concurrent.Callable;

@Command(
        name = "caching-proxy",
        description = "Cache HTTP responses from a configured origin.",
        mixinStandardHelpOptions = true,
        version = "caching-proxy 0.1.0-SNAPSHOT"
)
public final class ProxyCommand implements Callable<Integer> {
    @Option(names = "--port", paramLabel = "N", defaultValue = "3000",
            description = "HTTP listening port. Default ${DEFAULT-VALUE}.")
    private int port;

    @Option(names = "--ttl", paramLabel = "N", defaultValue = "60",
            description = "Maximum cache TTL in seconds. Default ${DEFAULT-VALUE}.")
    private int ttlSeconds;

    @Option(names = "--origin", paramLabel = "URL",
            description = "Upstream HTTP(S) origin URL. Required for server mode.")
    private String originUrl;

    @Option(names = "--redis-host", paramLabel = "HOST", defaultValue = "localhost",
            description = "Redis hostname or IP address. Default ${DEFAULT-VALUE}.")
    private String redisHost;

    @Option(names = "--redis-port", paramLabel = "N", defaultValue = "6379",
            description = "Redis port. Default ${DEFAULT-VALUE}.")
    private int redisPort;

    @Option(names = "--bind", paramLabel = "ADDRESS", defaultValue = "127.0.0.1",
            description = "HTTP bind address. Default ${DEFAULT-VALUE}.")
    private String bindAddress;

    @Option(names = "--clear-cache", description = "Run cache maintenance and exit.")
    private boolean clearCache;


    @Spec
    private CommandSpec spec;

    @Override
    public Integer call() {
        ProxyConfig config;
        try {
            if (clearCache) {
                return runClearCache();
            }
            config = toConfig();
        } catch (IllegalArgumentException error) {
            throw new CommandLine.ParameterException(spec.commandLine(), error.getMessage(), error);
        }

        try {
            InetSocketAddress address = ProxyApplication.startForProcess(config);
            var output = spec.commandLine().getOut();
            output.printf("Listening on %s port %d%n", address.getHostString(), address.getPort());
            output.flush();
            return 0;
        } catch (IOException error) {
            spec.commandLine().getErr().printf(
                    "Could not start HTTP listener on %s port %d. %s%n",
                    config.bindAddress(), config.port(), error.getMessage());
            return 1;
        }
    }

    private int runClearCache() {
        CommandLine.ParseResult parsed = spec.commandLine().getParseResult();
        for (String option : List.of("--origin", "--port", "--bind", "--ttl")) {
            if (parsed.hasMatchedOption(option)) {
                throw new IllegalArgumentException("--clear-cache cannot be used with " + option);
            }
        }

        toRedisEndpoint();
        spec.commandLine().getErr().println("Cache clearing is unavailable in this version.");
        return 1;
    }

    ProxyConfig toConfig() {
        Origin origin = Origin.parse(originUrl);
        return new ProxyConfig(port, ttlSeconds, origin, toRedisEndpoint(), bindAddress);
    }

    private RedisEndpoint toRedisEndpoint() {
        return new RedisEndpoint(redisHost, redisPort);
    }
}