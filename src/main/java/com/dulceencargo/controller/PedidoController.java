package com.dulceencargo.controller;

import java.io.IOException;

import com.dulceencargo.App;
import com.dulceencargo.dao.DAOException;
import com.dulceencargo.model.PedidoPasteleria;
import com.dulceencargo.repository.PasteleriaRepository;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * Controlador de la vista principal: tabla de pedidos, búsqueda,
 * y botones Nuevo, Editar y Eliminar.
 */
public class PedidoController {

    @FXML
    private TextField busquedaField;

    @FXML
    private TableView<PedidoPasteleria> pedidoTable;

    @FXML
    private TableColumn<PedidoPasteleria, String> codigoColumn;

    @FXML
    private TableColumn<PedidoPasteleria, String> tipoColumn;

    @FXML
    private TableColumn<PedidoPasteleria, String> clienteColumn;

    @FXML
    private TableColumn<PedidoPasteleria, String> saborColumn;

    @FXML
    private TableColumn<PedidoPasteleria, String> estadoColumn;

    @FXML
    private TableColumn<PedidoPasteleria, Integer> precioColumn;

    @FXML
    private TableColumn<PedidoPasteleria, Integer> horasColumn;

    @FXML
    private Label mensajeLabel;

    // I4: indicadores permanentes
    @FXML
    private Label cantidadLabel;

    @FXML
    private Label totalLabel;

    private PasteleriaRepository repository;

    // Colección observable: cuando cambia, la tabla se actualiza sola.
    private final ObservableList<PedidoPasteleria> pedidos = FXCollections.observableArrayList();
    // Lista filtrada encima de la observable: es la que muestra la tabla.
    private final FilteredList<PedidoPasteleria> pedidosFiltrados = new FilteredList<>(pedidos, p -> true);

    @FXML
    private void initialize() {
        configurarTabla();
        pedidoTable.setItems(pedidosFiltrados);

        // RF3: cada vez que cambia el texto de búsqueda se vuelve a filtrar (sin botón).
        busquedaField.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro(actual));
    }

    /**
     * App entrega el Repository después de cargar la vista.
     * Recién aquí se pueden leer los datos.
     */
    public void setRepository(PasteleriaRepository repository) {
        this.repository = repository;
        cargarPedidos();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        PedidoPasteleria seleccionado = pedidoTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un pedido de la tabla para editarlo.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        PedidoPasteleria seleccionado = pedidoTable.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Selecciona un pedido de la tabla para eliminarlo.");
            return;
        }

        // RF5: se pide confirmación antes de eliminar.
        // Alert es una ventana de diálogo que ya viene en JavaFX.
        // El tipo CONFIRMATION muestra los botones Aceptar y Cancelar.
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar pedido");
        alerta.setHeaderText(null);
        alerta.setContentText("¿Seguro que deseas eliminar el pedido " + seleccionado.getCodigo() + "?");
        alerta.showAndWait();   // abre la ventana y espera a que el usuario presione un botón

        // getResult() devuelve el botón que presionó el usuario.
        if (alerta.getResult() == ButtonType.OK) {
            try {
                repository.eliminarPedido(seleccionado);
                actualizarTabla();
                mostrarMensaje("Pedido " + seleccionado.getCodigo() + " eliminado.");
            } catch (DAOException e) {
                mostrarMensaje("No se pudo eliminar: " + e.getMessage());
            }
        } else {
            mostrarMensaje("Eliminación cancelada.");
        }
    }

    /**
     * Abre el formulario en una ventana secundaria.
     * Si "pedido" es null, el formulario registra uno nuevo; si no, lo edita.
     */
    private void abrirFormulario(PedidoPasteleria pedido) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("pedido-form-view.fxml"));
            Parent raiz = loader.load();

            // Datos que van HACIA el formulario: el Repository y el pedido a editar.
            PedidoFormController formController = loader.getController();
            formController.setDatos(repository, pedido);

            Stage ventana = new Stage();
            ventana.setTitle(pedido == null ? "Nuevo pedido" : "Editar pedido");
            ventana.initModality(Modality.APPLICATION_MODAL);   // bloquea la ventana principal
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();                               // espera a que se cierre

            // Dato que VUELVE del formulario: el pedido guardado (o null si se canceló).
            PedidoPasteleria guardado = formController.getPedidoGuardado();
            if (guardado != null) {
                actualizarTabla();
                mostrarMensaje("Pedido " + guardado.getCodigo() + " guardado. Precio: $" + guardado.calcularPrecio());
            }

        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void configurarTabla() {
        codigoColumn.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        tipoColumn.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        clienteColumn.setCellValueFactory(new PropertyValueFactory<>("nombreCliente"));
        saborColumn.setCellValueFactory(new PropertyValueFactory<>("sabor"));
        estadoColumn.setCellValueFactory(new PropertyValueFactory<>("estado"));

        // Polimorfismo: cada fila llama al calcularPrecio() de su propio tipo.
        precioColumn.setCellValueFactory(cell ->
            new ReadOnlyObjectWrapper<>(cell.getValue().calcularPrecio()));
        horasColumn.setCellValueFactory(cell ->
            new ReadOnlyObjectWrapper<>(cell.getValue().calcularHorasPreparacion()));
    }

    private void cargarPedidos() {
        try {
            repository.cargarDatos();
            actualizarTabla();
            mostrarMensaje("Pedidos cargados: " + pedidos.size());
        } catch (DAOException e) {
            pedidos.clear();
            actualizarIndicadores();
            mostrarMensaje("No se pudo conectar con la base de datos: " + e.getMessage());
        }
    }

    /**
     * Copia los pedidos del Repository a la lista observable y actualiza los indicadores.
     * Se llama al cargar y después de registrar, editar o eliminar.
     */
    private void actualizarTabla() {
        pedidos.setAll(repository.getPedidos());
        actualizarIndicadores();
    }

    /** I4: muestra la cantidad de pedidos registrados y la suma de sus precios. */
    private void actualizarIndicadores() {
        cantidadLabel.setText("Pedidos registrados: " + repository.contarPedidos());
        totalLabel.setText("Total en pedidos: $" + repository.calcularTotalPrecios());
    }

    /** RF3: muestra solo los pedidos cuyo código, cliente o RUT contiene el texto. */
    private void aplicarFiltro(String texto) {
        String buscado = texto == null ? "" : texto.trim().toLowerCase();

        pedidosFiltrados.setPredicate(pedido -> {
            if (buscado.isEmpty()) {
                return true;
            }
            boolean coincideCodigo = pedido.getCodigo().toLowerCase().contains(buscado);
            boolean coincideNombre = pedido.getCliente().getNombre().toLowerCase().contains(buscado);
            boolean coincideRut = pedido.getCliente().getRut().toLowerCase().contains(buscado);
            return coincideCodigo || coincideNombre || coincideRut;
        });
    }

    private void mostrarMensaje(String mensaje) {
        mensajeLabel.setText(mensaje == null ? "" : mensaje);
    }
}
