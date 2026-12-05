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

/**
 * Controla los eventos y la presentación de la vista Registro.
 */
public class RegistroController {
    @FXML private TextField dni;
    @FXML private TextField nombre;
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Valida los datos del formulario y registra una cuenta nueva.
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    @FXML
    private void registrarse() throws SQLException {
        String dniIntroducido = dni.getText().trim();
        String nombreIntroducido = nombre.getText().trim();
        String emailIntroducido = correo.getText().trim();
        String passwordIntroducida = contrasena.getText();

        List<Usuario> usuarios = usuarioDAO.getAll();

        if (!validarFormulario( dniIntroducido,  nombreIntroducido, emailIntroducido, passwordIntroducida, usuarios
        )) {
            return;
        }

        Usuario usuarioNuevo = new Usuario(dniIntroducido, nombreIntroducido, emailIntroducido, passwordIntroducida);

        if (!usuarioDAO.save(usuarioNuevo)) {
            utils.mostrarMensaje(mensaje,"Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println("No se pudo completar el registro.");
            return;
        }

        try {
            abrirPrincipal(usuarioNuevo);
        } catch (IOException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensaje,"Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println("El usuario se registró, pero no se pudo abrir su área personal.");
        }
    }

    /**
     * Abre la pantalla inicial de la sede electrónica.
     * @param evento evento que origina la acción
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicio.fxml");
    }

    /**
     * Abre el formulario de inicio de sesión ciudadano.
     * @param evento evento que origina la acción
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    @FXML
    private void abrirSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "InicioSesion.fxml");
    }

    /**
     * Valida los campos obligatorios y los duplicados antes de guardar el formulario.
     * @param dniTexto dni texto utilizado en la operación
     * @param nombreTexto nombre texto utilizado en la operación
     * @param emailTexto email texto utilizado en la operación
     * @param passwordTexto contraseña utilizada en la operación
     * @param usuarios usuarios registrados utilizados para validar duplicados
     * @return true si los datos son válidos; false si alguna validación falla
     */
    private boolean validarFormulario(String dniTexto, String nombreTexto, String emailTexto, String passwordTexto, List<Usuario> usuarios) {
        if (dniTexto.isBlank()) {
            utils.mostrarMensaje(mensaje,"Introduce tu DNI.");
            dni.requestFocus();
            return false;
        }

        if (!dniTexto.toUpperCase()
                .matches("^[0-9]{8}[TRWAGMYFPDXBNJZSQVHLCKE]$")) {
            utils.mostrarMensaje(mensaje,"Introduce un DNI válido.");
            dni.requestFocus();
            return false;
        }

        for (Usuario usuario : usuarios) {
            if (dniTexto.equalsIgnoreCase(usuario.getDNI())) {
                utils.mostrarMensaje(mensaje,"Ya existe un usuario con ese DNI.");
                dni.requestFocus();
                return false;
            }
        }

        if (nombreTexto.isBlank()) {
            utils.mostrarMensaje(mensaje,"Introduce tu nombre.");
            nombre.requestFocus();
            return false;
        }

        if (emailTexto.isBlank()) {
            utils.mostrarMensaje(mensaje,"Introduce tu correo electrónico.");
            correo.requestFocus();
            return false;
        }

        if (!emailTexto.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            utils.mostrarMensaje(mensaje,"Introduce un correo electrónico válido.");
            correo.requestFocus();
            return false;
        }
        for (Usuario usuario : usuarios) {
            if (emailTexto.equalsIgnoreCase(usuario.getEmail())) {
                utils.mostrarMensaje(mensaje,"Ya existe un usuario con ese email.");
                correo.requestFocus();
                return false;
            }
        }

        if (passwordTexto.isEmpty()) {
            utils.mostrarMensaje(mensaje,"Introduce tu contraseña.");
            contrasena.requestFocus();
            return false;
        }

        if (!passwordTexto.matches("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")) {
            utils.mostrarMensaje(mensaje,"La contraseña debe tener al menos 8 caracteres una mayúscula y un número.");
            contrasena.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * Carga el área personal y entrega al controlador la cuenta autenticada.
     * @param usuario usuario cuyos datos se utilizan en la operación
     * @throws IOException si no se puede cargar el recurso de la vista
     */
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
}