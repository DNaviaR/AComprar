package com.acomprar.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

final class AuthDtos {

    private AuthDtos() {}

    record RegisterRequest(
            @NotBlank(message = "El email es obligatorio") @Email(message = "Email no válido")
            String email,

            @NotBlank(message = "La contraseña es obligatoria")
            @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
            String password) {}

    record LoginRequest(
            @NotBlank(message = "El email es obligatorio") String email,

            @NotBlank(message = "La contraseña es obligatoria")
            String password) {}

    record AuthResponse(String token, Instant expiresAt, String email) {}

    record MeResponse(Long id, String email) {}
}
