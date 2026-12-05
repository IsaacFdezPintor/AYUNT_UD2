package org.example.ayunt_ud2.controllers;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import org.example.ayunt_ud2.utils.utils;

/**
 * Controla los eventos y la presentación de la vista Inicio.
 */
public class InicioController {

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
     * Abre el formulario de registro ciudadano.
     * @param evento evento que origina la acción
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    @FXML
    private void abrirRegistro(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "registrar.fxml");
    }

    /**
     * Muestra el área de departamentos o la sección de datos del departamento actual.
     * @param evento evento que origina la acción
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    @FXML
    private void abrirDepartamento(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "departamento.fxml");
    }
}