module com.dulceencargo {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.dulceencargo to javafx.fxml;
    opens com.dulceencargo.controller to javafx.fxml;
    opens com.dulceencargo.model to javafx.base;

    exports com.dulceencargo;
    exports com.dulceencargo.model;
}
