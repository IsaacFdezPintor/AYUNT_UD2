package org.example.ayunt_ud2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Aplicación JavaFX de la sede electrónica municipal.
 */
public class HelloApplication extends Application {
    /**
     * Carga la pantalla de inicio y configura la ventana principal de JavaFX.
     * @param stage ventana principal de JavaFX
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("inicio.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 640);
        stage.setTitle("Ayuntamiento · Sede electrónica");
        stage.setMinWidth(820);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();
    }
}
