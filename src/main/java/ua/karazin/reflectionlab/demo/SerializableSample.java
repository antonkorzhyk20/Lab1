package ua.karazin.reflectionlab.demo;

public class SerializableSample {
    private String name;
    private int age;
    private boolean student;
    private Address address;
    private int[] marks;

    public SerializableSample() {
        this.address = new Address();
        this.marks = new int[0];
    }

    public SerializableSample(String name, int age, boolean student, Address address, int[] marks) {
        this.name = name;
        this.age = age;
        this.student = student;
        this.address = address;
        this.marks = marks;
    }
}
