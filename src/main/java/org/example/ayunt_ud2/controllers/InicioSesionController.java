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

/**
 * Controla los eventos y la presentación de la vista InicioSesion.
 */
public class InicioSesionController {
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    /**
     * Valida las credenciales y abre el área personal cuando la autenticación es correcta.
     */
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
                boolean emailCoincide = emailIntroducido.equalsIgnoreCase(usuario.getEmail());

                if (emailCoincide && ContrasenaHash.verificar(passwordIntroducida, usuario.getPassword()
                )) {
                    abrirPrincipal(usuario);
                    return;
                }
            }
            utils.mostrarMensaje(mensaje,"Correo o contraseña incorrectos.");

        } catch (IOException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensaje,"Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println ("No se pudo abrir tu área personal. Inténtalo de nuevo.");

        } catch (SQLException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensaje,"Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println ("Hay problemas con el servidor. Inténtalo más tarde.");
        }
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

    /**
     * Comprueba que los datos de acceso o registro cumplan las validaciones del formulario.
     * @param emailTexto email texto utilizado en la operación
     * @param passwordTexto contraseña utilizada en la operación
     * @return true si los datos son válidos; false si alguna validación falla
     */
    private boolean verificarFormulario(String emailTexto, String passwordTexto) {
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

        if (passwordTexto.isEmpty()) {
            utils.mostrarMensaje(mensaje,"Introduce tu contraseña.");
            contrasena.requestFocus();
            return false;
        }
        return true;
    }

    /**
     * Abre el formulario de registro ciudadano.
     * @param evento evento que origina la acción
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    @FXML
    private void abrirRegistro(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "registrar.fxml");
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
}