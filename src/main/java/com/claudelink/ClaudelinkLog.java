package com.claudelink;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Simple logging for Claudelink mod. */
public class ClaudelinkLog {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS").withZone(ZoneId.systemDefault());

    public static void info(String msg) {
        System.out.println("[Claudelink] " + now() + " INFO: " + msg);
        System.out.flush();
    }

    public static void warn(String msg) {
        System.out.println("[Claudelink] " + now() + " WARN: " + msg);
        System.out.flush();
    }

    public static void error(String msg) {
        System.err.println("[Claudelink] " + now() + " ERROR: " + msg);
        System.err.flush();
    }

    public static void debug(String msg) {
        if (Boolean.parseBoolean(System.getProperty("claudelink.debug", "false"))) {
            System.out.println("[Claudelink] " + now() + " DEBUG: " + msg);
            System.out.flush();
        }
    }

    private static String now() {
        return FMT.format(Instant.now());
    }
}
