package org.example.movie.json;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonParser {
    private final String source;
    private int index;

    private JsonParser(String source) {
        this.source = source;
        this.index = 0;
    }

    public static Object parse(String json) {
        JsonParser parser = new JsonParser(json);
        Object value = parser.parseValue();
        parser.skipWhitespace();
        if (!parser.isEnd()) {
            throw new IllegalArgumentException("Unexpected trailing characters at index " + parser.index);
        }
        return value;
    }

    private Object parseValue() {
        skipWhitespace();
        if (isEnd()) {
            throw new IllegalArgumentException("Unexpected end of JSON input");
        }

        char ch = source.charAt(index);
        if (ch == '{') {
            return parseObject();
        }
        if (ch == '[') {
            return parseArray();
        }
        if (ch == '"') {
            return parseString();
        }
        if (ch == 't' || ch == 'f') {
            return parseBoolean();
        }
        if (ch == 'n') {
            return parseNull();
        }
        if (ch == '-' || Character.isDigit(ch)) {
            return parseNumber();
        }

        throw new IllegalArgumentException("Unexpected character '" + ch + "' at index " + index);
    }

    private Map<String, Object> parseObject() {
        expect('{');
        skipWhitespace();
        Map<String, Object> map = new LinkedHashMap<>();

        if (peek('}')) {
            expect('}');
            return map;
        }

        while (true) {
            skipWhitespace();
            String key = parseString();
            skipWhitespace();
            expect(':');
            Object value = parseValue();
            map.put(key, value);
            skipWhitespace();

            if (peek('}')) {
                expect('}');
                break;
            }
            expect(',');
        }

        return map;
    }

    private List<Object> parseArray() {
        expect('[');
        skipWhitespace();
        List<Object> list = new ArrayList<>();

        if (peek(']')) {
            expect(']');
            return list;
        }

        while (true) {
            list.add(parseValue());
            skipWhitespace();
            if (peek(']')) {
                expect(']');
                break;
            }
            expect(',');
        }

        return list;
    }

    private String parseString() {
        expect('"');
        StringBuilder sb = new StringBuilder();

        while (!isEnd()) {
            char ch = source.charAt(index++);
            if (ch == '"') {
                return sb.toString();
            }
            if (ch == '\\') {
                if (isEnd()) {
                    throw new IllegalArgumentException("Invalid escape sequence at index " + index);
                }
                char escaped = source.charAt(index++);
                switch (escaped) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case '/' -> sb.append('/');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> sb.append(parseUnicode());
                    default -> throw new IllegalArgumentException("Unsupported escape sequence \\" + escaped + " at index " + index);
                }
            } else {
                sb.append(ch);
            }
        }

        throw new IllegalArgumentException("Unterminated string literal");
    }

    private char parseUnicode() {
        if (index + 4 > source.length()) {
            throw new IllegalArgumentException("Invalid unicode escape at index " + index);
        }
        String hex = source.substring(index, index + 4);
        index += 4;
        try {
            return (char) Integer.parseInt(hex, 16);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid unicode escape \\u" + hex + " at index " + (index - 4));
        }
    }

    private Boolean parseBoolean() {
        if (startsWith("true")) {
            index += 4;
            return Boolean.TRUE;
        }
        if (startsWith("false")) {
            index += 5;
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Invalid boolean value at index " + index);
    }

    private Object parseNull() {
        if (!startsWith("null")) {
            throw new IllegalArgumentException("Invalid null token at index " + index);
        }
        index += 4;
        return null;
    }

    private Number parseNumber() {
        int start = index;
        if (source.charAt(index) == '-') {
            index++;
        }
        while (!isEnd() && Character.isDigit(source.charAt(index))) {
            index++;
        }
        if (!isEnd() && source.charAt(index) == '.') {
            index++;
            while (!isEnd() && Character.isDigit(source.charAt(index))) {
                index++;
            }
        }
        if (!isEnd() && (source.charAt(index) == 'e' || source.charAt(index) == 'E')) {
            index++;
            if (!isEnd() && (source.charAt(index) == '+' || source.charAt(index) == '-')) {
                index++;
            }
            while (!isEnd() && Character.isDigit(source.charAt(index))) {
                index++;
            }
        }

        String literal = source.substring(start, index);
        try {
            if (literal.contains(".") || literal.contains("e") || literal.contains("E")) {
                return Double.parseDouble(literal);
            }
            long asLong = Long.parseLong(literal);
            if (asLong >= Integer.MIN_VALUE && asLong <= Integer.MAX_VALUE) {
                return (int) asLong;
            }
            return asLong;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Invalid number '" + literal + "' at index " + start);
        }
    }

    private void skipWhitespace() {
        while (!isEnd() && Character.isWhitespace(source.charAt(index))) {
            index++;
        }
    }

    private boolean startsWith(String token) {
        return source.startsWith(token, index);
    }

    private void expect(char expected) {
        if (isEnd() || source.charAt(index) != expected) {
            throw new IllegalArgumentException("Expected '" + expected + "' at index " + index);
        }
        index++;
    }

    private boolean peek(char expected) {
        return !isEnd() && source.charAt(index) == expected;
    }

    private boolean isEnd() {
        return index >= source.length();
    }
}

