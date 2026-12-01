package org.example.ayunt_ud2.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.ayunt_ud2.utils.utils;

import java.io.IOException;

public class RegistroController {
    @FXML private TextField dni;
    @FXML private TextField nombre;
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;

    @FXML
    private void registrarse() {
        String dniIntroducido = dni.getText().trim();
        String nombreIntroducido = nombre.getText().trim();
        String emailIntroducido = correo.getText().trim();
        String passwordIntroducida = contrasena.getText();

        if (!validarFormulario(dniIntroducido, nombreIntroducido, emailIntroducido, passwordIntroducida)) {
            return;
        }

        // Si pasa todas las validaciones, aquí continúas con el registro en BD
        System.out.println("Datos válidos. Registrando usuario: " + nombreIntroducido);
    }

    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "hello-view.fxml");
    }

    @FXML
    private void abrirSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicioSesion.fxml");
    }

    private boolean validarFormulario(String dniTexto, String nombreTexto, String emailTexto, String passwordTexto) {
        if (dniTexto.isBlank()) {
            mostrarMensaje("Introduce tu DNI.");
            dni.requestFocus();
            return false;
        }

        if (!dniTexto.toUpperCase().matches("^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$")) {
            mostrarMensaje("Introduce un DNI válido.");
            dni.requestFocus();
            return false;
        }

        if (nombreTexto.isBlank()) {
            mostrarMensaje("Introduce tu nombre.");
            nombre.requestFocus();
            return false;
        }

        if (emailTexto.isBlank()) {
            mostrarMensaje("Introduce tu correo electrónico.");
            correo.requestFocus();
            return false;
        }

        if (!emailTexto.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            mostrarMensaje("Introduce un correo electrónico válido.");
            correo.requestFocus();
            return false;
        }

        if (passwordTexto.isEmpty()) {
            mostrarMensaje("Introduce tu contraseña.");
            contrasena.requestFocus();
            return false;
        }

        if (!passwordTexto.matches("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")) {
            mostrarMensaje("La contraseña debe tener al menos 8 caracteres, una mayúscula y un número.");
            contrasena.requestFocus();
            return false;
        }

        return true;
    }

    private void mostrarMensaje(String texto) {
        mensaje.setText(texto);
        mensaje.setManaged(true);
        mensaje.setVisible(true);
    }
}