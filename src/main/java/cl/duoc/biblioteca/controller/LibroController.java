package cl.duoc.biblioteca.controller;

import cl.duoc.biblioteca.model.Libro;
import cl.duoc.biblioteca.repository.LibroDAO;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Objects;

public class LibroController {

    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private ComboBox<String> cmbISBN;
    @FXML private TextField txtCategoria;
    @FXML private TextField txtStock;

    @FXML private TableView<Libro> tablaLibros;
    @FXML private TableColumn<Libro, Integer> colId;
    @FXML private TableColumn<Libro, String> colTitulo;
    @FXML private TableColumn<Libro, String> colAutor;
    @FXML private TableColumn<Libro, String> colISBN;
    @FXML private TableColumn<Libro, String> colCategoria;
    @FXML private TableColumn<Libro, Integer> colStock;

    private final LibroDAO libroDAO = new LibroDAO();

    private boolean cargandoFormulario;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colAutor.setCellValueFactory(new PropertyValueFactory<>("autor"));
        colISBN.setCellValueFactory(new PropertyValueFactory<>("isbn"));
        colCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        tablaLibros.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, libro) -> {
                    if (libro != null) {
                        cargarFormulario(libro);
                    }
                });

        cmbISBN.valueProperty().addListener((obs, anterior, isbn) -> {
            if (!cargandoFormulario && isbn != null) {
                seleccionarLibroPorISBN(isbn.trim());
            }
        });

        actualizar();
    }

    private void cargarFormulario(Libro libro) {
        cargandoFormulario = true;
        try {
            txtTitulo.setText(libro.getTitulo());
            txtAutor.setText(libro.getAutor());
            cmbISBN.setValue(libro.getIsbn());
            cmbISBN.getEditor().setText(libro.getIsbn());
            txtCategoria.setText(libro.getCategoria());
            txtStock.setText(String.valueOf(libro.getStock()));
        } finally {
            cargandoFormulario = false;
        }
    }

    private void seleccionarLibroPorISBN(String isbn) {
        for (Libro libro : tablaLibros.getItems()) {
            if (isbn.equals(libro.getIsbn())) {
                tablaLibros.getSelectionModel().select(libro);
                tablaLibros.scrollTo(libro);
                return;
            }
        }
    }

    @FXML
    private void actualizar() {
        try {
            List<Libro> libros = libroDAO.listar();
            tablaLibros.getItems().setAll(libros);

            cmbISBN.getItems().setAll(
                    libros.stream()
                            .map(Libro::getIsbn)
                            .filter(Objects::nonNull)
                            .filter(isbn -> !isbn.isBlank())
                            .distinct()
                            .sorted()
                            .toList()
            );
        } catch (RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }

    private Libro obtenerDatos(int id) {
        String titulo = txtTitulo.getText().trim();
        String autor = txtAutor.getText().trim();
        String isbn = cmbISBN.getEditor().getText().trim();
        String categoria = txtCategoria.getText().trim();

        if (titulo.isEmpty() || autor.isEmpty()
                || isbn.isEmpty() || categoria.isEmpty()) {
            throw new IllegalArgumentException("Completa todos los campos.");
        }

        int stock;
        try {
            stock = Integer.parseInt(txtStock.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El stock debe ser un número entero.");
        }

        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }

        return new Libro(id, titulo, autor, isbn, categoria, stock);
    }

    @FXML
    private void agregar() {
        try {
            Libro libro = obtenerDatos(0);

            if (libroDAO.agregar(libro)) {
                actualizar();
                limpiar();
                mostrarInfo("Libro agregado correctamente.");
            }
        } catch (RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void modificar() {
        Libro seleccionado = tablaLibros.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un libro.");
            return;
        }

        try {
            Libro libro = obtenerDatos(seleccionado.getId());

            if (libroDAO.modificar(libro)) {
                actualizar();
                limpiar();
                mostrarInfo("Libro modificado correctamente.");
            } else {
                mostrarError("No se encontró el libro.");
            }
        } catch (RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Libro seleccionado = tablaLibros.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Selecciona un libro.");
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Deseas eliminar el libro seleccionado?",
                ButtonType.YES,
                ButtonType.NO
        );

        if (confirmacion.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            if (libroDAO.eliminar(seleccionado.getId())) {
                actualizar();
                limpiar();
                mostrarInfo("Libro eliminado correctamente.");
            } else {
                mostrarError("No se encontró el libro.");
            }
        } catch (RuntimeException e) {
            mostrarError(e.getMessage());
        }
    }

    private void limpiar() {
        tablaLibros.getSelectionModel().clearSelection();
        txtTitulo.clear();
        txtAutor.clear();
        cmbISBN.setValue(null);
        cmbISBN.getEditor().clear();
        txtCategoria.clear();
        txtStock.clear();
    }

    private void mostrarError(String mensaje) {
        new Alert(Alert.AlertType.ERROR, mensaje).showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        new Alert(Alert.AlertType.INFORMATION, mensaje).showAndWait();
    }
}