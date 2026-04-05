package ua.karazin.reflectionlab.task4;

import java.lang.reflect.Array;

public class ArrayMatrixUtils {

    public static Object createArray(Class<?> componentType, int length) {
        return Array.newInstance(componentType, length);
    }

    public static Object createMatrix(Class<?> componentType, int rows, int cols) {
        return Array.newInstance(componentType, rows, cols);
    }

    public static Object resizeArray(Object array, int newLength) {
        int oldLength = Array.getLength(array);
        Class<?> componentType = array.getClass().getComponentType();

        Object newArray = Array.newInstance(componentType, newLength);
        System.arraycopy(array, 0, newArray, 0, Math.min(oldLength, newLength));
        return newArray;
    }

    public static Object resizeMatrix(Object matrix, int newRows, int newCols) {
        Class<?> matrixClass = matrix.getClass();
        if (!matrixClass.isArray() || !matrixClass.getComponentType().isArray()) {
            throw new IllegalArgumentException("Object is not a 2D array");
        }

        int oldRows = Array.getLength(matrix);
        Class<?> rowType = matrixClass.getComponentType();
        Class<?> componentType = rowType.getComponentType();

        Object newMatrix = Array.newInstance(componentType, newRows, newCols);

        for (int i = 0; i < Math.min(oldRows, newRows); i++) {
            Object oldRow = Array.get(matrix, i);
            Object newRow = Array.get(newMatrix, i);

            int oldCols = Array.getLength(oldRow);
            System.arraycopy(oldRow, 0, newRow, 0, Math.min(oldCols, newCols));
        }

        return newMatrix;
    }

    public static String arrayToString(Object array) {
        if (array == null) {
            return "null";
        }

        if (!array.getClass().isArray()) {
            return String.valueOf(array);
        }

        StringBuilder sb = new StringBuilder("[");
        int length = Array.getLength(array);

        for (int i = 0; i < length; i++) {
            Object element = Array.get(array, i);
            sb.append(arrayToString(element));
            if (i < length - 1) {
                sb.append(", ");
            }
        }

        sb.append("]");
        return sb.toString();
    }
}
