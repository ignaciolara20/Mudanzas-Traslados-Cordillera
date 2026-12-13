module org.example.mudanzas_traslados_cordillera {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens org.example.mudanzas_traslados_cordillera to javafx.fxml;
    exports org.example.mudanzas_traslados_cordillera;
    exports controller;
    exports Conexion;
    opens controller to javafx.fxml;
}