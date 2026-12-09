package cl.duoc.aulalab.controller;

import cl.duoc.aulalab.exception.DatoInvalidoException;
import cl.duoc.aulalab.exception.PersistenciaException;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;
import cl.duoc.aulalab.repository.AulaLabRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class FormularioController {

    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<String> cboTipo;

    @FXML
    private TextArea txtDescripcion;

    @FXML
    private TextField txtSesiones;

    @FXML
    private ComboBox<String> cboEstado;

    @FXML
    private ComboBox<Institucion> cboInstitucion;

    @FXML
    private CheckBox chkNuevaInstitucion;

    @FXML
    private TextField txtCodigoInstitucion;

    @FXML
    private TextField txtNombreInstitucion;

    @FXML
    private TextField txtCorreoInstitucion;

    @FXML
    private TextField txtParticipantes;

    @FXML
    private ComboBox<String> cboNivel;

    @FXML
    private ComboBox<String> cboKit;

    @FXML
    private ComboBox<String> cboModalidad;

    @FXML
    private Button btnGuardar;

    @FXML
    private Button btnCancelar;

    private AulaLabRepository repository;
    private ReservaTaller reserva;

    @FXML
    private void initialize() {
        configurarCombos();
        cboTipo.valueProperty().addListener(
                (obs, anterior, nuevo) -> ajustarCampos());

        chkNuevaInstitucion.selectedProperty().addListener(
                (obs, anterior, nuevo) -> ajustarCamposInstitucion());

        ajustarCampos();
        ajustarCamposInstitucion();

    }

    public void setRepository(AulaLabRepository repository) {
        this.repository = repository;
        cargarInstituciones();

    }

    public void setReserva(ReservaTaller reserva) {
        this.reserva = reserva;

        if (reserva != null) {
            cargarDatosReserva();

            txtCodigo.setDisable(true);
            cboTipo.setDisable(true);
            cboEstado.setDisable(false);
        } else {
            cboEstado.setValue("Pendiente");

            txtCodigo.setDisable(false);
            cboTipo.setDisable(false);
            cboEstado.setDisable(true);
        }

    }

    private void configurarCombos() {
        cboTipo.getItems().addAll("Química", "Robótica");

        cboEstado.getItems().addAll(
                "Pendiente", "En proceso", "Finalizada");

        cboNivel.getItems().addAll("Inicial", "Avanzado");

        cboKit.getItems().addAll("Basico", "Completo");

        cboModalidad.getItems().addAll("Guiada", "Autonoma");

        cboTipo.setValue("Química");
        cboEstado.setValue("Pendiente");

    }

    private void cargarInstituciones() {
        cboInstitucion.getItems().setAll(
                repository.listarInstituciones());

    }

    private void ajustarCampos() {
        boolean esQuimica = "Química".equals(cboTipo.getValue());

        txtParticipantes.setDisable(!esQuimica);
        cboNivel.setDisable(!esQuimica);

        cboKit.setDisable(esQuimica);
        cboModalidad.setDisable(esQuimica);

    }

    private void ajustarCamposInstitucion() {
        boolean nuevaInstitucion = chkNuevaInstitucion.isSelected();

        cboInstitucion.setDisable(nuevaInstitucion);

        txtCodigoInstitucion.setDisable(!nuevaInstitucion);
        txtNombreInstitucion.setDisable(!nuevaInstitucion);
        txtCorreoInstitucion.setDisable(!nuevaInstitucion);

    }

    private void cargarDatosReserva() {
        txtCodigo.setText(reserva.getCodigo());
        txtDescripcion.setText(reserva.getDescripcion());
        txtSesiones.setText(String.valueOf(reserva.getCantidadSesiones()));
        cboEstado.setValue(reserva.getEstado());

        for (Institucion institucion : cboInstitucion.getItems()) {
            if (institucion.getCodigo().equals(
                    reserva.getInstitucion().getCodigo())) {
                cboInstitucion.setValue(institucion);
                break;
            }
        }

        if (reserva instanceof TallerQuimica quimica) {
            cboTipo.setValue("Química");
            txtParticipantes.setText(
                    String.valueOf(quimica.getParticipantes()));
            cboNivel.setValue(quimica.getNivel());

        } else if (reserva instanceof TallerRobotica robotica) {
            cboTipo.setValue("Robótica");
            cboKit.setValue(robotica.getKit());
            cboModalidad.setValue(robotica.getModalidad());
        }

    }

    @FXML
    private void guardar() {
        try {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            int sesiones = Integer.parseInt(txtSesiones.getText().trim());
            String estado = cboEstado.getValue();
            String tipo = cboTipo.getValue();

            Institucion institucion;
            ReservaTaller nuevaReserva;

            if (chkNuevaInstitucion.isSelected()) {
                institucion = new Institucion(
                        txtCodigoInstitucion.getText().trim(),
                        txtNombreInstitucion.getText().trim(),
                        txtCorreoInstitucion.getText().trim()
                );
            } else {
                institucion = cboInstitucion.getValue();
            }

            if (institucion == null) {
                throw new DatoInvalidoException(
                        "Debe seleccionar una institución.");
            }

            if ("Química".equals(tipo)) {
                int participantes = Integer.parseInt(
                        txtParticipantes.getText().trim());

                String nivel = cboNivel.getValue();

                nuevaReserva = new TallerQuimica(
                        codigo, descripcion, sesiones, estado,
                        institucion, participantes, nivel
                );

            } else if ("Robótica".equals(tipo)) {
                String kit = cboKit.getValue();
                String modalidad = cboModalidad.getValue();

                nuevaReserva = new TallerRobotica(
                        codigo, descripcion, sesiones, estado,
                        institucion, kit, modalidad
                );

            } else {
                throw new DatoInvalidoException(
                        "Debe seleccionar un tipo de taller.");
            }

            if (chkNuevaInstitucion.isSelected()) {
                repository.registrarInstitucion(institucion);
            }

            if (reserva == null) {
                repository.registrarReserva(nuevaReserva);
                mostrarInformacion("Reserva registrada correctamente.");
            } else {
                repository.actualizarReserva(nuevaReserva);
                mostrarInformacion("Reserva actualizada correctamente.");
            }

            cerrarVentana();


        } catch (NumberFormatException e) {
            mostrarError("Debe ingresar valores numéricos válidos.");
        } catch (DatoInvalidoException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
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