package ua.karazin.reflectionlab.demo;

public class Address {
    private String city;
    private int zipCode;

    public Address() {
    }

    public Address(String city, int zipCode) {
        this.city = city;
        this.zipCode = zipCode;
    }

    @Override
    public String toString() {
        return "Address{" +
                "city='" + city + '\'' +
                ", zipCode=" + zipCode +
                '}';
    }
}
