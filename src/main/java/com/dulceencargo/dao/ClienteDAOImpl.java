package com.dulceencargo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.dulceencargo.config.ConexionDB;
import com.dulceencargo.model.Cliente;

/**
 * Implementación concreta de ClienteDAO con MySQL.
 */
public class ClienteDAOImpl implements ClienteDAO {

    private static final String SQL_SELECT_ALL =
        "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";

    private static final String SQL_INSERT =
        "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Cliente> obtenerTodos() throws DAOException {
        List<Cliente> resultado = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                    rs.getString("rut"),
                    rs.getString("nombre"),
                    rs.getString("telefono"));
                resultado.add(cliente);
            }

        } catch (SQLException e) {
            throw new DAOException(construirMensaje("obtener los clientes", e), e);
        }

        return resultado;
    }

    @Override
    public void insertar(Cliente cliente) throws DAOException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new DAOException("No se pudo insertar el cliente.", null);
            }

        } catch (SQLException e) {
            throw new DAOException(construirMensaje("insertar el cliente", e), e);
        }
    }

    private String construirMensaje(String operacion, SQLException e) {
        return "No se pudo " + operacion + ". Código SQL: " + e.getErrorCode() + ". " + e.getMessage();
    }
}
