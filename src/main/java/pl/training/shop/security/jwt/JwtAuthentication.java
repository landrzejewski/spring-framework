package pl.training.shop.security.jwt;

import org.springframework.security.authentication.AbstractAuthenticationToken;

import static java.util.Collections.emptyList;

public class JwtAuthentication extends AbstractAuthenticationToken {

    private String token;

    public JwtAuthentication(String token) {
        super(emptyList());
        this.token = token;
    }

    @Override
    public Object getCredentials() {
        return token;
    }

    @Override
    public Object getPrincipal() {
        return null;
    }

    public String getToken() {
        return token;
    }

}
