package ua.karazin.reflectionlab.task2;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.stream.Collectors;

public class ObjectInspector {

    public static String inspect(Object obj) {
        if (obj == null) {
            return "Object is null";
        }

        Class<?> clazz = obj.getClass();
        StringBuilder sb = new StringBuilder();

        sb.append("Real type: ").append(clazz.getTypeName()).append("\n");

        sb.append("\nDeclared fields and values:\n");
        Field[] fields = clazz.getDeclaredFields();
        if (fields.length == 0) {
            sb.append("none\n");
        } else {
            for (Field field : fields) {
                field.setAccessible(true);
                try {
                    sb.append(field.getType().getSimpleName())
                      .append(" ")
                      .append(field.getName())
                      .append(" = ")
                      .append(formatValue(field.get(obj)))
                      .append("\n");
                } catch (IllegalAccessException e) {
                    sb.append(field.getName()).append(" = [access denied]\n");
                }
            }
        }

        sb.append("\nDeclared public methods:\n");
        Method[] methods = clazz.getDeclaredMethods();
        boolean found = false;
        for (Method method : methods) {
            if (Modifier.isPublic(method.getModifiers())) {
                found = true;
                sb.append(method.getReturnType().getSimpleName())
                  .append(" ")
                  .append(method.getName())
                  .append("(")
                  .append(Arrays.stream(method.getParameterTypes())
                          .map(Class::getSimpleName)
                          .collect(Collectors.joining(", ")))
                  .append(")\n");
            }
        }
        if (!found) {
            sb.append("none\n");
        }

        return sb.toString();
    }

    private static String formatValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (!value.getClass().isArray()) {
            return String.valueOf(value);
        }

        StringBuilder sb = new StringBuilder("[");
        int length = Array.getLength(value);
        for (int i = 0; i < length; i++) {
            sb.append(formatValue(Array.get(value, i)));
            if (i < length - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    public static Object invokePublicNoArgMethod(Object obj, String methodName) throws Exception {
        Method method = obj.getClass().getDeclaredMethod(methodName);
        if (!Modifier.isPublic(method.getModifiers())) {
            throw new IllegalAccessException("Method is not public");
        }
        if (method.getParameterCount() != 0) {
            throw new IllegalArgumentException("Method must have no parameters");
        }
        return method.invoke(obj);
    }
}
