package org.example.movie.json;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonParserTest {

    @Test
    void parsesNestedJsonObject() {
        String json = "{\"page\":1,\"results\":[{\"id\":10,\"title\":\"Dune\"}],\"ok\":true}";
        Object parsed = JsonParser.parse(json);

        Map<String, Object> root = JsonMaps.map(parsed);
        assertEquals(1, JsonMaps.integer(root, "page"));
        assertTrue((Boolean) root.get("ok"));

        List<Object> results = JsonMaps.list(root.get("results"));
        Map<String, Object> movie = JsonMaps.map(results.get(0));
        assertEquals(10, JsonMaps.integer(movie, "id"));
        assertEquals("Dune", JsonMaps.string(movie, "title"));
    }

    @Test
    void parsesEscapedTextAndNumbers() {
        String json = "{\"text\":\"line\\nnext\",\"value\":7.5,\"big\":12345678900}";
        Map<String, Object> root = JsonMaps.map(JsonParser.parse(json));

        assertEquals("line\nnext", JsonMaps.string(root, "text"));
        assertEquals(7.5, JsonMaps.decimal(root, "value"));
        assertEquals("12345678900", String.valueOf(root.get("big")));
    }
}

