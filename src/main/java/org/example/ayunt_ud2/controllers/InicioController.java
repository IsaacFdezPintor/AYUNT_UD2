package org.example.ayunt_ud2.controllers;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;

public class InicioController {

    @FXML
    private void abrirSesion(ActionEvent evento) throws IOException {
        abrirVista(evento, "login.fxml");
    }

    @FXML
    private void abrirRegistro(ActionEvent evento) throws IOException {
        abrirVista(evento, "registro.fxml");
    }

    @FXML
    private void abrirDepartamento(ActionEvent evento) throws IOException {
        abrirVista(evento, "departamento.fxml");
    }

    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        abrirVista(evento, "hello-view.fxml");
    }

    private void abrirVista(ActionEvent evento, String archivo) throws IOException {
        Node boton = (Node) evento.getSource();
        Parent vista = FXMLLoader.load(
                InicioController.class.getResource("/org/example/ayunt_ud2/" + archivo)
        );

        boton.getScene().setRoot(vista);
    }
}