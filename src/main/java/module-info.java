module cl.duoc.aulalab {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens cl.duoc.aulalab to javafx.fxml;
    opens cl.duoc.aulalab.controller to javafx.fxml;
    exports cl.duoc.aulalab;
}