module com.example.cmpt434project {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.cmpt434project to javafx.fxml;
    exports com.example.cmpt434project;
}