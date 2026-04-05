package ua.karazin.reflectionlab.demo;

import ua.karazin.reflectionlab.task5.ProxyFactory;

public class ProxyDemo {
    public static void main(String[] args) {
        SampleInterface service = new SampleService();

        SampleInterface profilingProxy =
                ProxyFactory.createProfilingProxy(service, SampleInterface.class);
        System.out.println("square(7) = " + profilingProxy.square(7));

        SampleInterface tracingProxy =
                ProxyFactory.createTracingProxy(service, SampleInterface.class);
        System.out.println(tracingProxy.hello("Anton"));
    }
}
