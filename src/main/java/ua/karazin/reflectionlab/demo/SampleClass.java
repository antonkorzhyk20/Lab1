package ua.karazin.reflectionlab.demo;

public class SampleClass {
    private String name;
    private int value;

    public SampleClass() {
        this("default", 0);
    }

    public SampleClass(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public String greet() {
        return "Hi, " + name;
    }

    public int doubleValue() {
        return value * 2;
    }

    public int sum(int a, int b) {
        return a + b;
    }

    private String secret() {
        return "secret";
    }
}
