package pl.training.shop.commons.aspect;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

import static java.util.stream.Collectors.joining;

@Component
public class CacheAspect implements MethodInterceptor {

    private static final Logger log = Logger.getLogger(CacheAspect.class.getName());

    private final Map<String, Object> cache = Collections.synchronizedMap(new HashMap<>());

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        var key = calculateKey(invocation);
        if (cache.containsKey(key)) {
            log.info("Reading from cache");
            return cache.get(key);
        }
        var result = invocation.proceed();
        cache.put(key, result);
        return result;
    }

    private String calculateKey(MethodInvocation invocation) {
        return invocation.getMethod().getName() + Arrays.stream(invocation.getArguments())
                .map(Object::toString)
                .collect(joining());
    }

}
