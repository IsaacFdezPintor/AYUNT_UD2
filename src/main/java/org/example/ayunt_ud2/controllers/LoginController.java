package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;

    @FXML
    private void iniciarSesion() {
        if (correo.getText().isBlank()) {
            mostrarMensaje("Introduce tu correo electrónico.");
            correo.requestFocus();
        } else if (!correo.getText().trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            mostrarMensaje("Introduce un correo electrónico válido.");
            correo.requestFocus();
        } else if (contrasena.getText().isEmpty()) {
            mostrarMensaje("Introduce tu contraseña.");
            contrasena.requestFocus();
        } else {
            mostrarMensaje("El acceso todavía no está conectado al servicio de autenticación.");
        }
    }

    private void mostrarMensaje(String texto) {
        mensaje.setText(texto);
        mensaje.setManaged(true);
        mensaje.setVisible(true);
    }

    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        Parent vista = FXMLLoader.load(getClass().getResource("/org/example/ayunt_ud2/hello-view.fxml"));
        ((Node) evento.getSource()).getScene().setRoot(vista);
    }
}
