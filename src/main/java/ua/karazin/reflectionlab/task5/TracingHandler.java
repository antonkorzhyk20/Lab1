package ua.karazin.reflectionlab.task5;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Arrays;

public class TracingHandler implements InvocationHandler {
    private final Object target;

    public TracingHandler(Object target) {
        this.target = target;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        System.out.println("[TRACE] Method: " + method.getName());
        System.out.println("[TRACE] Args: " + Arrays.toString(args));

        Object result = method.invoke(target, args);

        System.out.println("[TRACE] Result: " + result);
        return result;
    }
}
