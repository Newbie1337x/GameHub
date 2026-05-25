package com.gamehub.utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonParsingTest {

    @Test
    void shouldFailWhenJsonIsNotArray() {
        // This simulates a common error when an API returns an error object {} instead of an array []
        String invalidJson = "{\"error\": \"Invalid request\"}";
        
        assertThrows(JSONException.class, () -> {
            new JSONArray(invalidJson);
        });
    }

    @Test
    void shouldHandleEmptyResponse() {
        String emptyJson = "";
        assertThrows(JSONException.class, () -> {
            new JSONArray(emptyJson);
        });
    }
}
