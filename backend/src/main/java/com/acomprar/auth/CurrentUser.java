package com.acomprar.auth;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

/** Da acceso al usuario autenticado en la petición actual (el "sub" del token es su id). */
@Component
public class CurrentUser {

    private final AppUserRepository users;

    CurrentUser(AppUserRepository users) {
        this.users = users;
    }

    public Long id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
            throw new IllegalStateException("No hay ningún usuario autenticado");
        }
        return Long.valueOf(jwt.getSubject());
    }

    /** Referencia al usuario sin consultarlo: suficiente para asignarlo como dueño de una entidad. */
    public AppUser reference() {
        return users.getReferenceById(id());
    }
}
