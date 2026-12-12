module org.example.mudanzas_traslados_cordillera {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.mudanzas_traslados_cordillera to javafx.fxml;
    exports org.example.mudanzas_traslados_cordillera;
    exports controller;
    opens controller to javafx.fxml;
}