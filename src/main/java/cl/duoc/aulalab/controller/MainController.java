package cl.duoc.aulalab.controller;

import cl.duoc.aulalab.dao.InstitucionDAOMySQL;
import cl.duoc.aulalab.dao.ReservaTallerDAOMySQL;
import cl.duoc.aulalab.exception.DatoInvalidoException;
import cl.duoc.aulalab.exception.PersistenciaException;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;
import cl.duoc.aulalab.repository.AulaLabRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleListProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML
    private TextField txtBuscar;

    @FXML
    private ComboBox<String> cboTipo;

    @FXML
    private TableView<ReservaTaller> tblReservas;

    @FXML
    private TableColumn<ReservaTaller, String> colCodigo;

    @FXML
    private TableColumn<ReservaTaller, String> colDescripcion;

    @FXML
    private TableColumn<ReservaTaller, String> colTipo;

    @FXML
    private TableColumn<ReservaTaller, String> colInstitucion;

    @FXML
    private TableColumn<ReservaTaller, Integer> colSesiones;

    @FXML
    private TableColumn<ReservaTaller, String> colEstado;

    @FXML
    private TableColumn<ReservaTaller, Double> colValor;

    @FXML
    private Button btnNuevaReserva;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    private AulaLabRepository repository;

    private ObservableList<ReservaTaller> reservas =
            FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        repository = new AulaLabRepository(
                new InstitucionDAOMySQL(),
                new ReservaTallerDAOMySQL());

        configurarColumnas();
        configurarFiltros();
        cargarReservas();

    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getCodigo()));

        colDescripcion.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getDescripcion()));

        colTipo.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue() instanceof TallerQuimica
                                ? "Quimica" : "Robótica"));

        colInstitucion.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getInstitucion().getNombre()));

        colSesiones.setCellValueFactory(dato ->
                new SimpleIntegerProperty(
                        dato.getValue().getCantidadSesiones()).asObject());

        colEstado.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getEstado()));

        colValor.setCellValueFactory(dato ->
                new SimpleDoubleProperty(
                        dato.getValue().calcularValor()).asObject());

    }

    private void cargarReservas() {
        reservas.setAll(repository.listarReservas());
        filtrarReservas();
    }

    private void configurarFiltros() {
        cboTipo.getItems().addAll("Todos", "Química", "Robótica");
        cboTipo.setValue("Todos");

        txtBuscar.textProperty().addListener(
                (obs, anterior, nuevo) -> filtrarReservas());

        cboTipo.valueProperty().addListener(
                (obs, anterior, nuevo) -> filtrarReservas());

    }

    private void filtrarReservas() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        String tipo = cboTipo.getValue();

        ObservableList<ReservaTaller> filtradas =
                FXCollections.observableArrayList();
        for (ReservaTaller reserva : reservas) {
            boolean coincideTexto =
                    reserva.getCodigo().toLowerCase().contains(texto)
                    || reserva.getDescripcion().toLowerCase().contains(texto)
                    || reserva.getInstitucion().getNombre()
                            .toLowerCase().contains(texto);

            boolean coincideTipo =
                    "Todos".equals(tipo)
                            || ("Química".equals(tipo) && reserva instanceof TallerQuimica)
                            || ("Robótica".equals(tipo) && reserva instanceof TallerRobotica);
            if (coincideTexto && coincideTipo) {
                filtradas.add(reserva);
            }
        }
        tblReservas.setItems(filtradas);

    }

    @FXML
    private void nuevaReserva() {
        abrirFormulario(null);

    }

    @FXML
    private void editarReserva() {
        ReservaTaller reserva =
                tblReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) {
            mostrarError("Debe seleccionar una reserva.");
            return;
        }
        abrirFormulario(reserva);

    }

    @FXML
    private void eliminarReserva() {
        ReservaTaller reserva =
                tblReservas.getSelectionModel().getSelectedItem();

        if (reserva == null) {
            mostrarError("Debe selecionar una reserva.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar reserva");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("¿Desea eliminar la reserva?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();

        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try{
                repository.eliminarReserva(reserva.getCodigo());
                cargarReservas();
                mostrarInformacion("Reserva eliminada correctamente.");

            } catch (DatoInvalidoException | PersistenciaException e) {
                mostrarError(e.getMessage());
            }
        }

    }

    private void abrirFormulario(ReservaTaller reserva) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/view/formulario_view.fxml"));

            Parent root = loader.load();
            FormularioController controller = loader.getController();
            controller.setRepository(repository);
            controller.setReserva(reserva);
            Stage stage = new Stage();
            stage.setTitle("Formulario de reserva");
            Scene scene = new Scene(root);

            scene.getStylesheets().add(
                    getClass().getResource("/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            cargarReservas();
        } catch (IOException e) {
            mostrarError(e.getMessage());
        }

    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("ERROR");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();

    }

    private void mostrarInformacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("Información");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();

    }
}
