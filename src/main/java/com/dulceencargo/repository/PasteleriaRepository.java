package com.dulceencargo.repository;

import java.util.ArrayList;
import java.util.List;

import com.dulceencargo.dao.ClienteDAO;
import com.dulceencargo.dao.DAOException;
import com.dulceencargo.dao.PedidoDAO;
import com.dulceencargo.model.Cliente;
import com.dulceencargo.model.PedidoPasteleria;

/**
 * Centraliza las operaciones sobre los pedidos y clientes.
 *
 * - Trabaja con las INTERFACES PedidoDAO y ClienteDAO, no con las clases
 *   concretas: las recibe en el constructor (las crea App).
 * - Mantiene las listas de pedidos y clientes en memoria, sincronizadas
 *   con la base de datos.
 * - Aplica las reglas del negocio antes de guardar.
 * El controlador solo habla con esta clase.
 */
public class PasteleriaRepository {

    private final PedidoDAO pedidoDAO;
    private final ClienteDAO clienteDAO;

    // ArrayList: mantiene el orden y permite recorrer, agregar, reemplazar y eliminar.
    private final List<PedidoPasteleria> pedidos = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();

    public PasteleriaRepository(PedidoDAO pedidoDAO, ClienteDAO clienteDAO) {
        this.pedidoDAO = pedidoDAO;
        this.clienteDAO = clienteDAO;
    }

    /** Carga desde la base de datos todos los clientes y pedidos. */
    public void cargarDatos() throws DAOException {
        clientes.clear();
        clientes.addAll(clienteDAO.obtenerTodos());
        pedidos.clear();
        pedidos.addAll(pedidoDAO.obtenerTodos());
    }

    /** Devuelve una copia, para que nadie modifique la lista interna por fuera. */
    public List<PedidoPasteleria> getPedidos() {
        return new ArrayList<>(pedidos);
    }

    public List<Cliente> getClientes() {
        return new ArrayList<>(clientes);
    }

    // ===================== Pedidos =====================

    public void registrarPedido(PedidoPasteleria nuevo) throws ReglaNegocioException, DAOException {
        if (buscarPedido(nuevo.getCodigo()) != null) {
            throw new ReglaNegocioException("Ya existe un pedido con el código " + nuevo.getCodigo()
                    + ". Ingresa otro código.");
        }
        validarLimitePorCliente(nuevo);

        pedidoDAO.insertar(nuevo);
        pedidos.add(nuevo);
    }

    public void actualizarPedido(PedidoPasteleria editado) throws ReglaNegocioException, DAOException {
        validarLimitePorCliente(editado);

        pedidoDAO.actualizar(editado);

        // Se busca la posición del pedido antiguo (mismo código) y se reemplaza por el editado.
        // Aquí se usa un for con índice porque set() necesita la posición.
        for (int i = 0; i < pedidos.size(); i++) {
            if (pedidos.get(i).getCodigo().equals(editado.getCodigo())) {
                pedidos.set(i, editado);
                return;
            }
        }
    }

    public void eliminarPedido(PedidoPasteleria pedido) throws DAOException {
        pedidoDAO.eliminar(pedido.getCodigo());
        pedidos.remove(pedido);
    }

    public PedidoPasteleria buscarPedido(String codigo) {
        for (PedidoPasteleria pedido : pedidos) {
            if (pedido.getCodigo().equals(codigo)) {
                return pedido;
            }
        }
        return null;
    }

    // ===================== Clientes =====================

    public void registrarCliente(Cliente nuevo) throws ReglaNegocioException, DAOException {
        if (buscarCliente(nuevo.getRut()) != null) {
            throw new ReglaNegocioException("Ya existe un cliente con el RUT " + nuevo.getRut()
                    + ". Selecciónalo en la lista de clientes.");
        }
        clienteDAO.insertar(nuevo);
        clientes.add(nuevo);
    }

    public Cliente buscarCliente(String rut) {
        for (Cliente cliente : clientes) {
            if (cliente.getRut().equals(rut)) {
                return cliente;
            }
        }
        return null;
    }

    // ===================== Reglas de negocio =====================

    /**
     * R2: un cliente puede tener como máximo Cliente.MAX_PEDIDOS pedidos.
     */
    private void validarLimitePorCliente(PedidoPasteleria pedido) throws ReglaNegocioException {
        int cantidad = contarPedidos(pedido.getCliente(), pedido.getCodigo());
        if (cantidad >= Cliente.MAX_PEDIDOS) {
            throw new ReglaNegocioException("El cliente " + pedido.getCliente().getNombre()
                    + " ya tiene " + cantidad + " pedidos. El máximo por cliente es "
                    + Cliente.MAX_PEDIDOS + ".");
        }
    }

    // ===================== Conteos y totales =====================

    /**
     * Sobrecarga 1: sin parámetros, cuenta todos los pedidos registrados (I4).
     */
    public int contarPedidos() {
        return pedidos.size();
    }

    /**
     * Sobrecarga 2: cuenta los pedidos de un cliente (R2).
     * Se excluye el pedido con "codigoExcluido" para que, al editar,
     * el pedido no se cuente a sí mismo.
     */
    public int contarPedidos(Cliente cliente, String codigoExcluido) {
        int cantidad = 0;
        for (PedidoPasteleria pedido : pedidos) {
            boolean mismoCliente = pedido.getCliente().getRut().equals(cliente.getRut());
            boolean esElMismoPedido = pedido.getCodigo().equals(codigoExcluido);
            if (mismoCliente && !esElMismoPedido) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /**
     * I4: suma del precio de todos los pedidos registrados.
     * Polimorfismo: la lista mezcla Tortas, Cupcakes y Galletas, y cada
     * objeto ejecuta su propia versión de calcularPrecio().
     */
    public int calcularTotalPrecios() {
        int total = 0;
        for (PedidoPasteleria pedido : pedidos) {
            total = total + pedido.calcularPrecio();
        }
        return total;
    }
}
