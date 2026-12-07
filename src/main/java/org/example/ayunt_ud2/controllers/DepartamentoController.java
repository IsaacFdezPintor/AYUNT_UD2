package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.example.ayunt_ud2.model.DAO.DepartamentoDAO;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.utils.ContrasenaHash;
import org.example.ayunt_ud2.utils.utils;

/**
 * Controla los eventos y la presentación de la vista Departamento.
 */
public class DepartamentoController {
    @FXML private Label institucion;
    @FXML private HBox cabecera;
    @FXML private Region detalle;
    @FXML private VBox presentacion;
    @FXML private VBox panelAcceso;
    @FXML private BorderPane pantalla;
    @FXML
    private TextField nombre;
    @FXML
    private PasswordField contrasena;
    @FXML
    private Label mensaje;
    @FXML
    private Label titulo;
    @FXML
    private Label descripcion;
    @FXML
    private Label tituloAcceso;
    @FXML
    private Label ayuda;
    @FXML
    private Label preguntaModo;
    @FXML
    private Button sesion;
    @FXML
    private Button registro;
    private boolean esRegistro = false;

    /**
     * Envía el formulario de acceso o de registro según el modo seleccionado.
     */
    @FXML
    private void enviarFormulario() {
        if (esRegistro) {
            registrarse();
        } else {
            iniciarSesion();
        }
    }

    /**
     * Alterna entre registro e inicio de sesión y limpia los datos temporales.
     */
    @FXML
    private void cambiarModo() {
        if (esRegistro == true) {
            esRegistro = false;
        } else {
            esRegistro = true;
        }
        actualizarModo();

        contrasena.clear();
        mensaje.setText("");
        mensaje.setVisible(false);
        mensaje.setManaged(false);
        nombre.requestFocus();
    }

    /**
     * Configura los controles y los datos iniciales de la vista tras cargar el FXML.
     */
    @FXML
    private void initialize() {
        actualizarModo();
    }

    /**
     * Adapta los textos y botones al modo de acceso o de registro elegido.
     */
    private void actualizarModo() {
        if (esRegistro == true) {
            titulo.setText("Registra tu departamento");
            descripcion.setText("Crea el acceso de tu departamento para gestionar las instancias y atender las solicitudes ciudadanas.");
            tituloAcceso.setText("Registro de departamento");
            ayuda.setText("Introduce el nombre de tu departamento y crea una contraseña.");
            contrasena.setPromptText("Crea una contraseña");
            sesion.setText("Registrar departamento");
            preguntaModo.setText("¿Tienes cuenta?");
            registro.setText("Iniciar sesión");
        } else {
            titulo.setText("Área de departamentos");
            descripcion.setText("Accede al área de tu departamento para gestionar las instancias y atender las solicitudes ciudadanas.");
            tituloAcceso.setText("Iniciar sesión");
            ayuda.setText("Introduce los datos de acceso de tu departamento.");
            contrasena.setPromptText("Introduce tu contraseña");
            sesion.setText("Iniciar sesión");
            preguntaModo.setText("¿Todavía no tiene cuenta?");
            registro.setText("Registrar");
        }
    }

    /**
     * Valida los datos del formulario y registra una cuenta nueva.
     */
    @FXML
    private void registrarse() {
        String nombreIntroducido = nombre.getText().trim();
        String passwordIntroducida = contrasena.getText();
        if (!verificarFormulario(nombreIntroducido, passwordIntroducida, List.of())) {
            return;
        }
        try {
            DepartamentoDAO departamentoDAO = new DepartamentoDAO();
            for (Departamento existente : departamentoDAO.getAll()) {
                if (nombreIntroducido.equalsIgnoreCase(existente.getNombre())) {
                    throw new SQLException("Ya existe ese departamento.", "23000");
                }
            }
            Departamento departamentoNuevo = new Departamento(nombreIntroducido, passwordIntroducida);
            if (!departamentoDAO.save(departamentoNuevo)) {
                throw new SQLException("No se pudo completar el registro.");
            }
            try {
                abrirPrincipal(departamentoNuevo);
            } catch (IOException e) {
                e.printStackTrace();
                contrasena.clear();
                utils.mostrarMensaje(mensaje, "El departamento se registró, pero no se pudo abrir su área. Inicia sesión para acceder.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensaje, e.getSQLState() != null
                    && e.getSQLState().startsWith("23") ? "Ya existe ese departamento."
                    : "No se pudo completar el registro. Comprueba la conexión con la base de datos.");
        }
    }

    /**
     * Valida las credenciales y abre el área personal cuando la autenticación es correcta.
     */
    private void iniciarSesion() {
        String nombreIntroducido = nombre.getText().trim();
        String passwordIntroducida = contrasena.getText();
        if (!verificarFormulario(nombreIntroducido, passwordIntroducida, List.of())) return;
        try {
            for (Departamento departamento : new DepartamentoDAO().getAll()) {
                boolean nombreCoincide = nombreIntroducido.equalsIgnoreCase(departamento.getNombre());

                if (nombreCoincide && ContrasenaHash.verificar(passwordIntroducida, departamento.getContrasena())) {
                    try {
                        abrirPrincipal(departamento);
                    } catch (IOException e) {
                        e.printStackTrace();
                        utils.mostrarMensaje(mensaje, "No se pudo abrir el área del departamento. Inténtalo de nuevo.");
                    }
                    return;
                }
            }
            utils.mostrarMensaje(mensaje, "Nombre del departamento o contraseña incorrectos.");
        } catch (SQLException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensaje, "Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
        }
    }

    /**
     * Carga el área personal y entrega al controlador la cuenta autenticada.
     * @param departamento departamento al que se aplica la operación
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    private void abrirPrincipal(Departamento departamento) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/org/example/ayunt_ud2/principalDepartamentos.fxml"));
        Parent vista = loader.load();
        PrincipalDepartamentoController controller = loader.getController();
        controller.mostrarDepartamento(departamento);
        contrasena.clear();
        nombre.getScene().setRoot(vista);
    }

    /**
     * Comprueba que los datos de acceso o registro cumplan las validaciones del formulario.
     * @param nombreTexto nombre texto utilizado en la operación
     * @param passwordTexto contraseña utilizada en la operación
     * @return true si los datos son válidos; false si alguna validación falla
     */
    private boolean verificarFormulario(String nombreTexto, String passwordTexto, List<Departamento> departamentos) {
        if (nombreTexto.length() > 100) {
            utils.mostrarMensaje(mensaje, "El nombre del departamento admite hasta 100 caracteres.");
            nombre.requestFocus();
            return false;
        }
        if (nombreTexto.isBlank()) {
            utils.mostrarMensaje(mensaje, "Introduce tu nombre de departamento");
            nombre.requestFocus();
            return false;
        }

        if (passwordTexto.isEmpty()) {
            utils.mostrarMensaje(mensaje, "Introduce tu contraseña.");
            contrasena.requestFocus();
            return false;
        }

        if (esRegistro && !passwordTexto.matches("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")) {
            utils.mostrarMensaje(mensaje, "La contraseña debe tener al menos 8 caracteres, una mayúscula y un número.");
            contrasena.requestFocus();
            return false;
        }

        if (esRegistro) {
            for (Departamento departamento : departamentos) {
                if (nombreTexto.equalsIgnoreCase(departamento.getNombre())) {
                    utils.mostrarMensaje(mensaje, "Ya existe ese departamento");
                    nombre.requestFocus();
                    return false;
                }
            }
        }
        return true;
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
