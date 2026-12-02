package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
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
    private void enviarFormulario() {
        if (modoRegistro) {
            registrarDepartamento();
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
        descripcion.setText(modoRegistro
                ? "Crea el acceso de tu departamento para gestionar las instancias y atender las solicitudes ciudadanas."
                : "Accede al área de tu departamento para gestionar las instancias y atender las solicitudes ciudadanas.");
        tituloAcceso.setText(modoRegistro ? "Registro de departamento" : "Iniciar sesión");
        ayuda.setText(modoRegistro
                ? "Introduce el nombre de tu departamento y crea una contraseña."
                : "Introduce los datos de acceso de tu departamento.");
        contrasena.setPromptText(modoRegistro ? "Crea una contraseña" : "Introduce tu contraseña");
        sesion.setText(modoRegistro ? "Registrar departamento" : "Iniciar sesión");
        preguntaModo.setText(modoRegistro ? "¿Tienes cuenta?" : "¿Todavía no tiene cuenta?");
        registro.setText(modoRegistro ? "Iniciar sesión" : "Registrar");
    }

    @FXML
    private void iniciarSesion() {
        if (validarCampos()) {
            mostrarMensaje("El inicio de sesión de departamentos está pendiente de conectar al servidor.");
        }
    }

    @FXML
    private void registrarDepartamento() {
        if (validarCampos()) {
            mostrarMensaje("El registro de departamentos está pendiente de conectar al servidor. No se han guardado datos.");
        }
    }

    private boolean validarCampos() {
        if (nombre.getText().isBlank()) {
            mostrarMensaje("Introduce el nombre del departamento.");
            nombre.requestFocus();
            return false;
        }
        if (contrasena.getText().isEmpty()) {
            mostrarMensaje("Introduce la contraseña.");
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
