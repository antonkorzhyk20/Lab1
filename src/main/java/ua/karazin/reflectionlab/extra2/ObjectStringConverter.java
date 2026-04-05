package ua.karazin.reflectionlab.extra2;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class ObjectStringConverter {

    public static String serialize(Object obj) throws Exception {
        if (obj == null) {
            return "null";
        }
        return serializeObject(obj);
    }

    public static Object deserialize(String source) throws Exception {
        Parser parser = new Parser(source);
        return parser.parseRootValue(Object.class);
    }

    private static String serializeObject(Object obj) throws Exception {
        Class<?> clazz = obj.getClass();
        StringBuilder sb = new StringBuilder();
        sb.append(clazz.getName()).append("{");

        Field[] fields = clazz.getDeclaredFields();
        for (int i = 0; i < fields.length; i++) {
            Field field = fields[i];
            field.setAccessible(true);
            sb.append(field.getName()).append("=").append(serializeValue(field.get(obj)));
            if (i < fields.length - 1) {
                sb.append(";");
            }
        }

        sb.append("}");
        return sb.toString();
    }

    private static String serializeValue(Object value) throws Exception {
        if (value == null) {
            return "null";
        }

        Class<?> type = value.getClass();
        if (type == String.class) {
            return "str(" + base64(String.valueOf(value)) + ")";
        }
        if (type == Character.class) {
            return "char(" + (int) ((Character) value) + ")";
        }
        if (isScalar(type)) {
            return "scalar(" + base64(String.valueOf(value)) + ")";
        }
        if (type.isEnum()) {
            return "enum(" + base64(((Enum<?>) value).name()) + ")";
        }
        if (type.isArray()) {
            int length = Array.getLength(value);
            StringBuilder sb = new StringBuilder("array[");
            for (int i = 0; i < length; i++) {
                sb.append(serializeValue(Array.get(value, i)));
                if (i < length - 1) {
                    sb.append(",");
                }
            }
            sb.append("]");
            return sb.toString();
        }
        return serializeObject(value);
    }

    private static boolean isScalar(Class<?> type) {
        return type.isPrimitive()
                || type == Integer.class || type == Long.class || type == Short.class || type == Byte.class
                || type == Double.class || type == Float.class || type == Boolean.class;
    }

    private static String base64(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String fromBase64(String value) {
        return new String(Base64.getDecoder().decode(value), java.nio.charset.StandardCharsets.UTF_8);
    }

    private static Object instantiate(Class<?> clazz) throws Exception {
        Constructor<?> constructor = clazz.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }

    private static Object parseScalar(String raw, Class<?> expectedType) {
        String value = fromBase64(raw);
        if (expectedType == int.class || expectedType == Integer.class) return Integer.parseInt(value);
        if (expectedType == long.class || expectedType == Long.class) return Long.parseLong(value);
        if (expectedType == short.class || expectedType == Short.class) return Short.parseShort(value);
        if (expectedType == byte.class || expectedType == Byte.class) return Byte.parseByte(value);
        if (expectedType == double.class || expectedType == Double.class) return Double.parseDouble(value);
        if (expectedType == float.class || expectedType == Float.class) return Float.parseFloat(value);
        if (expectedType == boolean.class || expectedType == Boolean.class) return Boolean.parseBoolean(value);
        return value;
    }

    private static class Parser {
        private final String source;
        private int pos;

        private Parser(String source) {
            this.source = source.trim();
        }

        private Object parseRootValue(Class<?> expectedType) throws Exception {
            skipWhitespace();
            if (peekStartsWith("null")) {
                pos += 4;
                return null;
            }
            return parseValue(expectedType);
        }

        private Object parseValue(Class<?> expectedType) throws Exception {
            skipWhitespace();
            if (peekStartsWith("null")) {
                pos += 4;
                return null;
            }
            if (peekStartsWith("str(")) {
                pos += 4;
                String encoded = readUntil(')');
                pos++;
                return fromBase64(encoded);
            }
            if (peekStartsWith("scalar(")) {
                pos += 7;
                String encoded = readUntil(')');
                pos++;
                return parseScalar(encoded, expectedType);
            }
            if (peekStartsWith("char(")) {
                pos += 5;
                int charCode = Integer.parseInt(readUntil(')'));
                pos++;
                return (char) charCode;
            }
            if (peekStartsWith("enum(")) {
                pos += 5;
                String enumName = fromBase64(readUntil(')'));
                pos++;
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object result = Enum.valueOf((Class<? extends Enum>) expectedType, enumName);
                return result;
            }
            if (peekStartsWith("array[")) {
                pos += 6;
                Class<?> componentType = expectedType.getComponentType();
                List<Object> values = new ArrayList<>();
                skipWhitespace();
                if (currentChar() != ']') {
                    while (true) {
                        values.add(parseValue(componentType));
                        skipWhitespace();
                        if (currentChar() == ',') {
                            pos++;
                            continue;
                        }
                        break;
                    }
                }
                expect(']');
                Object array = Array.newInstance(componentType, values.size());
                for (int i = 0; i < values.size(); i++) {
                    Array.set(array, i, values.get(i));
                }
                return array;
            }
            return parseObject();
        }

        private Object parseObject() throws Exception {
            String className = readUntil('{');
            expect('{');
            Class<?> clazz = Class.forName(className);
            Object instance = instantiate(clazz);

            skipWhitespace();
            if (currentChar() == '}') {
                pos++;
                return instance;
            }

            while (true) {
                String fieldName = readUntil('=');
                expect('=');
                Field field = clazz.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = parseValue(field.getType());
                field.set(instance, value);

                skipWhitespace();
                if (currentChar() == ';') {
                    pos++;
                    continue;
                }
                break;
            }
            expect('}');
            return instance;
        }

        private String readUntil(char stopChar) {
            int start = pos;
            while (pos < source.length() && source.charAt(pos) != stopChar) {
                pos++;
            }
            return source.substring(start, pos).trim();
        }

        private void expect(char ch) {
            skipWhitespace();
            if (pos >= source.length() || source.charAt(pos) != ch) {
                throw new IllegalArgumentException("Expected '" + ch + "' at position " + pos);
            }
            pos++;
        }

        private char currentChar() {
            skipWhitespace();
            if (pos >= source.length()) {
                return '\0';
            }
            return source.charAt(pos);
        }

        private boolean peekStartsWith(String prefix) {
            return source.startsWith(prefix, pos);
        }

        private void skipWhitespace() {
            while (pos < source.length() && Character.isWhitespace(source.charAt(pos))) {
                pos++;
            }
        }
    }
}
