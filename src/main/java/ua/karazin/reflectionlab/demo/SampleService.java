package ua.karazin.reflectionlab.demo;

public class SampleService implements SampleInterface {
    @Override
    public int square(int x) {
        return x * x;
    }

    @Override
    public String hello(String name) {
        return "Hello, " + name;
    }
}
