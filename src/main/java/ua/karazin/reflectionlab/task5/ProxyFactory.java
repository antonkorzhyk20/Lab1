package ua.karazin.reflectionlab.task5;

import java.lang.reflect.Proxy;

public class ProxyFactory {

    @SuppressWarnings("unchecked")
    public static <T> T createProfilingProxy(T target, Class<T> iface) {
        return (T) Proxy.newProxyInstance(
                iface.getClassLoader(),
                new Class<?>[]{iface},
                new ProfilingHandler(target)
        );
    }

    @SuppressWarnings("unchecked")
    public static <T> T createTracingProxy(T target, Class<T> iface) {
        return (T) Proxy.newProxyInstance(
                iface.getClassLoader(),
                new Class<?>[]{iface},
                new TracingHandler(target)
        );
    }
}
