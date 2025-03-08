module com.example.cmpt434project {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;


    opens com.example.cmpt434project to javafx.fxml;
    exports com.example.cmpt434project;
}