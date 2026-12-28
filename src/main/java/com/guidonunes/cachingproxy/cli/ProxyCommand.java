package com.guidonunes.cachingproxy.cli;

import picocli.CommandLine.Command;

@Command(
        name = "caching-proxy",
        description = "Cache HTTP responses from a configured origin.",
        mixinStandardHelpOptions = true,
        version = "caching-proxy 0.1.0-SNAPSHOT"
)
public final class ProxyCommand implements Runnable {
    @Override
    public void run() {
        System.out.println("Caching Proxy");
    }
}