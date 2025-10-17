module com.example.tabla_hash {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.tabla_hash to javafx.fxml;
    exports com.example.tabla_hash;
}