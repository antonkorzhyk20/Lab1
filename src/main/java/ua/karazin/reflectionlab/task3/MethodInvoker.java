package ua.karazin.reflectionlab.task3;

import ua.karazin.reflectionlab.exception.FunctionNotFoundException;

import java.lang.reflect.Method;

public class MethodInvoker {

    public static Object invoke(Object target, String methodName, Object... args)
            throws FunctionNotFoundException, Exception {

        if (target == null) {
            throw new FunctionNotFoundException("Target object is null");
        }

        Class<?> clazz = target.getClass();
        Method[] methods = clazz.getMethods();

        for (Method method : methods) {
            if (!method.getName().equals(methodName)) {
                continue;
            }

            Class<?>[] parameterTypes = method.getParameterTypes();
            if (parameterTypes.length != args.length) {
                continue;
            }

            if (areCompatible(parameterTypes, args)) {
                return method.invoke(target, args);
            }
        }

        throw new FunctionNotFoundException("Method '" + methodName + "' not found for given arguments");
    }

    private static boolean areCompatible(Class<?>[] parameterTypes, Object[] args) {
        for (int i = 0; i < parameterTypes.length; i++) {
            if (args[i] == null) {
                if (parameterTypes[i].isPrimitive()) {
                    return false;
                }
                continue;
            }

            Class<?> argClass = args[i].getClass();
            if (!wrap(parameterTypes[i]).isAssignableFrom(wrap(argClass))) {
                return false;
            }
        }
        return true;
    }

    private static Class<?> wrap(Class<?> clazz) {
        if (!clazz.isPrimitive()) {
            return clazz;
        }

        return switch (clazz.getName()) {
            case "int" -> Integer.class;
            case "long" -> Long.class;
            case "double" -> Double.class;
            case "float" -> Float.class;
            case "boolean" -> Boolean.class;
            case "char" -> Character.class;
            case "byte" -> Byte.class;
            case "short" -> Short.class;
            default -> clazz;
        };
    }
}
