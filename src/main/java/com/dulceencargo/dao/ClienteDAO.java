package com.dulceencargo.dao;

import java.util.List;

import com.dulceencargo.model.Cliente;

/**
 * Contrato de acceso a datos de los clientes.
 */
public interface ClienteDAO {

    List<Cliente> obtenerTodos() throws DAOException;

    void insertar(Cliente cliente) throws DAOException;
}
