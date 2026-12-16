package com.greencity.utils;

import io.restassured.path.json.JsonPath;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class Dictionary {

    private final JsonPath dictionary;

    public Dictionary(String language) {
        String path = "/i18n/" + language + ".json";

        try (InputStream input = Dictionary.class.getResourceAsStream(path)) {
            if (input == null) {
                throw new IllegalArgumentException("Dictionary not found: " + path);
            }

            String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            dictionary = new JsonPath(json);

        } catch (IOException e) {
            throw new IllegalStateException("Cannot load dictionary: " + path, e);
        }
    }

    public String get(String key) {
        String value = dictionary.getString(key);

        if (value == null) {
            throw new IllegalArgumentException("Dictionary key not found: " + key);
        }

        return value;
    }
}