package ua.karazin.reflectionlab.util;

import java.lang.reflect.Array;

public final class ReflectionTypeResolver {
    private ReflectionTypeResolver() {
    }

    public static Class<?> resolve(String className) throws ClassNotFoundException {
        return switch (className) {
            case "byte" -> byte.class;
            case "short" -> short.class;
            case "int" -> int.class;
            case "long" -> long.class;
            case "float" -> float.class;
            case "double" -> double.class;
            case "boolean" -> boolean.class;
            case "char" -> char.class;
            case "void" -> void.class;
            default -> {
                if (className.endsWith("[]")) {
                    Class<?> base = resolve(className.substring(0, className.length() - 2));
                    yield Array.newInstance(base, 0).getClass();
                }
                yield Class.forName(className);
            }
        };
    }
}
