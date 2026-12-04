package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;
import org.example.ayunt_ud2.model.DAO.GestionaDAO;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.model.entity.Estado;
import org.example.ayunt_ud2.model.entity.Gestiona;
import org.example.ayunt_ud2.utils.utils;

// Controlador de la pantalla principal del departamento.
public class PrincipalDepartamentoController {
    @FXML private Label saludo;
    @FXML private Label tituloSeccion;
    @FXML private Label descripcionSeccion;
    @FXML private Label nombreDepartamento;
    @FXML private Label idDepartamento;
    @FXML private VBox panelInstancias;
    @FXML private VBox panelDepartamento;
    @FXML private Button botonInstancias;
    @FXML private Button botonDepartamento;
    @FXML private TableView<Gestiona> tablaInstancias;
    @FXML private TableColumn<Gestiona, Integer> columnaRegistro;
    @FXML private TableColumn<Gestiona, LocalDate> columnaFecha;
    @FXML private TableColumn<Gestiona, String> columnaAsunto;
    @FXML private TableColumn<Gestiona, String> columnaEstado;
    @FXML private TableColumn<Gestiona, String> columnaUsuario;

    private Departamento departamentoActual;

    @FXML
    private void initialize() {
        tablaInstancias.setRowFactory(tabla -> {
            TableRow<Gestiona> fila = new TableRow<>();

            fila.setOnMouseClicked(evento -> {
                if (!fila.isEmpty() && evento.getButton() == MouseButton.PRIMARY) {
                    mostrarDetalle(fila.getItem());
                }
            });

            return fila;
        });
        columnaRegistro.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(
                fila.getValue().getInstancia().getNumero_registro()));
        columnaFecha.setCellValueFactory(fila -> new ReadOnlyObjectWrapper<>(
                fila.getValue().getInstancia().getF_Presentada()));
        columnaAsunto.setCellValueFactory(fila -> new ReadOnlyStringWrapper(
                fila.getValue().getInstancia().getAsunto()));
        columnaEstado.setCellValueFactory(fila -> new ReadOnlyStringWrapper(
                fila.getValue().getEstado()));
        columnaUsuario.setCellValueFactory(fila -> new ReadOnlyStringWrapper(
                fila.getValue().getInstancia().getUsuario().getDNI()));
        abrirInstancias();
    }

    private void mostrarDetalle(Gestiona gestion) {
        var instancia = gestion.getInstancia();
        TextArea detalle = new TextArea(
                "Número de registro: " + instancia.getNumero_registro()
                        + "\nFecha de presentación: " + instancia.getF_Presentada()
                        + "\n\nAsunto:\n" + instancia.getAsunto()
                        + "\n\nContenido:\n" + (instancia.getContenido() == null ? "" : instancia.getContenido())
                        + "\n\nEstado actual: " + gestion.getEstado()
                        + "\n\nObservaciones:\n" + (gestion.getObservacion() == null ? "" : gestion.getObservacion())
                        + "\nFecha de aprobación: "
                        + (gestion.getFechaAprobacion() == null ? "Sin aprobar" : gestion.getFechaAprobacion())
                        + "\n\nUsuario que presentó la instancia:"
                        + "\nNombre: " + instancia.getUsuario().getNombre()
                        + "\nDNI: " + instancia.getUsuario().getDNI()

                );
    }

    // Recibe el departamento que ha iniciado sesión.
    public void mostrarDepartamento(Departamento departamento) {
        if (departamento == null) {
            return;
        }
        departamentoActual = departamento;
        saludo.setText("Bienvenido, " + departamento.getNombre());
        nombreDepartamento.setText(departamento.getNombre());
        idDepartamento.setText(String.valueOf(departamento.getId()));
        cargarInstanciasDepartamento();
    }

    private void cargarInstanciasDepartamento() {
        tablaInstancias.getItems().clear();
        if (departamentoActual == null) {
            return;
        }
        try {
            tablaInstancias.getItems().setAll(new GestionaDAO().getPorDepartamento(departamentoActual));
            tablaInstancias.setPlaceholder(new Label("No hay instancias asignadas."));
        } catch (SQLException e) {
            e.printStackTrace();
            tablaInstancias.setPlaceholder(new Label("No se pudieron cargar las instancias. Vuelve a pulsar Instancias recibidas."));
        }
    }

    // Alterna los paneles y resalta la opción elegida en el menú.
    private void mostrarSeccion(VBox panelActivo, Button botonActivo, String titulo, String descripcion) {
        for (VBox panel : new VBox[]{panelInstancias, panelDepartamento}) {
            panel.setVisible(panel == panelActivo);
            panel.setManaged(panel == panelActivo);
        }
        for (Button boton : new Button[]{botonInstancias, botonDepartamento}) {
            boton.getStyleClass().remove("opcionActiva");
        }
        botonActivo.getStyleClass().add("opcionActiva");
        tituloSeccion.setText(titulo);
        descripcionSeccion.setText(descripcion);
    }

    @FXML
    private void abrirInstancias() {
        mostrarSeccion(panelInstancias, botonInstancias, "Instancias recibidas",
                "Consulta las solicitudes asignadas a tu departamento.");
        cargarInstanciasDepartamento();
    }

    @FXML
    private void abrirDepartamento() {
        mostrarSeccion(panelDepartamento, botonDepartamento, "Mi departamento",
                "Consulta los datos de tu departamento.");
    }

    @FXML
    private void cerrarSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicio.fxml");
        departamentoActual = null;
        tablaInstancias.getItems().clear();
    }

    //TODO Mostrar numero de solicitudes realizadas


}
