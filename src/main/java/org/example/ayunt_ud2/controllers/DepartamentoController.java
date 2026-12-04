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

// Controlador de la pantalla de acceso y registro de departamentos.
public class DepartamentoController {
    @FXML private Label institucion;
    @FXML private HBox cabecera;
    @FXML private Region detalle;
    @FXML private VBox presentacion;
    @FXML private VBox panelAcceso;
    @FXML private BorderPane pantalla;
    // Campos y controles utilizados en el formulario.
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

    // Indica si el formulario está en modo de registro.
    private boolean modoRegistro;


    // Método que ejecuta el botón del formulario según el modo actual.
    @FXML
    private void enviarFormulario() {
        if (modoRegistro) {
            registrarse();
        } else {
            iniciarSesion();
        }
    }

    // Alterna entre el inicio de sesión y el registro.
    @FXML
    private void cambiarModo() {
        modoRegistro = !modoRegistro;
        actualizarModo();

        // Limpia la contraseña y el mensaje anterior, y devuelve el foco al nombre.
        contrasena.clear();
        mensaje.setText("");
        mensaje.setVisible(false);
        mensaje.setManaged(false);
        nombre.requestFocus();
    }

    // Configura los textos del formulario al cargar la pantalla.
    @FXML
    private void initialize() {
        actualizarModo();
    }

    // Cambia los textos y los botones según el modo actual.
    private void actualizarModo() {
        titulo.setText(modoRegistro ? "Registra tu departamento" : "Área de departamentos");
        descripcion.setText(modoRegistro ? "Crea el acceso de tu departamento para gestionar las instancias y atender las solicitudes ciudadanas." : "Accede al área de tu departamento para gestionar las instancias y atender las solicitudes ciudadanas.");
        tituloAcceso.setText(modoRegistro ? "Registro de departamento" : "Iniciar sesión");
        ayuda.setText(modoRegistro
                ? "Introduce el nombre de tu departamento y crea una contraseña."
                : "Introduce los datos de acceso de tu departamento.");
        contrasena.setPromptText(modoRegistro ? "Crea una contraseña" : "Introduce tu contraseña");
        sesion.setText(modoRegistro ? "Registrar departamento" : "Iniciar sesión");
        preguntaModo.setText(modoRegistro ? "¿Tienes cuenta?" : "¿Todavía no tiene cuenta?");
        registro.setText(modoRegistro ? "Iniciar sesión" : "Registrar");
    }

    // Registra un departamento con los datos escritos en el formulario.
    @FXML
    private void registrarse() {
        // Lee el nombre y la contraseña escritos en el formulario.
        String nombreIntroducido = nombre.getText().trim();
        String passwordIntroducida = contrasena.getText();
        if (!verificarFormulario(nombreIntroducido, passwordIntroducida, List.of())) {
            return;
        }
        try {
            // Obtiene los departamentos guardados para comprobar si el nombre ya existe.
            DepartamentoDAO departamentoDAO = new DepartamentoDAO();
            List<Departamento> departamentos = departamentoDAO.getAll();

            // Termina el registro si los datos no son válidos o el nombre ya está registrado.
            if (!verificarFormulario(nombreIntroducido, passwordIntroducida, departamentos)) {
                return;
            }

            // Crea el objeto con los datos del nuevo departamento.
            Departamento departamentoNuevo = new Departamento(1, nombreIntroducido, passwordIntroducida);

            // Guarda el departamento y muestra un mensaje si falla el registro.
            if (!departamentoDAO.save(departamentoNuevo)) {
                utils.mostrarMensaje(mensaje, "No se pudo completar el registro.");
                return;
            }

            utils.mostrarMensaje(mensaje, "Departamento registrado correctamente.");
        } catch (SQLException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensaje, "No se pudo completar el registro. Comprueba la conexión con la base de datos.");
        }
    }

    // Comprueba los datos de acceso del departamento.
    private void iniciarSesion() {
        // Lee el nombre y la contraseña escritos en el formulario.
        String nombreIntroducido = nombre.getText().trim();
        String passwordIntroducida = contrasena.getText();
        DepartamentoDAO departamentoDA0 = new DepartamentoDAO();
        try {
            // Obtiene los departamentos guardados en la base de datos.
            List<Departamento> departamentos = departamentoDA0.getAll();
            // Comprueba que se hayan introducido el nombre y la contraseña.
            if (!verificarFormulario(nombreIntroducido, passwordIntroducida, departamentos)) {
                return;
            }
            // Recorre la lista para encontrar un departamento con esos datos de acceso.
            for (Departamento departamento : departamentos) {
                // Compara los nombres sin distinguir mayúsculas y minúsculas.
                boolean nombreCoincide = nombreIntroducido.equalsIgnoreCase(departamento.getNombre());

                if (nombreCoincide && ContrasenaHash.verificar(passwordIntroducida, departamento.getContrasena())) {
                    abrirPrincipal(departamento);
                    return;
                }
            }
            // Se muestra si ningún departamento coincide con los datos introducidos.
            utils.mostrarMensaje(mensaje, "Correo o contraseña incorrectos.");

        } catch (IOException | SQLException e) {
            // Ocurre si hay un problema al consultar la base de datos.
            e.printStackTrace();
            utils.mostrarMensaje(mensaje, "Estamos teniendo problemas tecnicos. Prueba dentro de unos minutos");
            System.out.println("No se pudo abrir tu área personal. Inténtalo de nuevo.");
        }
    }


    // Abre la pantalla principal y entrega el departamento autenticado.
    private void abrirPrincipal(Departamento departamento) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/org/example/ayunt_ud2/principalDepartamentos.fxml"));
        Parent vista = loader.load();
        PrincipalDepartamentoController controller = loader.getController();
        controller.mostrarDepartamento(departamento);
        contrasena.clear();
        nombre.getScene().setRoot(vista);
    }

    // Comprueba que se hayan rellenado los campos y valida la contraseña al registrarse.
    private boolean verificarFormulario(String nombreTexto, String passwordTexto, List<Departamento> departamentos) {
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
        // Exige al menos 8 caracteres, una mayúscula y un número durante el registro.
        if (modoRegistro && !passwordTexto.matches("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")) {
            utils.mostrarMensaje(mensaje, "La contraseña debe tener al menos 8 caracteres, una mayúscula y un número.");
            contrasena.requestFocus();
            return false;
        }
        // Si esta en modoResgitro recorrerá la lista de Departamentos , para ver si ya existe
        if (modoRegistro) {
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


    // Método ejecutado al pulsar el botón para volver a la pantalla inicial.
    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicio.fxml");
    }
}
