package org.example.mudanzas_traslados_cordillera;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

public class MainController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
    @FXML
    private CheckBox chkAyudantes;



    @FXML
    private ComboBox<String> cbServicio;

    @FXML
    private ComboBox<String> cbAyudantes;


    public void initialize() {
        cbServicio.getItems().addAll("Mudanza", "Objeto especial", "Flete");
        cbAyudantes.getItems().addAll("1", "2", "3");
    }
}
