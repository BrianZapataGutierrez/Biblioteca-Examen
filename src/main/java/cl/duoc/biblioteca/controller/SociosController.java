package cl.duoc.biblioteca.controller;

import cl.duoc.biblioteca.model.Socio;
import cl.duoc.biblioteca.model.TipoSocio;
import cl.duoc.biblioteca.repository.SocioDAO;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDateTime;

public class SociosController {

    @FXML private TextField txtNombre;
    @FXML private TextField txtRut;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtDireccion;
    @FXML private ComboBox<TipoSocio> cmbTipoSocio;

    @FXML private TableView<Socio> tablaSocios;
    @FXML private TableColumn<Socio, Integer> colId;
    @FXML private TableColumn<Socio, String> colNombre;
    @FXML private TableColumn<Socio, String> colRut;
    @FXML private TableColumn<Socio, String> colTelefono;
    @FXML private TableColumn<Socio, String> colCorreo;
    @FXML private TableColumn<Socio, String> colDireccion;
    @FXML private TableColumn<Socio, LocalDateTime> colFecha;
    @FXML private TableColumn<Socio, TipoSocio> colTipoSocio;

    private final SocioDAO socioDAO = new SocioDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));
        colDireccion.setCellValueFactory(new PropertyValueFactory<>("direccion"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaRegistro"));
        colTipoSocio.setCellValueFactory(new PropertyValueFactory<>("tipoSocio"));

        cmbTipoSocio.getItems().setAll(TipoSocio.values());
        cmbTipoSocio.setValue(TipoSocio.GENERAL);

        tablaSocios.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, socio) -> {
                    if (socio != null) {
                        txtNombre.setText(socio.getNombre());
                        txtRut.setText(socio.getRut());
                        txtTelefono.setText(socio.getTelefono());
                        txtCorreo.setText(socio.getCorreo());
                        txtDireccion.setText(socio.getDireccion());
                        cmbTipoSocio.setValue(socio.getTipoSocio());
                    }
                });

        actualizar();
    }

    @FXML
    private void agregar() {
        try {
            validarCampos();
            Socio socio = crearSocio(0);

            if (socioDAO.agregar(socio)) {
                mostrarMensaje("Socio agregado correctamente.");
                actualizar();
                limpiarCampos();
            }
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void modificar() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un socio.");
            return;
        }

        try {
            validarCampos();
            Socio socio = crearSocio(seleccionado.getId());

            if (socioDAO.modificar(socio)) {
                mostrarMensaje("Socio modificado correctamente.");
                actualizar();
                limpiarCampos();
            }
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Socio seleccionado = tablaSocios.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un socio.");
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Deseas eliminar este socio?",
                ButtonType.YES,
                ButtonType.NO
        );

        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            if (socioDAO.eliminar(seleccionado.getId())) {
                mostrarMensaje("Socio eliminado correctamente.");
                actualizar();
                limpiarCampos();
            }
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void actualizar() {
        try {
            tablaSocios.getItems().setAll(socioDAO.listar());
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private Socio crearSocio(int id) {
        Socio socio = new Socio(
                id,
                txtNombre.getText().trim(),
                txtRut.getText().trim(),
                txtTelefono.getText().trim(),
                txtCorreo.getText().trim(),
                txtDireccion.getText().trim(),
                null
        );

        socio.setTipoSocio(cmbTipoSocio.getValue());
        return socio;
    }

    private void validarCampos() {
        if (txtNombre.getText().isBlank() || txtRut.getText().isBlank()) {
            throw new IllegalArgumentException("Nombre y RUT son obligatorios.");
        }

        if (!txtRut.getText().trim().matches("(?i)\\d{7,8}-[0-9k]")) {
            throw new IllegalArgumentException(
                    "Formato de RUT inválido. Ejemplo: 12345678-9");
        }

        String correo = txtCorreo.getText().trim();
        if (!correo.isEmpty() && !correo.matches("^[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Correo electrónico inválido.");
        }

        if (cmbTipoSocio.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el tipo de socio.");
        }
    }

    private void limpiarCampos() {
        tablaSocios.getSelectionModel().clearSelection();
        txtNombre.clear();
        txtRut.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
        cmbTipoSocio.setValue(TipoSocio.GENERAL);
    }

    private void mostrarMensaje(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}