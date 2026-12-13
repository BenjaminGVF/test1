package com.dulceencargo.dao;

/**
 * Excepción propia de la capa de datos: envuelve los errores de SQL
 * para mostrarlos como mensaje en la interfaz sin que la aplicación se caiga.
 */
public class DAOException extends Exception {

    public DAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
