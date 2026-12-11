package pl.training;

import java.security.Principal;

public record ChatPrincipal(String name) implements Principal {

    @Override
    public String getName() {
        return name;
    }

}
