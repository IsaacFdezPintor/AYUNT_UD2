package org.example.ayunt_ud2.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.ayunt_ud2.model.DAO.UsuarioDAO;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.utils.utils;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class RegistroController {
    @FXML private TextField dni;
    @FXML private TextField nombre;
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;
    UsuarioDAO usuarioDAO = new UsuarioDAO();


    @FXML
    private void registrarse() throws SQLException {
        String dniIntroducido = dni.getText().trim();
        String nombreIntroducido = nombre.getText().trim();
        String emailIntroducido = correo.getText().trim();
        String passwordIntroducida = contrasena.getText();
        List<Usuario> usuarios = usuarioDAO.getAll();

        if (!validarFormulario( dniIntroducido, nombreIntroducido, emailIntroducido, passwordIntroducida , usuarios)) {
            return;
        }

        Usuario usuarioNuevo = new Usuario(dniIntroducido, nombreIntroducido, emailIntroducido, passwordIntroducida
        );

        if (!usuarioDAO.save(usuarioNuevo)) {
            mostrarMensaje("No se pudo completar el registro.");
            return;
        }

        try {
            abrirPrincipal(usuarioNuevo);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("El usuario se registró, pero no se pudo abrir su área personal.");
        }
    }

    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "hello-view.fxml");
    }

    @FXML
    private void abrirSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicioSesion.fxml");
    }

    private boolean validarFormulario(String dniTexto, String nombreTexto, String emailTexto, String passwordTexto , List<Usuario> usuarios) throws SQLException {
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


        for (Usuario usuario : usuarios) {
            if (dniTexto.equalsIgnoreCase(usuario.getDNI())) {
                mostrarMensaje("Ya existe un usuario con ese DNI.");
                dni.requestFocus();
                return false;
            }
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

    private void abrirPrincipal(Usuario usuario) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/ayunt_ud2/principalUsuario.fxml"));
        Parent vista = loader.load();
        PrincipalUsuarioController controller = loader.getController();
        controller.mostrarUsuario(usuario);
        contrasena.clear();
        correo.getScene().setRoot(vista);
    }
}