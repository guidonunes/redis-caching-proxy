package com.guidonunes.cachingproxy.cli;

import com.guidonunes.cachingproxy.config.Origin;
import com.guidonunes.cachingproxy.config.ProxyConfig;
import com.guidonunes.cachingproxy.config.RedisEndpoint;
import picocli.CommandLine;
import picocli.CommandLine.Spec;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.Command;

@Command(
        name = "caching-proxy",
        description = "Cache HTTP responses from a configured origin.",
        mixinStandardHelpOptions = true,
        version = "caching-proxy 0.1.0-SNAPSHOT"
)
public final class ProxyCommand implements Runnable {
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

    @Spec
    private CommandSpec spec;

    @Override
    public void run() {
        try {
            toConfig();
        } catch (IllegalArgumentException error) {
            throw new CommandLine.ParameterException(spec.commandLine(), error.getMessage(), error);
        }
        spec.commandLine().getOut().println("Caching Proxy");
    }

    ProxyConfig toConfig() {
        Origin origin = Origin.parse(originUrl);
        RedisEndpoint redisEndpoint = new RedisEndpoint(redisHost, redisPort);
        return new ProxyConfig(port, ttlSeconds, origin, redisEndpoint, bindAddress);
    }
}