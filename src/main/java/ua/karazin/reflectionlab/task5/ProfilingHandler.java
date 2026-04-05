package ua.karazin.reflectionlab.task5;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

public class ProfilingHandler implements InvocationHandler {
    private final Object target;

    public ProfilingHandler(Object target) {
        this.target = target;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        long start = System.nanoTime();
        Object result = method.invoke(target, args);
        long end = System.nanoTime();

        System.out.println("[PROFILING] Method: " + method.getName()
                + ", time: " + (end - start) + " ns");
        return result;
    }
}
