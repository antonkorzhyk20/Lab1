package ua.karazin.reflectionlab.util;

import java.lang.reflect.Array;

public final class ConsoleValueParser {
    private ConsoleValueParser() {
    }

    public static Object parseValue(String raw, Class<?> targetType) throws Exception {
        if (raw == null) {
            return null;
        }

        String value = raw.trim();
        if ("null".equalsIgnoreCase(value) && !targetType.isPrimitive()) {
            return null;
        }

        if (targetType == String.class) {
            return value;
        }
        if (targetType == int.class || targetType == Integer.class) {
            return Integer.parseInt(value);
        }
        if (targetType == long.class || targetType == Long.class) {
            return Long.parseLong(value);
        }
        if (targetType == short.class || targetType == Short.class) {
            return Short.parseShort(value);
        }
        if (targetType == byte.class || targetType == Byte.class) {
            return Byte.parseByte(value);
        }
        if (targetType == double.class || targetType == Double.class) {
            return Double.parseDouble(value);
        }
        if (targetType == float.class || targetType == Float.class) {
            return Float.parseFloat(value);
        }
        if (targetType == boolean.class || targetType == Boolean.class) {
            return Boolean.parseBoolean(value);
        }
        if (targetType == char.class || targetType == Character.class) {
            if (value.length() != 1) {
                throw new IllegalArgumentException("Char value must contain exactly one character");
            }
            return value.charAt(0);
        }
        if (targetType.isEnum()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object result = Enum.valueOf((Class<? extends Enum>) targetType, value);
            return result;
        }
        if (targetType.isArray()) {
            return parseArray(value, targetType.getComponentType());
        }

        Object instance = targetType.getDeclaredConstructor().newInstance();
        return instance;
    }

    private static Object parseArray(String value, Class<?> componentType) throws Exception {
        String trimmed = value.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) {
            throw new IllegalArgumentException("Array value must look like [v1,v2,v3]");
        }

        String content = trimmed.substring(1, trimmed.length() - 1).trim();
        if (content.isEmpty()) {
            return Array.newInstance(componentType, 0);
        }

        String[] parts = content.split(",");
        Object array = Array.newInstance(componentType, parts.length);
        for (int i = 0; i < parts.length; i++) {
            Array.set(array, i, parseValue(parts[i].trim(), componentType));
        }
        return array;
    }
}
