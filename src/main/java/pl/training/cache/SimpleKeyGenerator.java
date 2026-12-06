package pl.training.cache;

import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.logging.Logger;

@Component
public class SimpleKeyGenerator implements KeyGenerator {

    private static final Logger log = Logger.getLogger(SimpleKeyGenerator.class.getName());

    @Override
    public Object generate(Object target, Method method, Object... params) {
        var key = method.getName() + Arrays.stream(params)
                .map(Object::toString)
                .toList();
        log.info("Key: " + key);
        return key;
    }

}
