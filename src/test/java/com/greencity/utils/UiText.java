package com.greencity.utils;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class UiText {
    private final Properties messages = new Properties();

    public UiText(String language) {
        String file = "Uk".equals(language) ? "i18n/ui_uk.properties" : "i18n/ui_en.properties";
        try (InputStream input = UiText.class.getClassLoader().getResourceAsStream(file)) {
            if (input == null) {
                throw new IllegalStateException("Language pack not found: " + file);
            }
            try (Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
                messages.load(reader);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read language pack: " + file, e);
        }
    }

    public String get(String key) {
        String value = messages.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing translation key: " + key);
        }
        return value;
    }
}
