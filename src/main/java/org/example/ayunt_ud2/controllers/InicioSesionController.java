package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.ayunt_ud2.DAO.UsuarioDAO;
import org.example.ayunt_ud2.entity.Usuario;
import org.example.ayunt_ud2.utils.ContrasenaHash;
import org.example.ayunt_ud2.utils.utils;

public class InicioSesionController {
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;
    UsuarioDAO usuarioDAO = new UsuarioDAO();
    ContrasenaHash PasswordUtil;

    @FXML
    private void iniciarSesion() {
        String emailIntroducido = correo.getText().trim();
        String passwordIntroducida = contrasena.getText();
        if (!verificarFormulario(emailIntroducido,passwordIntroducida)){
            return;
        }
        try {
            List<Usuario> usuarios = usuarioDAO.getAll();

            for (Usuario usuario : usuarios) {
                boolean emailCoincide = emailIntroducido.equalsIgnoreCase(usuario.getEmail());


                boolean passwordCoincide = PasswordUtil.verificar(passwordIntroducida, usuario.getPassword());

                if (emailCoincide && passwordCoincide) {
                    mostrarMensaje("Has iniciado sesión.");
                    return;
                }
            }
            mostrarMensaje("Correo o contraseña incorrectos.");

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarMensaje("No se pudo conectar con el servidor. Inténtalo más tarde.");
        }
    }

    private boolean  verificarFormulario (String emailTexto, String passwordTexto){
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
        return true;
    }
    private void mostrarMensaje(String texto) {
        mensaje.setText(texto);
        mensaje.setManaged(true);
        mensaje.setVisible(true);
    }

    @FXML
    private void abrirRegistro(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "registrar.fxml");
    }

    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "hello-view.fxml");
    }
}
