module cl.duoc.verdeurbano {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.verdeurbano.controller to javafx.fxml;
    exports cl.duoc.verdeurbano;
}