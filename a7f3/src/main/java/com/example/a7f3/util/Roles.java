package com.example.a7f3.util;

public final class Roles {

    public static final String ADMINISTRADOR = "Administrador";
    public static final String VENDEDOR = "Vendedor";
    public static final String CLIENTE = "Cliente";

    private Roles() {
    }

    public static boolean esValido(String valor) {
        return ADMINISTRADOR.equals(valor) || VENDEDOR.equals(valor) || CLIENTE.equals(valor);
    }
}
