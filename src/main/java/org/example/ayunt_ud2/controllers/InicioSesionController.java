package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import org.example.ayunt_ud2.model.DAO.UsuarioDAO;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.utils.ContrasenaHash;
import org.example.ayunt_ud2.utils.utils;

public class InicioSesionController {

    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void iniciarSesion() {
        String emailIntroducido = correo.getText().trim();
        String passwordIntroducida = contrasena.getText();

        if (!verificarFormulario(emailIntroducido, passwordIntroducida)) {
            return;
        }

        try {
            List<Usuario> usuarios = usuarioDAO.getAll();

            for (Usuario usuario : usuarios) {
                boolean emailCoincide =
                        emailIntroducido.equalsIgnoreCase(usuario.getEmail());

                if (emailCoincide
                        && ContrasenaHash.verificar(
                        passwordIntroducida,
                        usuario.getPassword()
                )) {
                    abrirPrincipal(usuario);
                    return;
                }
            }

            mostrarMensaje("Correo o contraseña incorrectos.");

        } catch (IOException e) {
            e.printStackTrace();
            mostrarMensaje("No se pudo abrir tu área personal. Inténtalo de nuevo.");
        } catch (SQLException e) {
            e.printStackTrace();
            mostrarMensaje("Hay problemas con el servidor. Inténtalo más tarde.");
        }
    }

    private void abrirPrincipal(Usuario usuario) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/org/example/ayunt_ud2/principalUsuario.fxml"
                )
        );

        Parent vista = loader.load();
        PrincipalUsuarioController controller = loader.getController();
        controller.mostrarUsuario(usuario);
        contrasena.clear();
        correo.getScene().setRoot(vista);
    }

    private boolean verificarFormulario(String emailTexto, String passwordTexto) {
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