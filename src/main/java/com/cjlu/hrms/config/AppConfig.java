package com.cjlu.hrms.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Reads the small app.properties file that sits on the classpath.
 * Everything else (schema, seed data, accounts) lives in Derby, so there is nothing to configure by hand.
 */
public final class AppConfig {

    private static final Properties PROPERTIES = load();

    private AppConfig() {
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream input = AppConfig.class.getResourceAsStream("/app.properties")) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load app.properties", e);
        }
        return properties;
    }

    public static String get(String key, String fallback) {
        String value = PROPERTIES.getProperty(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public static String title() {
        return get("app.title", "Enterprise HR Management System");
    }

    public static String databaseName() {
        return get("db.name", "db/hrms");
    }

    public static String adminUsername() {
        return get("admin.username", "admin");
    }
}