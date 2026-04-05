package ua.karazin.reflectionlab;

import ua.karazin.reflectionlab.demo.SampleClass;
import ua.karazin.reflectionlab.task1.ClassDescriptor;
import ua.karazin.reflectionlab.task2.ObjectInspector;
import ua.karazin.reflectionlab.task3.MethodInvoker;
import ua.karazin.reflectionlab.task4.ArrayMatrixUtils;

import java.lang.reflect.Array;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== Java Reflection Lab Demo ===");
        System.out.print("Enter full class name for task 1 (example: java.lang.String): ");
        String className = scanner.nextLine().trim();

        try {
            System.out.println(ClassDescriptor.describe(className));
        } catch (Exception e) {
            System.out.println("Task 1 error: " + e.getMessage());
        }

        SampleClass sample = new SampleClass("Anton", 21);
        System.out.println("\n=== Task 2 Demo ===");
        System.out.println(ObjectInspector.inspect(sample));
        try {
            Object result = ObjectInspector.invokePublicNoArgMethod(sample, "greet");
            System.out.println("Result of greet(): " + result);
        } catch (Exception e) {
            System.out.println("Task 2 invocation error: " + e.getMessage());
        }

        System.out.println("\n=== Task 3 Demo ===");
        try {
            Object sum = MethodInvoker.invoke(sample, "sum", 4, 5);
            System.out.println("sum(4, 5) = " + sum);
        } catch (Exception e) {
            System.out.println("Task 3 error: " + e.getMessage());
        }

        System.out.println("\n=== Task 4 Demo ===");
        Object array = ArrayMatrixUtils.createArray(int.class, 5);
        for (int i = 0; i < 5; i++) {
            Array.setInt(array, i, i * 10);
        }
        System.out.println("Array: " + ArrayMatrixUtils.arrayToString(array));

        Object resized = ArrayMatrixUtils.resizeArray(array, 8);
        System.out.println("Resized array: " + ArrayMatrixUtils.arrayToString(resized));
    }
}
