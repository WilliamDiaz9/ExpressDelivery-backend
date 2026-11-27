package com.example.c91e.util;

import java.util.List;

public final class Estados {

    public static final String SOLICITADO = "Solicitado";
    public static final String CANCELADO = "Cancelado";
    public static final String ENTREGADO = "Entregado";
    public static final List<String> TODOS = List.of(SOLICITADO, "En ruta", ENTREGADO, "Retrasado", CANCELADO);

    private Estados() {
    }
}
