package pl.training.shop.commons.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.logging.Logger;

// HandlerInterceptor - logika wykonywana wokół metod kontrolerów (po wyborze handlera, w przeciwieństwie do filtrów):
// preHandle (przed, może przerwać przetwarzanie zwracając false), postHandle (po, przed renderowaniem widoku),
// afterCompletion (po zakończeniu przetwarzania, także w przypadku wyjątku)
public class RequestTimeInterceptor implements HandlerInterceptor {

    private static final Logger log = Logger.getLogger(RequestTimeInterceptor.class.getName());
    private static final String START_TIME_ATTRIBUTE = RequestTimeInterceptor.class.getName() + ".startTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START_TIME_ATTRIBUTE, System.nanoTime());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception exception) {
        var startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
        var durationInMs = (System.nanoTime() - startTime) / 1_000_000;
        log.info("%s %s -> %d (%d ms)".formatted(request.getMethod(), request.getRequestURI(), response.getStatus(), durationInMs));
    }

}
