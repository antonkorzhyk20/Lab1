package ua.karazin.reflectionlab.extra1;

import ua.karazin.reflectionlab.task2.ObjectInspector;
import ua.karazin.reflectionlab.util.ConsoleValueParser;
import ua.karazin.reflectionlab.util.ReflectionTypeResolver;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.Scanner;
import java.util.stream.Collectors;

public class InteractiveObjectWorkbench {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Additional Task 1 ===");
        System.out.print("Enter full class name: ");
        String className = scanner.nextLine().trim();

        try {
            Class<?> clazz = ReflectionTypeResolver.resolve(className);
            Constructor<?>[] constructors = clazz.getDeclaredConstructors();

            if (constructors.length == 0) {
                System.out.println("No constructors found.");
                return;
            }

            printConstructors(constructors);
            System.out.print("Choose constructor index: ");
            int constructorIndex = Integer.parseInt(scanner.nextLine().trim());
            Constructor<?> constructor = constructors[constructorIndex];
            constructor.setAccessible(true);

            Object[] constructorArgs = readArguments(scanner, constructor.getParameterTypes(), "constructor");
            Object instance = constructor.newInstance(constructorArgs);

            System.out.println("\nObject created successfully.");
            System.out.println(ObjectInspector.inspect(instance));

            while (true) {
                Method[] methods = clazz.getDeclaredMethods();
                if (methods.length == 0) {
                    System.out.println("Class has no declared methods.");
                    break;
                }

                printMethods(methods);
                System.out.print("Choose method index (-1 to exit): ");
                int methodIndex = Integer.parseInt(scanner.nextLine().trim());
                if (methodIndex == -1) {
                    break;
                }

                Method method = methods[methodIndex];
                method.setAccessible(true);
                Object[] methodArgs = readArguments(scanner, method.getParameterTypes(), "method");

                Object result = Modifier.isStatic(method.getModifiers())
                        ? method.invoke(null, methodArgs)
                        : method.invoke(instance, methodArgs);

                System.out.println("\nMethod result: " + result);
                System.out.println("\nCurrent object state:");
                System.out.println(ObjectInspector.inspect(instance));
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace(System.out);
        }
    }

    private static Object[] readArguments(Scanner scanner, Class<?>[] parameterTypes, String sourceName) throws Exception {
        Object[] args = new Object[parameterTypes.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            System.out.print("Enter " + sourceName + " parameter " + i + " (" + parameterTypes[i].getTypeName() + "): ");
            args[i] = ConsoleValueParser.parseValue(scanner.nextLine(), parameterTypes[i]);
        }
        return args;
    }

    private static void printConstructors(Constructor<?>[] constructors) {
        System.out.println("\nAvailable constructors:");
        for (int i = 0; i < constructors.length; i++) {
            Constructor<?> constructor = constructors[i];
            System.out.println(i + ": " + Modifier.toString(constructor.getModifiers()) + " "
                    + constructor.getDeclaringClass().getSimpleName()
                    + formatParameters(constructor.getParameterTypes()));
        }
    }

    private static void printMethods(Method[] methods) {
        System.out.println("\nAvailable methods:");
        for (int i = 0; i < methods.length; i++) {
            Method method = methods[i];
            System.out.println(i + ": " + Modifier.toString(method.getModifiers()) + " "
                    + method.getReturnType().getTypeName() + " "
                    + method.getName() + formatParameters(method.getParameterTypes()));
        }
    }

    private static String formatParameters(Class<?>[] parameterTypes) {
        return "(" + Arrays.stream(parameterTypes)
                .map(Class::getTypeName)
                .collect(Collectors.joining(", ")) + ")";
    }
}
