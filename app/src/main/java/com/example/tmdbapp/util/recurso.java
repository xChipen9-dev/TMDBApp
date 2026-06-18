package com.example.tmdbapp.util;

public class recurso<T> {

    public enum Estado { CARGANDO, EXITO, ERROR }

    public final Estado estado;
    public final T datos;
    public final String mensaje;

    private recurso(Estado estado, T datos, String mensaje) {
        this.estado = estado;
        this.datos = datos;
        this.mensaje = mensaje;
    }

    public static <T> recurso<T> cargando() {
        return new recurso<>(Estado.CARGANDO, null, null);
    }

    public static <T> recurso<T> exito(T datos) {
        return new recurso<>(Estado.EXITO, datos, null);
    }

    public static <T> recurso<T> error(String mensaje) {
        return new recurso<>(Estado.ERROR, null, mensaje);
    }
}
