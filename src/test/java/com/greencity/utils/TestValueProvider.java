package com.greencity.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class TestValueProvider {
    Properties properties;

    public TestValueProvider() {
        try {
            FileInputStream fileInputStream = new FileInputStream("src/test/resources/config.properties");
            properties = new Properties();
            properties.load(fileInputStream);
        } catch (IOException err) {
            System.out.println(err.getMessage());
            System.out.println("Use system env");
        }
    }

    public String getBaseUIUrl() {
        return properties != null ? properties.getProperty("base.ui.url") : System.getenv("BASE_UI_URL");
    }

    public String getBaseAPIUrl() {
        return properties != null ? properties.getProperty("base.api.url") : System.getenv("BASE_API_URL");
    }

    public String getUserEmail() {
        return properties != null ? properties.getProperty("user.email") : System.getenv("USER_EMAIL");
    }

    public String getUserName() {
        return properties != null ? properties.getProperty("user.name") : System.getenv("USER_NAME");
    }

    public String getUserPassword() {
        return properties != null ? properties.getProperty("user.password") : System.getenv("USER_PASSWORD");
    }

    public String getAdminEmail() {
        return properties != null ? properties.getProperty("admin.email") : System.getenv("ADMIN_EMAIL");
    }

    public String getAdminName() {
        return properties != null ? properties.getProperty("admin.name") : System.getenv("ADMIN_NAME");
    }

    public String getAdminPassword() {
        return properties != null ? properties.getProperty("admin.password") : System.getenv("ADMIN_PASSWORD");
    }

    public String getJDBCGreenCityUsername() {
        return properties != null ? properties.getProperty("JDBCGreenCityUsername") : System.getenv("JDBC_GREENCITY_USERNAME");
    }

    public String getJDBCGreenCityPassword() {
        return properties != null ? properties.getProperty("JDBCGreenCityPassword") : System.getenv("JDBC_GREENCITY_PASSWORD");
    }

    public String getJDBCGreenCityURL() {
        return properties != null ? properties.getProperty("JDBCGreenCityURL") : System.getenv("JDBC_GREENCITY_URL");
    }

    public boolean isAuthorizedUser() {
        String value = firstNonBlank(
                System.getProperty("user.authorized"),
                System.getenv("USER_AUTHORIZED"),
                properties != null ? properties.getProperty("user.authorized") : null);
        return Boolean.parseBoolean(value);
    }

    public String getUiLanguage() {
        String language = firstNonBlank(
                System.getProperty("ui.language"),
                System.getenv("UI_LANGUAGE"),
                properties != null ? properties.getProperty("ui.language") : null);
        if (language == null) {
            return "En";
        }
        if ("en".equalsIgnoreCase(language)) {
            return "En";
        }
        if ("uk".equalsIgnoreCase(language)) {
            return "Uk";
        }
        throw new IllegalArgumentException("Supported languages: En, Uk");
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }
        return null;
    }
}
