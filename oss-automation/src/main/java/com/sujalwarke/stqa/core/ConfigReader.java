package com.sujalwarke.stqa.core;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

/**
 * Reads environment-dependent values from config/config.properties.
 * A -D system property always wins, so CI can override any value
 * without editing or committing a file.
 */
public final class ConfigReader {

    private static final Properties PROPS = new Properties();

    static {
        try (FileInputStream in = new FileInputStream("config/config.properties")) {
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException(
                "Could not load config/config.properties", e);
        }
    }

    private ConfigReader() { }

    public static String get(String key) {
        String override = System.getProperty(key);
        if (override != null && !override.isBlank()) {
            return override;
        }
        String value = PROPS.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing config key: " + key);
        }
        return value;
    }

    public static String baseUrl()   { return get("base.url"); }
    public static String browser()   { return get("browser"); }
    public static boolean headless() { return Boolean.parseBoolean(get("headless")); }

    public static Duration waitTimeout() {
        return Duration.ofSeconds(Long.parseLong(get("wait.timeout")));
    }
}
