module com.example.tareaarchivos {
    requires javafx.controls;
    requires javafx.fxml;

    exports Modelo;
    opens com.example.tareaarchivos to javafx.fxml;
    exports com.example.tareaarchivos;
}