package com.pruebatecnica.btgpactual.exception;

public class DuplicateSubscriptionException extends RuntimeException {

    public DuplicateSubscriptionException(String fundName) {
        super("Ya existe una suscripción activa al fondo " + fundName);
    }
}
