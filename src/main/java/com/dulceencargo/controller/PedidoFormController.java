package com.dulceencargo.controller;

import com.dulceencargo.dao.DAOException;
import com.dulceencargo.model.Cliente;
import com.dulceencargo.model.Cupcakes;
import com.dulceencargo.model.GalletasDecoradas;
import com.dulceencargo.model.PedidoPasteleria;
import com.dulceencargo.model.Torta;
import com.dulceencargo.repository.PasteleriaRepository;
import com.dulceencargo.repository.ReglaNegocioException;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador del formulario (vista secundaria) para registrar o editar un pedido.
 */
public class PedidoFormController {

    @FXML
    private Label tituloLabel;

    // ----- Datos comunes -----
    @FXML
    private ComboBox<String> tipoCombo;

    @FXML
    private TextField codigoField;

    @FXML
    private TextField descripcionField;

    @FXML
    private ComboBox<String> saborCombo;

    @FXML
    private ComboBox<String> entregaCombo;

    @FXML
    private ComboBox<String> estadoCombo;

    // ----- Cliente -----
    @FXML
    private ComboBox<Cliente> clienteCombo;

    @FXML
    private TextField rutField;

    @FXML
    private TextField nombreField;

    @FXML
    private TextField telefonoField;

    // ----- Datos propios de Torta -----
    @FXML
    private TextField porcionesField;

    @FXML
    private ComboBox<String> coberturaCombo;

    // ----- Datos propios de Cupcakes -----
    @FXML
    private TextField unidadesField;

    @FXML
    private CheckBox decoracionCheck;

    // ----- Datos propios de Galletas Decoradas -----
    @FXML
    private TextField docenasField;

    @FXML
    private ComboBox<String> empaqueCombo;

    @FXML
    private Label mensajeLabel;

    private PasteleriaRepository repository;
    private PedidoPasteleria pedidoOriginal;   // null si es un pedido nuevo
    private PedidoPasteleria pedidoGuardado;   // queda en null si se cancela

    @FXML
    private void initialize() {
        tipoCombo.setItems(FXCollections.observableArrayList(
            Torta.TIPO, Cupcakes.TIPO, GalletasDecoradas.TIPO));
        saborCombo.setItems(FXCollections.observableArrayList(PedidoPasteleria.SABORES));
        entregaCombo.setItems(FXCollections.observableArrayList(PedidoPasteleria.TIPOS_ENTREGA));
        estadoCombo.setItems(FXCollections.observableArrayList(PedidoPasteleria.ESTADOS));
        coberturaCombo.setItems(FXCollections.observableArrayList(Torta.COBERTURAS));
        empaqueCombo.setItems(FXCollections.observableArrayList(GalletasDecoradas.EMPAQUES));

        // RF6: al elegir el tipo, solo quedan habilitados los datos propios de ese tipo.
        tipoCombo.valueProperty().addListener((obs, anterior, actual) -> habilitarCamposDelTipo(actual));
        habilitarCamposDelTipo(null);
    }

    /**
     * Recibe los datos desde el controlador principal.
     * Si pedido es null, el formulario queda listo para un pedido nuevo.
     */
    public void setDatos(PasteleriaRepository repository, PedidoPasteleria pedido) {
        this.repository = repository;
        this.pedidoOriginal = pedido;
        clienteCombo.setItems(FXCollections.observableArrayList(repository.getClientes()));

        if (pedido == null) {
            tituloLabel.setText("Nuevo pedido");
            // C6: todo pedido nuevo parte en el primer estado y no se puede cambiar aquí.
            estadoCombo.setValue(PedidoPasteleria.ESTADOS[0]);
            estadoCombo.setDisable(true);
        } else {
            tituloLabel.setText("Editar pedido " + pedido.getCodigo());
            cargarPedido(pedido);
        }
    }

    /** Devuelve el pedido guardado al controlador principal (null si se canceló). */
    public PedidoPasteleria getPedidoGuardado() {
        return pedidoGuardado;
    }

    @FXML
    private void onGuardar() {
        try {
            PedidoPasteleria pedido = crearPedidoDesdeFormulario();

            if (pedidoOriginal == null) {
                repository.registrarPedido(pedido);
            } else {
                repository.actualizarPedido(pedido);
            }

            pedidoGuardado = pedido;
            cerrarVentana();

        } catch (IllegalArgumentException e) {
            // Dato inválido: el mensaje del modelo dice qué corregir.
            mostrarMensaje(e.getMessage());
        } catch (ReglaNegocioException e) {
            // Código repetido o R2 (máximo de pedidos por cliente).
            mostrarMensaje(e.getMessage());
        } catch (DAOException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    /** RF1: registra un cliente nuevo sin salir del formulario y lo deja seleccionado. */
    @FXML
    private void onRegistrarCliente() {
        try {
            Cliente nuevo = new Cliente(rutField.getText(), nombreField.getText(), telefonoField.getText());
            repository.registrarCliente(nuevo);

            clienteCombo.getItems().add(nuevo);
            clienteCombo.setValue(nuevo);
            rutField.clear();
            nombreField.clear();
            telefonoField.clear();
            mostrarMensaje("Cliente " + nuevo.getNombre() + " registrado y seleccionado.");

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (ReglaNegocioException e) {
            mostrarMensaje(e.getMessage());
        } catch (DAOException e) {
            mostrarMensaje("Error de base de datos: " + e.getMessage());
        }
    }

    /**
     * Arma el objeto del tipo elegido con los datos del formulario.
     * Las validaciones de cada dato están en los setters del modelo.
     */
    private PedidoPasteleria crearPedidoDesdeFormulario() {
        String tipo = tipoCombo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Debes seleccionar el tipo de pedido.");
        }

        String codigo = codigoField.getText();
        String descripcion = descripcionField.getText();
        String sabor = saborCombo.getValue();
        String entrega = entregaCombo.getValue();
        String estado = estadoCombo.getValue();
        Cliente cliente = clienteCombo.getValue();

        if (tipo.equals(Torta.TIPO)) {
            int porciones = leerEntero(porcionesField, "Porciones");
            return new Torta(codigo, descripcion, sabor, entrega, estado, cliente,
                    porciones, coberturaCombo.getValue());
        } else if (tipo.equals(Cupcakes.TIPO)) {
            int unidades = leerEntero(unidadesField, "Unidades");
            return new Cupcakes(codigo, descripcion, sabor, entrega, estado, cliente,
                    unidades, decoracionCheck.isSelected());
        } else {
            int docenas = leerEntero(docenasField, "Docenas");
            return new GalletasDecoradas(codigo, descripcion, sabor, entrega, estado, cliente,
                    docenas, empaqueCombo.getValue());
        }
    }

    /** Convierte el texto de un campo a entero, con un mensaje claro si no es un número. */
    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = campo.getText();
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo " + nombreCampo + " debe ser un número entero.");
        }
    }

    /** RF4: llena el formulario con los datos del pedido a editar. */
    private void cargarPedido(PedidoPasteleria pedido) {
        tipoCombo.setValue(pedido.getTipo());
        tipoCombo.setDisable(true);        // el tipo define la clase: no se cambia al editar
        codigoField.setText(pedido.getCodigo());
        codigoField.setDisable(true);      // C5: el código no es editable
        descripcionField.setText(pedido.getDescripcion());
        saborCombo.setValue(pedido.getSabor());
        entregaCombo.setValue(pedido.getTipoEntrega());
        estadoCombo.setValue(pedido.getEstado());
        seleccionarCliente(pedido.getCliente().getRut());

        if (pedido instanceof Torta) {
            Torta torta = (Torta) pedido;
            porcionesField.setText(String.valueOf(torta.getPorciones()));
            coberturaCombo.setValue(torta.getCobertura());
        } else if (pedido instanceof Cupcakes) {
            Cupcakes cupcakes = (Cupcakes) pedido;
            unidadesField.setText(String.valueOf(cupcakes.getUnidades()));
            decoracionCheck.setSelected(cupcakes.isDecoracionPersonalizada());
        } else if (pedido instanceof GalletasDecoradas) {
            GalletasDecoradas galletas = (GalletasDecoradas) pedido;
            docenasField.setText(String.valueOf(galletas.getDocenas()));
            empaqueCombo.setValue(galletas.getEmpaque());
        }
    }

    /** Busca en el ComboBox el cliente con ese RUT y lo selecciona. */
    private void seleccionarCliente(String rut) {
        for (Cliente cliente : clienteCombo.getItems()) {
            if (cliente.getRut().equals(rut)) {
                clienteCombo.setValue(cliente);
                return;
            }
        }
    }

    /** RF6: deshabilita los campos que no pertenecen al tipo elegido. */
    private void habilitarCamposDelTipo(String tipo) {
        boolean esTorta = Torta.TIPO.equals(tipo);
        boolean esCupcakes = Cupcakes.TIPO.equals(tipo);
        boolean esGalletas = GalletasDecoradas.TIPO.equals(tipo);

        porcionesField.setDisable(!esTorta);
        coberturaCombo.setDisable(!esTorta);

        unidadesField.setDisable(!esCupcakes);
        decoracionCheck.setDisable(!esCupcakes);

        docenasField.setDisable(!esGalletas);
        empaqueCombo.setDisable(!esGalletas);
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) codigoField.getScene().getWindow();
        ventana.close();
    }

    private void mostrarMensaje(String mensaje) {
        mensajeLabel.setText(mensaje == null ? "" : mensaje);
    }
}
