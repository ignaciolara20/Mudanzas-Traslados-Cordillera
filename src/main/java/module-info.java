module org.example.mudanzas_traslados_cordillera {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.mudanzas_traslados_cordillera to javafx.fxml;
    opens model to javafx.base;
    opens controller to javafx.fxml;

    exports org.example.mudanzas_traslados_cordillera;
    exports controller;
    exports Conexion;
    exports model;
    exports dao;
    exports servicio;
}