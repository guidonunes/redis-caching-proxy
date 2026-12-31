package com.guidonunes.cachingproxy;

import com.guidonunes.cachingproxy.cli.ProxyCommand;
import picocli.CommandLine;

public class Main {
    public static void main(String[] args) {
        int exitCode = commandLine().execute(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }


    static CommandLine commandLine() {
        return new CommandLine(new ProxyCommand());
    }
}