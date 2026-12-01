package org.example.ayunt_ud2.utils;

import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import org.example.ayunt_ud2.controllers.InicioController;

import java.io.IOException;

public class utils {

    public static void abrirVista(ActionEvent evento, String archivo) throws IOException {
        Node boton = (Node) evento.getSource();
        Parent vista = FXMLLoader.load(
                InicioController.class.getResource("/org/example/ayunt_ud2/" + archivo)
        );

        boton.getScene().setRoot(vista);
    }
}
