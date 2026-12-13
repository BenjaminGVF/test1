# Dulce Encargo (JavaFX + MVC + DAO/Repository + MySQL)

Aplicación de escritorio para gestionar los pedidos de una pastelería a pedido:
tortas, cupcakes y galletas decoradas, asociados a sus clientes.

## Variantes

- **R2 – Límite por cliente:** un cliente puede tener como máximo 3 pedidos (`PasteleriaRepository.validarLimitePorCliente`).
- **I4 – Indicadores permanentes:** la vista principal muestra siempre la cantidad de pedidos y la suma de sus precios (`PedidoController.actualizarIndicadores`).

## Estructura

| Capa | Archivo |
|---|---|
| Inicio | `App.java` |
| Modelo | `model/PedidoPasteleria.java` (abstracta), `Torta`, `Cupcakes`, `GalletasDecoradas`, `Cliente`, interfaz `Preparable` |
| Conexión | `config/ConexionDB.java` |
| DAO (contrato) | `dao/PedidoDAO.java`, `dao/ClienteDAO.java` |
| DAO (MySQL) | `dao/PedidoDAOImpl.java`, `dao/ClienteDAOImpl.java` |
| Repository | `repository/PasteleriaRepository.java` |
| Controladores | `controller/PedidoController.java` (vista principal), `controller/PedidoFormController.java` (formulario) |
| Vistas | `resources/com/dulceencargo/pedido-view.fxml`, `pedido-form-view.fxml` |
| Base de datos | `dulce_encargo_mysql.sql` y su modelo entidad-relación `MER_dulce_encargo.png` |

Flujo de una operación: vista → controlador → Repository → DAO (interfaz) → DAOImpl → MySQL,
y de vuelta: Repository actualiza su lista → controlador la copia a la lista observable → la tabla se refresca.

## Cómo ejecutar

1. Inicia MySQL (por ejemplo, con Laragon).
2. Ejecuta `dulce_encargo_mysql.sql`.
3. Si tu usuario o clave de MySQL no son `root` y vacía, cámbialos en `ConexionDB`.
4. `mvn clean javafx:run`
