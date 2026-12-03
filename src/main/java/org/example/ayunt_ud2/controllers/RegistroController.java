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
import org.example.ayunt_ud2.utils.utils;

public class RegistroController {

    // Campos usados
    @FXML private TextField dni;
    @FXML private TextField nombre;
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Método que se ejecuta al pulsar el botón de registro.
    @FXML
    private void registrarse() throws SQLException {

        // Lee los valores escritos en el formulario.
        String dniIntroducido = dni.getText().trim();
        String nombreIntroducido = nombre.getText().trim();
        String emailIntroducido = correo.getText().trim();
        String passwordIntroducida = contrasena.getText();

        // Obtiene los usuarios existentes para comprobar si el DNI ya está registrado.
        List<Usuario> usuarios = usuarioDAO.getAll();

        // Si un dato no es válido, devuelve False , si no devuleve True y continua ejecutandose
        if (!validarFormulario( dniIntroducido,  nombreIntroducido, emailIntroducido, passwordIntroducida, usuarios
        )) {
            return;
        }

        // Crea el objeto con los datos del nuevo usuario.
        Usuario usuarioNuevo = new Usuario(dniIntroducido, nombreIntroducido, emailIntroducido, passwordIntroducida);

        // Guarda el usuario. El DAO se encarga de insertar sus datos.
        if (!usuarioDAO.save(usuarioNuevo)) {
            utils.mostrarMensaje(mensaje,"Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println("No se pudo completar el registro.");
            return;
        }

        // Si se guardó correctamente, abre la pantalla principal y le pasa el objeto del usuario recién registrado.
        try {
            abrirPrincipal(usuarioNuevo);
        } catch (IOException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensaje,"Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println("El usuario se registró, pero no se pudo abrir su área personal.");
        }
    }

    // Abre la pantalla inicial cuando se pulsa el botón correspondiente.
    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicio.fxml");
    }

    // Abre la pantalla de inicio de sesión.
    @FXML
    private void abrirSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "InicioSesion.fxml");
    }

    // Comprueba los campos antes de permitir el registro.
    private boolean validarFormulario(String dniTexto, String nombreTexto, String emailTexto, String passwordTexto, List<Usuario> usuarios) {
        // Comprueba que se haya escrito un DNI.Si es false pone el foco en el campo
        if (dniTexto.isBlank()) {
            utils.mostrarMensaje(mensaje,"Introduce tu DNI.");
            dni.requestFocus();
            return false;
        }

        // Comprueba el formato del DNI .Si es false pone el foco en el campo
        if (!dniTexto.toUpperCase()
                .matches("^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$")) {
            utils.mostrarMensaje(mensaje,"Introduce un DNI válido.");
            dni.requestFocus();
            return false;
        }

        // Busca si ya existe un usuario registrado con ese DNI.Si es false pone el foco en el campo
        for (Usuario usuario : usuarios) {
            if (dniTexto.equalsIgnoreCase(usuario.getDNI())) {
                utils.mostrarMensaje(mensaje,"Ya existe un usuario con ese DNI.");
                dni.requestFocus();
                return false;
            }
        }

        // Comprueba que se haya escrito un nombre.Si es false pone el foco en el campo
        if (nombreTexto.isBlank()) {
            utils.mostrarMensaje(mensaje,"Introduce tu nombre.");
            nombre.requestFocus();
            return false;
        }

        // Comprueba que se haya escrito un correo.Si es false pone el foco en el campo
        if (emailTexto.isBlank()) {
            utils.mostrarMensaje(mensaje,"Introduce tu correo electrónico.");
            correo.requestFocus();
            return false;
        }

        // Comprueba que el correo tenga un formato válido.Si es false pone el foco en el campo
        if (!emailTexto.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            utils.mostrarMensaje(mensaje,"Introduce un correo electrónico válido.");
            correo.requestFocus();
            return false;
        }
        // Busca si ya existe un correo registrado con ese email .Si es false pone el foco en el campo
        for (Usuario usuario : usuarios) {
            if (emailTexto.equalsIgnoreCase(usuario.getEmail())) {
                utils.mostrarMensaje(mensaje,"Ya existe un usuario con ese email.");
                correo.requestFocus();
                return false;
            }
        }

        // Comprueba que se haya escrito una contraseña.Si es false pone el foco en el campo
        if (passwordTexto.isEmpty()) {
            utils.mostrarMensaje(mensaje,"Introduce tu contraseña.");
            contrasena.requestFocus();
            return false;
        }

        // Exige al menos 8 caracteres, una mayúscula y un número.Si es false pone el foco en el campo
        if (!passwordTexto.matches("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")) {
            utils.mostrarMensaje(mensaje,"La contraseña debe tener al menos 8 caracteres una mayúscula y un número.");
            contrasena.requestFocus();
            return false;
        }

        // Devuelve true solo si todas las validaciones han sido correctas.
        return true;
    }

    // Carga la vista principal y le entrega el usuario registrado.
    private void abrirPrincipal(Usuario usuario) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/org/example/ayunt_ud2/principalUsuario.fxml"
                )
        );

        // Carga el FXML y obtiene su controlador.
        Parent vista = loader.load();
        PrincipalUsuarioController controller = loader.getController();

        // Pasa el usuario al controlador de la pantalla principal.
        controller.mostrarUsuario(usuario);

        // Limpia los campos de acceso y cambia la vista actual.
        contrasena.clear();
        correo.getScene().setRoot(vista);
    }
}