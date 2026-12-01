package cl.duoc.biblioteca.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AplicacionPrincipal extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        TabPane tabPane = new TabPane();

        tabPane.getTabs().addAll(
                crearPestana("Libros", "/fxml/Libros.fxml"),
                crearPestana("Socios", "/fxml/Socios.fxml"),
                crearPestana("Préstamos", "/fxml/Prestamos.fxml"),
                crearPestana("Devoluciones", "/fxml/Devoluciones.fxml")
        );

        Label titulo = new Label("Biblioteca");
        titulo.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: white;"
        );

        Label subtitulo = new Label("Sistema de Gestión Bibliotecaria");
        subtitulo.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #e8d4c0;"
        );

        VBox encabezado = new VBox(5);
        encabezado.getChildren().addAll(titulo, subtitulo);
        encabezado.setPadding(new Insets(20, 30, 20, 30));
        encabezado.getStyleClass().add("encabezado-biblioteca");

        BorderPane principal = new BorderPane();
        principal.setTop(encabezado);
        principal.setCenter(tabPane);

        Scene scene = new Scene(principal, 1200, 800);
        scene.getStylesheets().add(
                getClass().getResource("/css/estilos.css").toExternalForm()
        );

        stage.setTitle("BibliotecaCRUD - Sistema de Gestión");
        stage.setScene(scene);
        stage.show();
    }

    private Tab crearPestana(String nombre, String ruta) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(ruta));

        Tab tab = new Tab(nombre);
        tab.setContent(loader.load());
        tab.setClosable(false);

        return tab;
    }

    public static void main(String[] args) {
        launch(args);
    }
}