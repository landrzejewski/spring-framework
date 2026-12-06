package pl.training.shop.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static java.util.Collections.emptySet;
import static org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher.pathPattern;

@Component
public class RequestUrlAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    private final Map<String, Set<RequestMatcher>> mappings = Map.of(
            "ROLE_ADMIN", Set.of(
                    pathPattern("/api/users/**"),
                    pathPattern("/**")
            ),
            "ROLE_USER", Set.of(
                    pathPattern("/api/payments/**")
            )
    );

    @Override
    public AuthorizationDecision authorize(Supplier<? extends Authentication> authentication, RequestAuthorizationContext requestContext) {
        var request = requestContext.getRequest();
        boolean hasAccess = getRoles(authentication)
                .stream()
                .anyMatch(role -> check(role, request));
        return new AuthorizationDecision(hasAccess);
    }

    private List<String> getRoles(Supplier<? extends Authentication> authentication) {
        return authentication.get()
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }

    private boolean check(String role, HttpServletRequest request) {
        return mappings.getOrDefault(role, emptySet())
                .stream()
                .anyMatch(matcher -> matcher.matches(request));
    }

}
