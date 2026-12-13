package com.dulceencargo.dao;

import java.util.List;

import com.dulceencargo.model.PedidoPasteleria;

/**
 * Contrato de acceso a datos de los pedidos.
 * Dice QUÉ operaciones existen, no CÓMO se hacen.
 * PedidoDAOImpl es la implementación concreta con MySQL.
 */
public interface PedidoDAO {

    List<PedidoPasteleria> obtenerTodos() throws DAOException;

    void insertar(PedidoPasteleria pedido) throws DAOException;

    void actualizar(PedidoPasteleria pedido) throws DAOException;

    void eliminar(String codigo) throws DAOException;
}
