package com.dulceencargo.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Único lugar del proyecto donde están los datos de conexión.
 * Si cambia la base, el usuario o la clave, solo se modifica esta clase.
 */
public final class ConexionDB {

    private static final String URL = "jdbc:mysql://localhost:3307/dulce_encargo?serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "";

    private ConexionDB() {
        // Solo tiene métodos estáticos: no se crean objetos de esta clase.
    }

    /** Abre una conexión nueva con la base de datos. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

    /**
     * Cierra una conexión si está abierta.
     * Los DAO usan try-with-resources, que llama a close() automáticamente;
     * este método sirve para cerrar una conexión abierta fuera de ese bloque.
     */
    public static void cerrarConexion(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.out.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
