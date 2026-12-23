package com.acomprar.common;

/** Se lanza cuando un recurso pedido no existe (o no pertenece al usuario). Se traduce a HTTP 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String resource, Object id) {
        super("%s con id %s no encontrado".formatted(resource, id));
    }
}
