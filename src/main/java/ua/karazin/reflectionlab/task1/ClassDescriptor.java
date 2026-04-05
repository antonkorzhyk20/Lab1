package ua.karazin.reflectionlab.task1;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.stream.Collectors;

public class ClassDescriptor {

    public static String describe(String className) throws ClassNotFoundException {
        return describe(resolveClass(className));
    }

    public static String describe(Class<?> clazz) {
        StringBuilder sb = new StringBuilder();

        sb.append("=== CLASS DESCRIPTION ===\n");
        sb.append("Package: ")
                .append(clazz.getPackage() != null ? clazz.getPackage().getName() : "(default / primitive)")
                .append("\n");

        sb.append("Modifiers: ").append(Modifier.toString(clazz.getModifiers())).append("\n");
        sb.append("Type name: ").append(clazz.getTypeName()).append("\n");

        sb.append("Kind: ");
        if (clazz.isPrimitive()) {
            sb.append("primitive");
        } else if (clazz.isArray()) {
            sb.append("array");
        } else if (clazz.isInterface()) {
            sb.append("interface");
        } else if (clazz.isEnum()) {
            sb.append("enum");
        } else {
            sb.append("class");
        }
        sb.append("\n");

        Class<?> superClass = clazz.getSuperclass();
        sb.append("Superclass: ").append(superClass != null ? superClass.getTypeName() : "none").append("\n");

        Class<?>[] interfaces = clazz.getInterfaces();
        sb.append("Interfaces: ");
        if (interfaces.length == 0) {
            sb.append("none\n");
        } else {
            sb.append(Arrays.stream(interfaces)
                    .map(Class::getTypeName)
                    .collect(Collectors.joining(", ")))
              .append("\n");
        }

        sb.append("\n--- Declared Fields ---\n");
        Field[] fields = clazz.getDeclaredFields();
        if (fields.length == 0) {
            sb.append("none\n");
        } else {
            for (Field field : fields) {
                sb.append(Modifier.toString(field.getModifiers())).append(" ")
                  .append(field.getType().getTypeName()).append(" ")
                  .append(field.getName()).append("\n");
            }
        }

        sb.append("\n--- Declared Constructors ---\n");
        Constructor<?>[] constructors = clazz.getDeclaredConstructors();
        if (constructors.length == 0) {
            sb.append("none\n");
        } else {
            for (Constructor<?> constructor : constructors) {
                sb.append(Modifier.toString(constructor.getModifiers())).append(" ")
                  .append(clazz.getSimpleName())
                  .append(formatParameters(constructor.getParameterTypes()))
                  .append("\n");
            }
        }

        sb.append("\n--- Declared Methods ---\n");
        Method[] methods = clazz.getDeclaredMethods();
        if (methods.length == 0) {
            sb.append("none\n");
        } else {
            for (Method method : methods) {
                sb.append(Modifier.toString(method.getModifiers())).append(" ")
                  .append(method.getReturnType().getTypeName()).append(" ")
                  .append(method.getName())
                  .append(formatParameters(method.getParameterTypes()))
                  .append("\n");
            }
        }

        return sb.toString();
    }

    private static String formatParameters(Class<?>[] parameterTypes) {
        return "(" + Arrays.stream(parameterTypes)
                .map(Class::getTypeName)
                .collect(Collectors.joining(", ")) + ")";
    }

    private static Class<?> resolveClass(String className) throws ClassNotFoundException {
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
                    Class<?> base = resolveClass(className.substring(0, className.length() - 2));
                    yield java.lang.reflect.Array.newInstance(base, 0).getClass();
                }
                yield Class.forName(className);
            }
        };
    }
}
