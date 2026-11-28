module com.example.billboard {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.example.billboard to javafx.fxml, javafx.base;
    exports com.example.billboard;
}