package org.example.ayunt_ud2.controllers;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import org.example.ayunt_ud2.utils.utils;

public class InicioController {

    @FXML
    private void abrirSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicioSesion.fxml");
    }

    @FXML
    private void abrirRegistro(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "registrar.fxml");
    }

    @FXML
    private void abrirDepartamento(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "departamento.fxml");
    }
}