package com.dulceencargo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.dulceencargo.config.ConexionDB;
import com.dulceencargo.model.Cliente;
import com.dulceencargo.model.Cupcakes;
import com.dulceencargo.model.GalletasDecoradas;
import com.dulceencargo.model.PedidoPasteleria;
import com.dulceencargo.model.Torta;

/**
 * Implementación concreta de PedidoDAO con MySQL.
 * Todas las sentencias son parametrizadas (con ?), nunca se concatenan valores.
 *
 * Los tres tipos se guardan en una sola tabla "pedido". Las columnas propias
 * de cada tipo quedan en NULL cuando no corresponden.
 */
public class PedidoDAOImpl implements PedidoDAO {

    private static final String SQL_SELECT_ALL =
        "SELECT p.codigo, p.tipo, p.descripcion, p.sabor, p.tipo_entrega, p.estado, "
        + "p.porciones, p.cobertura, p.unidades, p.decoracion_personalizada, p.docenas, p.empaque, "
        + "c.rut, c.nombre, c.telefono "
        + "FROM pedido p INNER JOIN cliente c ON p.rut_cliente = c.rut "
        + "ORDER BY p.codigo";

    private static final String SQL_INSERT =
        "INSERT INTO pedido (codigo, tipo, descripcion, sabor, tipo_entrega, estado, rut_cliente, "
        + "porciones, cobertura, unidades, decoracion_personalizada, docenas, empaque) "
        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    // El código y el tipo no se actualizan: el código no es editable (C5)
    // y el tipo define la clase del objeto.
    private static final String SQL_UPDATE =
        "UPDATE pedido SET descripcion = ?, sabor = ?, tipo_entrega = ?, estado = ?, rut_cliente = ?, "
        + "porciones = ?, cobertura = ?, unidades = ?, decoracion_personalizada = ?, docenas = ?, empaque = ? "
        + "WHERE codigo = ?";

    private static final String SQL_DELETE =
        "DELETE FROM pedido WHERE codigo = ?";

    @Override
    public List<PedidoPasteleria> obtenerTodos() throws DAOException {
        List<PedidoPasteleria> resultado = new ArrayList<>();

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultado.add(crearPedido(rs));
            }

        } catch (SQLException e) {
            throw new DAOException(construirMensaje("obtener los pedidos", e), e);
        }

        return resultado;
    }

    @Override
    public void insertar(PedidoPasteleria pedido) throws DAOException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {

            ps.setString(1, pedido.getCodigo());
            ps.setString(2, pedido.getTipo());
            ps.setString(3, pedido.getDescripcion());
            ps.setString(4, pedido.getSabor());
            ps.setString(5, pedido.getTipoEntrega());
            ps.setString(6, pedido.getEstado());
            ps.setString(7, pedido.getCliente().getRut());
            asignarDatosPropios(ps, pedido, 8);   // parámetros 8 al 13

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new DAOException("No se pudo insertar el pedido.", null);
            }

        } catch (SQLException e) {
            throw new DAOException(construirMensaje("insertar el pedido", e), e);
        }
    }

    @Override
    public void actualizar(PedidoPasteleria pedido) throws DAOException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, pedido.getDescripcion());
            ps.setString(2, pedido.getSabor());
            ps.setString(3, pedido.getTipoEntrega());
            ps.setString(4, pedido.getEstado());
            ps.setString(5, pedido.getCliente().getRut());
            asignarDatosPropios(ps, pedido, 6);   // parámetros 6 al 11
            ps.setString(12, pedido.getCodigo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new DAOException("No se encontró el pedido a actualizar.", null);
            }

        } catch (SQLException e) {
            throw new DAOException(construirMensaje("actualizar el pedido", e), e);
        }
    }

    @Override
    public void eliminar(String codigo) throws DAOException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setString(1, codigo);

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new DAOException("No se encontró el pedido a eliminar.", null);
            }

        } catch (SQLException e) {
            throw new DAOException(construirMensaje("eliminar el pedido", e), e);
        }
    }

    /**
     * Asigna los 6 datos propios de los tipos, a partir de la posición "inicio".
     * Primero deja los 6 en NULL y luego llena solo los del tipo del pedido.
     * Orden: porciones, cobertura, unidades, decoracion_personalizada, docenas, empaque.
     */
    private void asignarDatosPropios(PreparedStatement ps, PedidoPasteleria pedido, int inicio) throws SQLException {
        ps.setNull(inicio, Types.INTEGER);
        ps.setNull(inicio + 1, Types.VARCHAR);
        ps.setNull(inicio + 2, Types.INTEGER);
        ps.setNull(inicio + 3, Types.BOOLEAN);
        ps.setNull(inicio + 4, Types.INTEGER);
        ps.setNull(inicio + 5, Types.VARCHAR);

        if (pedido instanceof Torta) {
            Torta torta = (Torta) pedido;
            ps.setInt(inicio, torta.getPorciones());
            ps.setString(inicio + 1, torta.getCobertura());
        } else if (pedido instanceof Cupcakes) {
            Cupcakes cupcakes = (Cupcakes) pedido;
            ps.setInt(inicio + 2, cupcakes.getUnidades());
            ps.setBoolean(inicio + 3, cupcakes.isDecoracionPersonalizada());
        } else if (pedido instanceof GalletasDecoradas) {
            GalletasDecoradas galletas = (GalletasDecoradas) pedido;
            ps.setInt(inicio + 4, galletas.getDocenas());
            ps.setString(inicio + 5, galletas.getEmpaque());
        }
    }

    /**
     * Convierte una fila del ResultSet en el objeto del tipo que corresponde.
     */
    private PedidoPasteleria crearPedido(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));

        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String descripcion = rs.getString("descripcion");
        String sabor = rs.getString("sabor");
        String tipoEntrega = rs.getString("tipo_entrega");
        String estado = rs.getString("estado");

        if (tipo.equals(Torta.TIPO)) {
            return new Torta(codigo, descripcion, sabor, tipoEntrega, estado, cliente,
                    rs.getInt("porciones"), rs.getString("cobertura"));
        } else if (tipo.equals(Cupcakes.TIPO)) {
            return new Cupcakes(codigo, descripcion, sabor, tipoEntrega, estado, cliente,
                    rs.getInt("unidades"), rs.getBoolean("decoracion_personalizada"));
        } else if (tipo.equals(GalletasDecoradas.TIPO)) {
            return new GalletasDecoradas(codigo, descripcion, sabor, tipoEntrega, estado, cliente,
                    rs.getInt("docenas"), rs.getString("empaque"));
        }
        throw new SQLException("Tipo de pedido desconocido en la base de datos: " + tipo);
    }

    private String construirMensaje(String operacion, SQLException e) {
        return "No se pudo " + operacion + ". Código SQL: " + e.getErrorCode() + ". " + e.getMessage();
    }
}
