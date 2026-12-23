package com.acomprar.auth;

/** Email o contraseña incorrectos. Se traduce a HTTP 401. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Email o contraseña incorrectos");
    }
}
