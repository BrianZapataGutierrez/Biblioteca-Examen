package cl.duoc.biblioteca.controller;

import cl.duoc.biblioteca.model.Descontable;
import cl.duoc.biblioteca.model.Libro;
import cl.duoc.biblioteca.model.Prestamo;
import cl.duoc.biblioteca.model.Socio;
import cl.duoc.biblioteca.model.TipoSocio;
import cl.duoc.biblioteca.repository.LibroDAO;
import cl.duoc.biblioteca.repository.PrestamoDAO;
import cl.duoc.biblioteca.repository.SocioDAO;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

public class PrestamosController {

    @FXML private ComboBox<Integer> cmbSocio;
    @FXML private ComboBox<Integer> cmbLibro;
    @FXML private DatePicker fechaPrestamo;
    @FXML private DatePicker fechaDevolucion;

    @FXML private ComboBox<TipoSocio> cmbTipoSocio;
    @FXML private TextField txtPrecioBase;
    @FXML private Label lblDescuento;
    @FXML private Label lblTotalArriendo;

    @FXML private TableView<Prestamo> tablaPrestamos;
    @FXML private TableColumn<Prestamo, Integer> colId;
    @FXML private TableColumn<Prestamo, Integer> colSocio;
    @FXML private TableColumn<Prestamo, Integer> colLibro;
    @FXML private TableColumn<Prestamo, LocalDateTime> colPrestamo;
    @FXML private TableColumn<Prestamo, LocalDate> colDevolucion;
    @FXML private TableColumn<Prestamo, String> colEstado;

    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final SocioDAO socioDAO = new SocioDAO();
    private final LibroDAO libroDAO = new LibroDAO();

    private final Map<Integer, String> nombresSocios = new TreeMap<>();
    private final Map<Integer, TipoSocio> tiposSocios = new TreeMap<>();
    private final Map<Integer, String> titulosLibros = new TreeMap<>();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSocio.setCellValueFactory(new PropertyValueFactory<>("socioId"));
        colLibro.setCellValueFactory(new PropertyValueFactory<>("libroId"));
        colPrestamo.setCellValueFactory(new PropertyValueFactory<>("fechaPrestamo"));
        colDevolucion.setCellValueFactory(new PropertyValueFactory<>("fechaDevolucion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        fechaPrestamo.setValue(LocalDate.now());

        cmbSocio.setConverter(conversorId(nombresSocios));
        cmbLibro.setConverter(conversorId(titulosLibros));

        cmbTipoSocio.getItems().setAll(TipoSocio.values());
        cmbTipoSocio.setValue(TipoSocio.GENERAL);
        cmbTipoSocio.setDisable(true);

        cmbSocio.valueProperty().addListener(
                (obs, anterior, socioId) -> aplicarTipoSocio(socioId));

        txtPrecioBase.textProperty().addListener(
                (obs, anterior, nuevo) -> actualizarTotalArriendo());

        tablaPrestamos.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, prestamo) -> {
                    if (prestamo != null) {
                        cmbSocio.setValue(prestamo.getSocioId());
                        cmbLibro.setValue(prestamo.getLibroId());

                        fechaPrestamo.setValue(
                                prestamo.getFechaPrestamo() != null
                                        ? prestamo.getFechaPrestamo().toLocalDate()
                                        : null
                        );

                        fechaDevolucion.setValue(prestamo.getFechaDevolucion());
                    }
                });

        actualizarTotalArriendo();
        actualizar();
    }

    @FXML
    private void agregar() {
        try {
            validarCampos();

            if (!precioBaseValido()) {
                mostrarError("Ingresa un precio mayor que cero, sin puntos ni comas.");
                txtPrecioBase.requestFocus();
                return;
            }

            Prestamo prestamo = crearPrestamo(0, "PRESTADO");

            if (prestamoDAO.agregar(prestamo)) {
                mostrarMensaje("Arriendo registrado correctamente.\nTotal a pagar: "
                        + lblTotalArriendo.getText());
                actualizar();
                limpiarCampos();
            } else {
                mostrarError("No se pudo registrar el arriendo.");
            }

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void modificar() {
        Prestamo seleccionado =
                tablaPrestamos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un préstamo.");
            return;
        }

        try {
            validarCampos();

            Prestamo prestamo = crearPrestamo(
                    seleccionado.getId(),
                    seleccionado.getEstado()
            );

            if (prestamoDAO.modificar(prestamo)) {
                mostrarMensaje("Préstamo modificado correctamente.");
                actualizar();
                limpiarCampos();
            }

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Prestamo seleccionado =
                tablaPrestamos.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un préstamo.");
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Deseas eliminar este préstamo?",
                ButtonType.YES,
                ButtonType.NO
        );

        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            if (prestamoDAO.eliminar(seleccionado.getId())) {
                mostrarMensaje("Préstamo eliminado correctamente.");
                actualizar();
                limpiarCampos();
            }

        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void actualizar() {
        cargarOpcionesPrestamo();

        try {
            tablaPrestamos.getItems().setAll(prestamoDAO.listar());
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarOpcionesPrestamo() {
        try {
            Integer socioSeleccionado = cmbSocio.getValue();
            Integer libroSeleccionado = cmbLibro.getValue();

            var socios = socioDAO.listar();
            var libros = libroDAO.listar();

            nombresSocios.clear();
            tiposSocios.clear();

            for (Socio socio : socios) {
                nombresSocios.put(socio.getId(), socio.getNombre());
                tiposSocios.put(socio.getId(), socio.getTipoSocio());
            }

            titulosLibros.clear();

            for (Libro libro : libros) {
                titulosLibros.put(libro.getId(), libro.getTitulo());
            }

            cmbSocio.getItems().setAll(nombresSocios.keySet());
            cmbLibro.getItems().setAll(titulosLibros.keySet());

            cmbSocio.setValue(
                    socioSeleccionado != null && nombresSocios.containsKey(socioSeleccionado)
                            ? socioSeleccionado : null
            );

            cmbLibro.setValue(
                    libroSeleccionado != null && titulosLibros.containsKey(libroSeleccionado)
                            ? libroSeleccionado : null
            );

            aplicarTipoSocio(cmbSocio.getValue());

        } catch (Exception e) {
            mostrarError("No se pudieron cargar los socios y libros: " + e.getMessage());
        }
    }

    private void aplicarTipoSocio(Integer socioId) {
        TipoSocio tipo = socioId == null
                ? TipoSocio.GENERAL
                : tiposSocios.getOrDefault(socioId, TipoSocio.GENERAL);

        cmbTipoSocio.setValue(tipo);
        actualizarTotalArriendo();
    }

    private StringConverter<Integer> conversorId(Map<Integer, String> etiquetas) {
        return new StringConverter<>() {
            @Override
            public String toString(Integer id) {
                if (id == null) {
                    return "";
                }

                String etiqueta = etiquetas.get(id);
                return etiqueta == null ? id.toString() : id + " — " + etiqueta;
            }

            @Override
            public Integer fromString(String texto) {
                if (texto == null || texto.isBlank()) {
                    return null;
                }

                return Integer.valueOf(texto.split(" — ", 2)[0].trim());
            }
        };
    }

    private void actualizarTotalArriendo() {
        Descontable reglaDescuento = cmbTipoSocio.getValue();

        if (cmbSocio.getValue() == null || !precioBaseValido() || reglaDescuento == null) {
            lblDescuento.setText("—");
            lblTotalArriendo.setText("—");
            return;
        }

        BigDecimal precioBase = new BigDecimal(txtPrecioBase.getText().trim());
        BigDecimal total = reglaDescuento.calcularTotalArriendo(precioBase);
        BigDecimal descuento = precioBase.subtract(total);

        lblDescuento.setText(formatearPesos(descuento));
        lblTotalArriendo.setText(formatearPesos(total));
    }

    private boolean precioBaseValido() {
        return txtPrecioBase.getText().trim().matches("[1-9][0-9]*");
    }

    private String formatearPesos(BigDecimal monto) {
        NumberFormat moneda = NumberFormat.getCurrencyInstance(
                Locale.forLanguageTag("es-CL"));
        moneda.setMaximumFractionDigits(0);
        return moneda.format(monto);
    }

    private Prestamo crearPrestamo(int id, String estado) {
        return new Prestamo(
                id,
                cmbSocio.getValue(),
                cmbLibro.getValue(),
                null,
                fechaDevolucion.getValue(),
                estado
        );
    }

    private void validarCampos() {
        Integer socioId = cmbSocio.getValue();
        Integer libroId = cmbLibro.getValue();

        if (socioId == null || !nombresSocios.containsKey(socioId)
                || libroId == null || !titulosLibros.containsKey(libroId)
                || fechaDevolucion.getValue() == null) {
            throw new IllegalArgumentException(
                    "Selecciona un socio, un libro y una fecha de devolución.");
        }

        if (fechaDevolucion.getValue().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La devolución no puede ser anterior a hoy.");
        }
    }

    private void limpiarCampos() {
        tablaPrestamos.getSelectionModel().clearSelection();
        cmbSocio.setValue(null);
        cmbLibro.setValue(null);
        fechaPrestamo.setValue(LocalDate.now());
        fechaDevolucion.setValue(null);
        txtPrecioBase.clear();
        aplicarTipoSocio(null);
    }

    private void mostrarMensaje(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}