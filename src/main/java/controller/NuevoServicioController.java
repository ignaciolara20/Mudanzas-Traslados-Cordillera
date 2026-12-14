package controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Cliente;
import model.ServicioTraslado;
import servicio.RegistroTraslado;

import java.time.LocalDate;

public class NuevoServicioController {

    @FXML private TextField txtRut, txtNombre, txtTelefono;
    @FXML private Button btnBuscarCliente, btnCancelar, btnGuardar;
    @FXML private ComboBox<String> cmbTipoServicio, cmbTipoObjeto;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtOrigen, txtDestino, txtDistancia;

    @FXML private VBox boxMudanza, boxObjetoEspecial, boxFlete;
    @FXML private TextField txtAmbientes, txtPisos, txtPeso, txtAyudantes;
    @FXML private CheckBox chkEmbalaje;
    @FXML private Label lblMensaje;

    private RegistroTraslado registroTraslado;
    private ServicioTraslado servicioCreado;

    public void setRegistroTraslado(RegistroTraslado registroTraslado) {
        this.registroTraslado = registroTraslado;
    }

    public ServicioTraslado getServicioCreado() {
        return servicioCreado;
    }

    @FXML
    public void initialize() {
        cmbTipoServicio.setItems(FXCollections.observableArrayList("Mudanza", "Objeto especial", "Flete"));
        cmbTipoObjeto.setItems(FXCollections.observableArrayList("piano", "caja fuerte", "obra de arte"));
        dpFecha.setValue(LocalDate.now());
    }

    @FXML
    private void cambiarTipoServicio() {
        String tipo = cmbTipoServicio.getValue();
        mostrarPanel(boxMudanza, "Mudanza".equals(tipo));
        mostrarPanel(boxObjetoEspecial, "Objeto especial".equals(tipo));
        mostrarPanel(boxFlete, "Flete".equals(tipo));
        if (txtRut.getScene() != null && txtRut.getScene().getWindow() != null) {
            txtRut.getScene().getWindow().sizeToScene();
        }
    }

    private void mostrarPanel(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    @FXML
    private void buscarCliente() {
        String rut = txtRut.getText() == null ? "" : txtRut.getText().trim();
        if (rut.isEmpty()) {
            mostrarAlerta("Campo vacío", "Ingrese un RUT para buscar.");
            return;
        }
        try {
            Cliente c = registroTraslado.buscarCliente(rut);
            if (c != null) {
                txtNombre.setText(c.getNombreCompleto());
                txtTelefono.setText(c.getNumeroTelefonico());
                mostrarAlerta( "Cliente encontrado", "Se cargaron los datos del cliente.");
            } else {
                mostrarAlerta( "Cliente nuevo", "RUT no registrado. Complete nombre y teléfono para crearlo.");
            }
        } catch (Exception e) {
            mostrarAlerta("Error de búsqueda", e.getMessage());
        }
    }

    @FXML
    private void guardarServicio() {
        try {
            validarCamposComunes();

            Cliente cliente = registroTraslado.registrarClientePorRut(
                    txtRut.getText().trim(),
                    txtNombre.getText().trim(),
                    txtTelefono.getText().trim()
            );

            LocalDate fecha = dpFecha.getValue();
            String origen = txtOrigen.getText().trim();
            String destino = txtDestino.getText().trim();
            int distancia = parsearEntero(txtDistancia.getText(), "Distancia en km");

            switch (cmbTipoServicio.getValue()) {
                case "Mudanza" -> {
                    int ambientes = parsearEntero(txtAmbientes.getText(), "Cantidad de ambientes");
                    servicioCreado = registroTraslado.registrarMudanza(
                            cliente, fecha, origen, destino, distancia, ambientes, chkEmbalaje.isSelected());
                }
                case "Objeto especial" -> {
                    if (cmbTipoObjeto.getValue() == null) {
                        throw new IllegalArgumentException("Debe seleccionar el tipo de objeto especial.");
                    }
                    int pisos = parsearEntero(txtPisos.getText(), "Pisos por escalera");
                    servicioCreado = registroTraslado.registrarObjetoEspecial(
                            cliente, fecha, origen, destino, distancia, cmbTipoObjeto.getValue(), pisos);
                }
                case "Flete" -> {
                    int peso = parsearEntero(txtPeso.getText(), "Peso en kg");
                    int ayudantes = parsearEntero(txtAyudantes.getText(), "Cantidad de ayudantes");
                    servicioCreado = registroTraslado.registrarFlete(
                            cliente, fecha, origen, destino, distancia, peso, ayudantes);
                }
            }
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarAlerta( "Validación de formulario", e.getMessage());
        } catch (Exception e) {
            mostrarAlerta("Error al guardar", e.getMessage());
        }
    }

    private void validarCamposComunes() {
        if (txtRut.getText() == null || txtRut.getText().isBlank())
            throw new IllegalArgumentException("El RUT del cliente es obligatorio.");
        if (txtNombre.getText() == null || txtNombre.getText().isBlank())
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        if (txtTelefono.getText() == null || !txtTelefono.getText().trim().matches("\\d{9}"))
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos numéricos.");
        if (cmbTipoServicio.getValue() == null)
            throw new IllegalArgumentException("Debe seleccionar un tipo de servicio.");
        if (dpFecha.getValue() == null)
            throw new IllegalArgumentException("Debe seleccionar una fecha válida.");
        if (txtOrigen.getText() == null || txtOrigen.getText().isBlank())
            throw new IllegalArgumentException("La comuna de origen es obligatoria.");
        if (txtDestino.getText() == null || txtDestino.getText().isBlank())
            throw new IllegalArgumentException("La comuna de destino es obligatoria.");
    }

    private int parsearEntero(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' no puede estar vacío.");
        }
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El campo '" + nombreCampo + "' debe ser un número entero válido.");
        }
    }

    @FXML
    private void cancelar() {
        servicioCreado = null;
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        if (lblMensaje != null){
            lblMensaje.setText(titulo + ":" + mensaje);
        }
    }
}
