package org.example.ayunt_ud2.utils;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import org.example.ayunt_ud2.controllers.InicioController;
import javafx.scene.control.Label;


import java.io.IOException;

/**
 * Utilidades de navegación entre vistas y presentación de mensajes.
 */
public class utils {

    /**
     * Carga un recurso FXML y sustituye el contenido de la escena que originó el evento.
     * @param evento evento que origina la acción
     * @param archivo nombre del recurso FXML que se abrirá
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    public static void abrirVista(ActionEvent evento, String archivo) throws IOException {
        Node boton = (Node) evento.getSource();
        Parent vista = FXMLLoader.load(
                InicioController.class.getResource("/org/example/ayunt_ud2/" + archivo)
        );

        boton.getScene().setRoot(vista);
    }

    /**
     * Muestra un mensaje y hace visible su etiqueta en el formulario.
     * @param etiqueta etiqueta donde se muestra el mensaje
     * @param texto texto utilizado en la operación
     */
    public static void mostrarMensaje(Label etiqueta, String texto) {
        etiqueta.setText(texto);
        etiqueta.setManaged(true);
        etiqueta.setVisible(true);
    }
}
