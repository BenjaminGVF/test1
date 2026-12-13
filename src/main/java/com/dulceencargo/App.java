package com.dulceencargo;

import java.io.IOException;

import com.dulceencargo.controller.PedidoController;
import com.dulceencargo.dao.ClienteDAO;
import com.dulceencargo.dao.ClienteDAOImpl;
import com.dulceencargo.dao.PedidoDAO;
import com.dulceencargo.dao.PedidoDAOImpl;
import com.dulceencargo.repository.PasteleriaRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase de inicio de la aplicación JavaFX.
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // 1. Se arma la capa de datos. Aquí (y solo aquí) se nombran las clases
        //    concretas del DAO; el Repository recibe las interfaces.
        PedidoDAO pedidoDAO = new PedidoDAOImpl();
        ClienteDAO clienteDAO = new ClienteDAOImpl();
        PasteleriaRepository repository = new PasteleriaRepository(pedidoDAO, clienteDAO);

        // 2. Se carga la vista principal y se le entrega el Repository a su controlador.
        FXMLLoader loader = new FXMLLoader(App.class.getResource("pedido-view.fxml"));
        Parent raiz = loader.load();
        PedidoController controller = loader.getController();
        controller.setRepository(repository);

        stage.setTitle("Dulce Encargo - Gestión de Pedidos");
        stage.setScene(new Scene(raiz, 1000, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
