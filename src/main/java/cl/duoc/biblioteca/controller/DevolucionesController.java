package cl.duoc.biblioteca.controller;

import cl.duoc.biblioteca.model.Libro;
import cl.duoc.biblioteca.model.Prestamo;
import cl.duoc.biblioteca.model.Socio;
import cl.duoc.biblioteca.repository.DevolucionDAO;
import cl.duoc.biblioteca.repository.LibroDAO;
import cl.duoc.biblioteca.repository.PrestamoDAO;
import cl.duoc.biblioteca.repository.SocioDAO;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DevolucionesController {

    @FXML private ComboBox<Integer> cmbSocio;
    @FXML private ComboBox<Prestamo> cmbLibro;

    @FXML private TableView<Prestamo> tablaDevoluciones;
    @FXML private TableColumn<Prestamo, Integer> colId;
    @FXML private TableColumn<Prestamo, Integer> colSocio;
    @FXML private TableColumn<Prestamo, String> colNombreSocio;
    @FXML private TableColumn<Prestamo, Integer> colLibro;
    @FXML private TableColumn<Prestamo, LocalDate> colFecha;
    @FXML private TableColumn<Prestamo, String> colEstado;

    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final DevolucionDAO devolucionDAO = new DevolucionDAO();
    private final SocioDAO socioDAO = new SocioDAO();
    private final LibroDAO libroDAO = new LibroDAO();

    private final Map<Integer, String> nombresSocios = new HashMap<>();
    private final Map<Integer, String> titulosLibros = new HashMap<>();

    private List<Prestamo> prestamosPendientes = List.of();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colSocio.setCellValueFactory(new PropertyValueFactory<>("socioId"));
        colLibro.setCellValueFactory(new PropertyValueFactory<>("libroId"));
        colFecha.setCellValueFactory(new PropertyValueFactory<>("fechaDevolucion"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colNombreSocio.setCellValueFactory(celda ->
                new ReadOnlyStringWrapper(nombreSocio(celda.getValue().getSocioId())));

        cmbSocio.setConverter(new StringConverter<Integer>() {
            @Override
            public String toString(Integer socioId) {
                return socioId == null ? "" : socioId + " — " + nombreSocio(socioId);
            }

            @Override
            public Integer fromString(String texto) {
                return cmbSocio.getItems().stream()
                        .filter(id -> toString(id).equals(texto))
                        .findFirst()
                        .orElse(null);
            }
        });

        cmbLibro.setConverter(new StringConverter<Prestamo>() {
            @Override
            public String toString(Prestamo prestamo) {
                return prestamo == null ? "" : etiquetaLibro(prestamo);
            }

            @Override
            public Prestamo fromString(String texto) {
                return cmbLibro.getItems().stream()
                        .filter(prestamo -> toString(prestamo).equals(texto))
                        .findFirst()
                        .orElse(null);
            }
        });

        cmbSocio.valueProperty().addListener(
                (obs, anterior, socioId) -> cargarLibrosDelSocio(socioId));

        tablaDevoluciones.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, anterior, prestamo) -> {
                    if (prestamo != null && estaPendiente(prestamo)) {
                        cmbSocio.setValue(prestamo.getSocioId());

                        cmbLibro.getItems().stream()
                                .filter(opcion -> opcion.getId() == prestamo.getId())
                                .findFirst()
                                .ifPresent(cmbLibro::setValue);
                    } else {
                        cmbSocio.setValue(null);
                        cargarLibrosDelSocio(null);
                    }
                });

        actualizar();
    }

    private void cargarLibrosDelSocio(Integer socioId) {
        cmbLibro.getSelectionModel().clearSelection();
        cmbLibro.setValue(null);

        if (socioId == null) {
            cmbLibro.getItems().clear();
            cmbLibro.setDisable(true);
            return;
        }

        cmbLibro.getItems().setAll(
                prestamosPendientes.stream()
                        .filter(prestamo -> prestamo.getSocioId() == socioId)
                        .sorted(Comparator.comparingInt(Prestamo::getLibroId)
                                .thenComparingInt(Prestamo::getId))
                        .toList()
        );

        cmbLibro.setDisable(cmbLibro.getItems().isEmpty());
    }

    @FXML
    private void devolver() {
        Integer socioId = cmbSocio.getValue();
        Prestamo prestamo = cmbLibro.getValue();

        if (socioId == null || prestamo == null
                || prestamo.getSocioId() != socioId
                || !estaPendiente(prestamo)) {
            mostrarError("Selecciona un socio y un libro pendiente de devolución.");
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Confirmas la devolución de " + etiquetaLibro(prestamo)
                        + " de " + nombreSocio(socioId) + "?",
                ButtonType.YES,
                ButtonType.NO
        );

        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            if (devolucionDAO.devolverLibro(prestamo.getId())) {
                actualizar();
                mostrarMensaje("Libro devuelto correctamente.");
            } else {
                actualizar();
                mostrarError("No se pudo registrar la devolución.");
            }
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void actualizar() {
        try {
            List<Socio> socios = socioDAO.listar();
            List<Libro> libros = libroDAO.listar();
            List<Prestamo> prestamos = prestamoDAO.listar();

            nombresSocios.clear();
            for (Socio socio : socios) {
                nombresSocios.put(socio.getId(), socio.getNombre());
            }

            titulosLibros.clear();
            for (Libro libro : libros) {
                titulosLibros.put(libro.getId(), libro.getTitulo());
            }

            prestamosPendientes = prestamos.stream()
                    .filter(this::estaPendiente)
                    .toList();

            tablaDevoluciones.getSelectionModel().clearSelection();
            tablaDevoluciones.getItems().setAll(prestamos);
            tablaDevoluciones.refresh();

            cmbSocio.getSelectionModel().clearSelection();
            cmbSocio.setValue(null);
            cmbSocio.getItems().setAll(
                    prestamosPendientes.stream()
                            .map(Prestamo::getSocioId)
                            .distinct()
                            .sorted()
                            .toList()
            );

            cargarLibrosDelSocio(null);

        } catch (Exception e) {
            mostrarError("No se pudieron cargar las devoluciones: " + e.getMessage());
        }
    }

    private boolean estaPendiente(Prestamo prestamo) {
        return "PRESTADO".equalsIgnoreCase(prestamo.getEstado());
    }

    private String nombreSocio(int socioId) {
        return nombresSocios.getOrDefault(socioId, "Socio ID " + socioId);
    }

    private String etiquetaLibro(Prestamo prestamo) {
        int libroId = prestamo.getLibroId();
        String titulo = titulosLibros.getOrDefault(libroId, "Libro ID " + libroId);
        String etiqueta = libroId + " — " + titulo;

        boolean tieneOtroPrestamoDelMismoLibro = prestamosPendientes.stream()
                .anyMatch(otro -> otro.getId() != prestamo.getId()
                        && otro.getSocioId() == prestamo.getSocioId()
                        && otro.getLibroId() == libroId);

        if (tieneOtroPrestamoDelMismoLibro) {
            return etiqueta + " (préstamo " + prestamo.getId() + ")";
        }

        return etiqueta;
    }

    private void mostrarMensaje(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }
}