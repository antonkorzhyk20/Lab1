package ua.karazin.reflectionlab.extra2;

import ua.karazin.reflectionlab.task2.ObjectInspector;
import ua.karazin.reflectionlab.util.ConsoleValueParser;
import ua.karazin.reflectionlab.util.ReflectionTypeResolver;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Scanner;

public class ObjectStringConverterDemo {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Additional Task 2 ===");
        System.out.print("Enter class name with default constructor: ");
        String className = scanner.nextLine().trim();

        try {
            Class<?> clazz = ReflectionTypeResolver.resolve(className);
            Object instance = createInstance(clazz);
            fillFieldsRecursively(instance, scanner, clazz.getSimpleName());

            System.out.println("\nOriginal object state:");
            System.out.println(ObjectInspector.inspect(instance));

            String serialized = ObjectStringConverter.serialize(instance);
            System.out.println("Serialized string:");
            System.out.println(serialized);

            Object restored = ObjectStringConverter.deserialize(serialized);
            System.out.println("\nRestored object state:");
            System.out.println(ObjectInspector.inspect(restored));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace(System.out);
        }
    }

    private static void fillFieldsRecursively(Object instance, Scanner scanner, String path) throws Exception {
        Field[] fields = instance.getClass().getDeclaredFields();
        for (Field field : fields) {
            field.setAccessible(true);
            Class<?> type = field.getType();
            String fieldPath = path + "." + field.getName();

            if (shouldFillRecursively(type)) {
                Object nested = createInstance(type);
                fillFieldsRecursively(nested, scanner, fieldPath);
                field.set(instance, nested);
                continue;
            }

            System.out.print("Enter value for field '" + fieldPath + "' (" + type.getTypeName() + "): ");
            String input = scanner.nextLine();
            field.set(instance, ConsoleValueParser.parseValue(input, type));
        }
    }

    private static boolean shouldFillRecursively(Class<?> type) {
        return !type.isPrimitive()
                && type != String.class
                && type != Integer.class && type != Long.class && type != Short.class && type != Byte.class
                && type != Double.class && type != Float.class && type != Boolean.class && type != Character.class
                && !type.isEnum()
                && !type.isArray()
                && !Modifier.isAbstract(type.getModifiers())
                && !type.isInterface();
    }

    private static Object createInstance(Class<?> clazz) throws Exception {
        Constructor<?> constructor = clazz.getDeclaredConstructor();
        constructor.setAccessible(true);
        return constructor.newInstance();
    }
}
