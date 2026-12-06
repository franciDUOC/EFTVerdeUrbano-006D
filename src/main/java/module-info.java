module cl.duoc.verdeurbano {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.verdeurbano to javafx.fxml;
    exports cl.duoc.verdeurbano;
}