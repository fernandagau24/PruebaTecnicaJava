package com.pruebatecnica.btgpactual.exception;

public class MinimumAmountException extends RuntimeException {

    public MinimumAmountException(String fundName, String minimumAmount) {
        super("El monto de vinculación debe ser al menos COP $" + minimumAmount + " para el fondo " + fundName);
    }
}
