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

// Controlador de la pantalla de inicio de sesión.
public class InicioSesionController {

    // Estos campos utilizados
    @FXML private TextField correo;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    // Método que ejecuta el botón de inicio de sesión.
    @FXML
    private void iniciarSesion() {
        // Lee el correo escrito en el campo correo
        String emailIntroducido = correo.getText().trim();
        // Lee la contraseña escrita en el campo contraseña
        String passwordIntroducida = contrasena.getText();

        // Comprueba que los campos tengan un formato válido.
        // Si hay algún error, termina el método, si esta correcto devuelve true
        if (!verificarFormulario(emailIntroducido, passwordIntroducida)) {
            return;
        }

        try {
            // Obtiene los usuarios guardados en la base de datos.
            List<Usuario> usuarios = usuarioDAO.getAll();

            // Recorre la lista para encontrar el usuario correspondiente.
            for (Usuario usuario : usuarios) {

                // Compara los correos sin distinguir mayúsculas y minúsculas.
                boolean emailCoincide = emailIntroducido.equalsIgnoreCase(usuario.getEmail());

                // Solo si coincide el correo, comprueba la contraseña.
                // verificar compara la contraseña escrita con el hash guardado.
                if (emailCoincide && ContrasenaHash.verificar(passwordIntroducida, usuario.getPassword()
                )) {
                    // Abre la pantalla principal y le pasa el usuario encontrado.
                    abrirPrincipal(usuario);
                    return;
                }
            }

            // Se muestra si no se ha encontrado una pareja de correo y contraseña válida.
            utils.mostrarMensaje(mensaje,"Correo o contraseña incorrectos.");

        } catch (IOException e) {
            // Ocurre si no se puede cargar el FXML de la pantalla principal.
            e.printStackTrace();
            utils.mostrarMensaje(mensaje,"Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println ("No se pudo abrir tu área personal. Inténtalo de nuevo.");

        } catch (SQLException e) {
            // Ocurre si hay un problema al consultar la base de datos.
            e.printStackTrace();
            utils.mostrarMensaje(mensaje,"Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println ("Hay problemas con el servidor. Inténtalo más tarde.");
        }
    }

    // Carga la pantalla principal y le entrega el usuario que inició sesión.
    private void abrirPrincipal(Usuario usuario) throws IOException {

        // Busca el archivo FXML de la pantalla principal.
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/org/example/ayunt_ud2/principalUsuario.fxml"
                )
        );

        // Carga la vista definida en el FXML.
        Parent vista = loader.load();

        // Obtiene el controlador asociado a esa vista.
        PrincipalUsuarioController controller = loader.getController();

        // Pasa el objeto Usuario al controlador de la pantalla principal.
        controller.mostrarUsuario(usuario);

        // Limpia la contraseña del formulario.
        contrasena.clear();

        // Cambia la pantalla actual por la pantalla principal.
        correo.getScene().setRoot(vista);
    }

    // Comprueba que el correo y la contraseña no estén vacíos y que el correo.
    private boolean verificarFormulario(String emailTexto, String passwordTexto) {

        if (emailTexto.isBlank()) {
            utils.mostrarMensaje(mensaje,"Introduce tu correo electrónico.");
            correo.requestFocus();
            return false;
        }

        // Comprueba el formato del correo electrónico.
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

        // Devuelve true si todas las comprobaciones han sido correctas.
        return true;
    }

    // Método ejecutado al pulsar el botón de registro.
    @FXML
    private void abrirRegistro(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "registrar.fxml");
    }

    // Método ejecutado al pulsar el botón para volver a la pantalla inicial.
    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicio.fxml");
    }
}