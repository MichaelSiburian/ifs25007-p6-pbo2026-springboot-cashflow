package org.delcom.ifs25007springbootcashflow.adapter.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JsonTest {

    @Test
    void parsesNestedStructures() {
        Object parsed = Json.parse(" {\"a\": [1, 2.5, -3e2], \"b\": {\"c\": true, \"d\": false, \"e\": null}, \"f\": \"x\"} ");
        Map<?, ?> map = (Map<?, ?>) parsed;
        assertEquals(List.of(1.0, 2.5, -300.0), map.get("a"));
        Map<?, ?> inner = (Map<?, ?>) map.get("b");
        assertEquals(Boolean.TRUE, inner.get("c"));
        assertEquals(Boolean.FALSE, inner.get("d"));
        assertNull(inner.get("e"));
        assertEquals("x", map.get("f"));
    }

    @Test
    void parsesEmptyContainersAndScalars() {
        assertEquals(Map.of(), Json.parse("{}"));
        assertEquals(List.of(), Json.parse("[ ]"));
        assertEquals(12.0, Json.parse("12"));
        assertEquals("s", Json.parse("\"s\""));
        assertNull(Json.parse("null"));
    }

    @Test
    void parsesStringEscapes() {
        assertEquals("\" \\ / \b \f \n \r \t A", Json.parse("\"\\\" \\\\ \\/ \\b \\f \\n \\r \\t \\u0041\""));
    }

    @Test
    void rejectsMalformedJson() {
        String[] bad = {
            "", "1 x", "{a:1}", "{\"a\" 1}", "{\"a\":1 \"b\":2}", "{\"a\":1", "[1 2]", "[1,", "\"abc",
            "\"\\q\"", "\"\\u12", "tru", "x", "{\"a\":}"
        };
        for (String text : bad) {
            assertThrows(IllegalArgumentException.class, () -> Json.parse(text));
        }
    }

    @Test
    void quoteEscapesSpecialCharacters() {
        assertEquals("\"a\\\"b\\\\c\\nd\\re\\tf\\u0001g\"", Json.quote("a\"b\\c\nd\re\tf\u0001g"));
        assertEquals("\"\"", Json.quote(""));
    }
}
