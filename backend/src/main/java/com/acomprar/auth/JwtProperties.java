package com.acomprar.auth;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Configuración de los tokens, leída de app.jwt.* en application.yml. */
@ConfigurationProperties("app.jwt")
record JwtProperties(String secret, Duration expiration) {

    JwtProperties {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("app.jwt.secret debe tener al menos 32 caracteres");
        }
    }
}
