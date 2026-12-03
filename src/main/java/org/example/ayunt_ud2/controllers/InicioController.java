package org.example.ayunt_ud2.controllers;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import org.example.ayunt_ud2.utils.utils;

// Controlador de la pantalla de bienvenida.
public class InicioController {

    // Método llamado por el botón de inicio de sesión .
    @FXML
    private void abrirSesion(ActionEvent evento) throws IOException {
        // Abre la vista de inicio de sesión "InicioSesion.fxml"
        utils.abrirVista(evento, "InicioSesion.fxml");
    }

    // Método llamado por el botón de registro del FXML.
    @FXML
    private void abrirRegistro(ActionEvent evento) throws IOException {
        // Abre la vista para registrar un usuario "registrar.fxml"
        utils.abrirVista(evento, "registrar.fxml");
    }

    // Método llamado por el botón de acceso de departamentos del FXML.
    @FXML
    private void abrirDepartamento(ActionEvent evento) throws IOException {
        // Abre la vista de acceso para los departamentos "departamento.fxml"
        utils.abrirVista(evento, "departamento.fxml");
    }
}