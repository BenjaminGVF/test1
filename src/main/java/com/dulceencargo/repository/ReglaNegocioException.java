package com.dulceencargo.repository;

/**
 * Se lanza cuando los datos son válidos, pero la operación rompe una regla
 * del negocio: código repetido, RUT repetido o R2 (máximo de pedidos por cliente).
 */
public class ReglaNegocioException extends Exception {

    public ReglaNegocioException(String message) {
        super(message);
    }
}
