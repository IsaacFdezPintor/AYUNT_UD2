package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.ayunt_ud2.model.DAO.DepartamentoDAO;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.utils.ContrasenaHash;
import org.example.ayunt_ud2.utils.utils;

public class DepartamentoController {
    @FXML private TextField nombre;
    @FXML private PasswordField contrasena;
    @FXML private Label mensaje;
    @FXML private Label titulo;
    @FXML private Label descripcion;
    @FXML private Label tituloAcceso;
    @FXML private Label ayuda;
    @FXML private Label preguntaModo;
    @FXML private Button sesion;
    @FXML private Button registro;
    private boolean modoRegistro;


    @FXML
    private void enviarFormulario() throws SQLException {
        if (modoRegistro) {
            registrarse();
        } else {
            iniciarSesion();
        }
    }

    @FXML
    private void cambiarModo() {
        modoRegistro = !modoRegistro;
        actualizarModo();

        contrasena.clear();
        mensaje.setText("");
        mensaje.setVisible(false);
        mensaje.setManaged(false);
        nombre.requestFocus();
    }

    @FXML
    private void initialize() {
        actualizarModo();
    }

    private void actualizarModo() {
        titulo.setText(modoRegistro ? "Registra tu departamento" : "Área de departamentos");
        descripcion.setText(modoRegistro ? "Crea el acceso de tu departamento para gestionar las instancias y atender las solicitudes ciudadanas." : "Accede al área de tu departamento para gestionar las instancias y atender las solicitudes ciudadanas.");
        tituloAcceso.setText(modoRegistro ? "Registro de departamento" : "Iniciar sesión");
        ayuda.setText(modoRegistro
                ? "Introduce el nombre de tu departamento y crea una contraseña."
                : "Introduce los datos de acceso de tu departamento.");
        contrasena.setPromptText(modoRegistro ? "Crea una contraseña" : "Introduce tu contraseña");
        sesion.setText(modoRegistro   ? "Registrar departamento" : "Iniciar sesión");
        preguntaModo.setText(modoRegistro ? "¿Tienes cuenta?" : "¿Todavía no tiene cuenta?");
        registro.setText(modoRegistro ? "Iniciar sesión" : "Registrar");
    }

    @FXML
    private void registrarse() throws SQLException {
        String nombreIntroducido = nombre.getText().trim();
        String passwordIntroducida = contrasena.getText();
        DepartamentoDAO departamentoDAO = new DepartamentoDAO();
        List<Departamento> departamentos = departamentoDAO.getAll();

        if (!verificarFormulario(nombreIntroducido, passwordIntroducida) || !verificarNombreDuplicado(nombreIntroducido, departamentos)) {
            return;
        }

        Departamento departamentoNuevo = new Departamento(1,nombreIntroducido,passwordIntroducida);

        if (!departamentoDAO.save(departamentoNuevo)) {
            mostrarMensaje("No se pudo completar el registro.");
            return;
        }

        mostrarMensaje("Departamento registrado correctamente.");
    }


    private void iniciarSesion()  {
        String nombreIntroducido = nombre.getText().trim();
        String passwordIntroducida = contrasena.getText();
        DepartamentoDAO departamentoDA0 = new DepartamentoDAO();
        if (!verificarFormulario(nombreIntroducido,passwordIntroducida)){
            return;
        }
        try {
            List<Departamento> departamentos = departamentoDA0.getAll();
            for (Departamento departamento : departamentos) {
                boolean nombreCoincide = nombreIntroducido.equalsIgnoreCase(departamento.getNombre());
                boolean contrasenaCoincide = ContrasenaHash.verificar(passwordIntroducida, departamento.getContrasena());
                if (nombreCoincide && contrasenaCoincide) {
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

    private boolean verificarNombreDuplicado (String nombreTexto,List<Departamento> departamentos){
        for (Departamento departamento : departamentos) {
            if (nombreTexto.equalsIgnoreCase(departamento.getNombre())) {
                mostrarMensaje("Ya existe ese departamento");
                nombre.requestFocus();
                return false;
            }
        }
        return true;
    }

    private boolean verificarFormulario (String nombreTexto, String passwordTexto){
        if (nombreTexto.isBlank()) {
            mostrarMensaje("Introduce tu nombre de departamento");
            nombre.requestFocus();
            return false;
        }

        if (passwordTexto.isEmpty()) {
            mostrarMensaje("Introduce tu contraseña.");
            contrasena.requestFocus();
            return false;
        }
        if (modoRegistro && !passwordTexto.matches("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")) {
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

    @FXML
    private void volverInicio(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "hello-view.fxml");
    }
}
