package com.example.a7f3.exception;

public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("El correo o la contrasena no son correctos.");
    }

    public CredencialesInvalidasException(String mensaje) {
        super(mensaje);
    }
}
