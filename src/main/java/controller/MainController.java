package controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.*;
import servicio.RegistroTraslado;


public class MainController {

    @FXML private Button btnNuevoServicio, btnAvanzarEstado, btnEliminar;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;

    @FXML private TableView<ServicioTraslado> tablaServicios;
    @FXML private TableColumn<ServicioTraslado, String> colId, colRut, colCliente, colTipo, colFecha, colRuta, colEstado;
    @FXML private TableColumn<ServicioTraslado, Integer> colCosto, colAsegurado;
    @FXML private Label lblCantidad, lblTotalIngresos, lblTotalAsegurado, lblMensaje;

    private final RegistroTraslado registroTraslado = new RegistroTraslado();
    private final ObservableList<ServicioTraslado> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<ServicioTraslado> listaFiltrada;

    @FXML
    public void initialize() {
        cmbFiltroEstado.setItems(FXCollections.observableArrayList("Todos", "Agendado", "En ruta", "Entregado", "Cerrado"));
        cmbFiltroEstado.setValue("Todos");

        configurarColumnas();
        configurarFiltrosDinamicos();
        recargarDesdeBD();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdServicio()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getRut()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreCompleto()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(obtenerNombreTipo(c.getValue())));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().toString()));
        colRuta.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getComunaOrigen() + " hacia " + c.getValue().getComunaDestino()));
        colCosto.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().calcularCostoTotal()).asObject());
        colAsegurado.setCellValueFactory(c -> {
            int monto = (c.getValue() instanceof Asegurable a) ? a.montoAsegurado() : 0;
            return new SimpleIntegerProperty(monto).asObject();
        });
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
    }

    private String obtenerNombreTipo(ServicioTraslado s) {
        if (s instanceof MudanzaResidencial) return "Mudanza";
        if (s instanceof ObjetoEspecial) return "Objeto especial";
        if (s instanceof Flete) return "Flete";
        return "Servicio";
    }

    private void configurarFiltrosDinamicos() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaServicios.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String estadoSeleccionado = cmbFiltroEstado.getValue();

        listaFiltrada.setPredicate(servicio -> {
            boolean coincideEstado = estadoSeleccionado == null
                    || "Todos".equals(estadoSeleccionado)
                    || servicio.getEstado().equalsIgnoreCase(estadoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || servicio.getIdServicio().toLowerCase().contains(texto)
                    || servicio.getCliente().getRut().toLowerCase().contains(texto)
                    || servicio.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || servicio.getComunaOrigen().toLowerCase().contains(texto)
                    || servicio.getComunaDestino().toLowerCase().contains(texto);

            return coincideEstado && coincideTexto;
        });

        actualizarTotales();
    }

    private void recargarDesdeBD() {
        try {
            listaMaestra.setAll(registroTraslado.listarTodosLosServicios());
            aplicarFiltros();
        } catch (Exception e) {
            mostrarAlerta("Error de Base de Datos", e.getMessage());
        }
    }

    private void actualizarTotales() {
        lblCantidad.setText("Servicios visibles: " + listaFiltrada.size());
        lblTotalIngresos.setText("Total Ingresos: $" + registroTraslado.calcularTotalIngresos(listaFiltrada));
        lblTotalAsegurado.setText("Total Asegurado: $" + registroTraslado.calcularTotalAsegurado(listaFiltrada));
    }

    @FXML
    private void abrirVentanaNuevoServicio() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/mudanzas_traslados_cordillera/nuevo-servicio-view.fxml"));
            Parent root = loader.load();

            NuevoServicioController secundario = loader.getController();
            secundario.setRegistroTraslado(registroTraslado);

            Stage modal = new Stage();
            modal.setTitle("Nuevo Servicio - Mudanzas Cordillera");
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(new Scene(root));
            modal.showAndWait();

            if (secundario.getServicioCreado() != null) {
                recargarDesdeBD();
            }
        } catch (Exception e) {
            mostrarAlerta("Error al abrir ventana", e.getMessage());
        }
    }

    @FXML
    private void avanzarEstado() {
        ServicioTraslado seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Seleccione un servicio de la tabla para avanzar su estado.");
            return;
        }
        try {
            boolean avanzo = registroTraslado.avanzarEstadoServicio(seleccionado);
            if (avanzo) {
                tablaServicios.refresh();
                aplicarFiltros();
                mostrarAlerta("Estado actualizado", "El servicio pasó a: " + seleccionado.getEstado());
            } else {
                mostrarAlerta( "Sin cambios", "El servicio ya está en estado Cerrado.");
            }
        } catch (Exception e) {
            mostrarAlerta("Error", e.getMessage());
        }
    }

    @FXML
    private void eliminarServicio() {
        ServicioTraslado seleccionado = tablaServicios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selección requerida", "Seleccione un servicio de la tabla para eliminar.");
            return;
        }
            try {
                if (registroTraslado.eliminarServicio(seleccionado.getIdServicio())){
                    listaMaestra.remove(seleccionado);
                    aplicarFiltros();
                    mostrarAlerta("Eliminado", "servicio" + seleccionado.getIdServicio()+ "eliminado correctamente");
                }
            }   catch (Exception e) {
                mostrarAlerta("Error al eliminar", e.getMessage());
            }
    }
    private void mostrarAlerta(String titulo, String mensaje) {
        if (lblMensaje != null){
            lblMensaje.setText(titulo + ": "+ mensaje);
        }
    }

}
