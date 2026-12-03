package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import org.example.ayunt_ud2.model.DAO.DepartamentoDAO;
import org.example.ayunt_ud2.model.DAO.GestionaDAO;
import org.example.ayunt_ud2.model.DAO.InstanciaDAO;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.model.entity.Gestiona;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.utils.utils;

public class PrincipalUsuarioController {

    @FXML private Label saludo;
    @FXML private Label nombreUsuario;
    @FXML private Label correoUsuario;
    @FXML private Label dniUsuario;
    @FXML private Label tituloSeccion;
    @FXML private Label descripcionSeccion;
    @FXML private Label mensajeInstancia;

    @FXML private VBox panelNueva;
    @FXML private VBox panelInstancias;
    @FXML private VBox panelPerfil;
    @FXML private VBox departamentosContainer;

    @FXML private Button botonNueva;
    @FXML private Button botonInstancias;
    @FXML private Button botonPerfil;

    @FXML private TextField asunto;
    @FXML private TextArea contenido;

    @FXML private TableView<Gestiona> tablaInstancias;
    @FXML private TableColumn<Gestiona, String> columnaAsunto;
    @FXML private TableColumn<Gestiona, String> columnaEstado;
    @FXML private TableColumn<Gestiona, String> columnaDepartamento;

    private Usuario usuarioActual;

    @FXML
    private void initialize() throws SQLException {
        configurarTabla();
        cargarDepartamentos();
        abrirInstancias();
    }

    private void configurarTabla() {
        columnaAsunto.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(
                        fila.getValue().getInstancia().getAsunto()
                )
        );

        columnaEstado.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(
                        fila.getValue().getEstado()
                )
        );

        columnaDepartamento.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(
                        fila.getValue().getDepartamento().getNombre()
                )
        );
    }

    public void mostrarUsuario(Usuario usuario) {
        if (usuario == null) {
            return;
        }

        usuarioActual = usuario;

        saludo.setText("Bienvenido, " + usuario.getNombre());
        nombreUsuario.setText(usuario.getNombre());
        correoUsuario.setText(usuario.getEmail());
        dniUsuario.setText(usuario.getDNI());

        cargarInstanciasUsuario();
    }

    private void cargarDepartamentos() throws SQLException {
        DepartamentoDAO departamentoDAO = new DepartamentoDAO();
        List<Departamento> departamentos = departamentoDAO.getAll();

        departamentosContainer.getChildren().clear();

        for (Departamento departamento : departamentos) {
            CheckBox casilla = new CheckBox(departamento.getNombre());
            casilla.setUserData(departamento);
            departamentosContainer.getChildren().add(casilla);
        }
    }

    private List<Departamento> obtenerDepartamentosSeleccionados() {
        List<Departamento> seleccionados = new ArrayList<>();

        for (Node nodo : departamentosContainer.getChildren()) {
            if (nodo instanceof CheckBox) {
                CheckBox casilla = (CheckBox) nodo;

                if (casilla.isSelected()) {
                    seleccionados.add((Departamento) casilla.getUserData());
                }
            }
        }

        return seleccionados;
    }

    private void cargarInstanciasUsuario() {
        if (usuarioActual == null) {
            return;
        }

        try {
            GestionaDAO gestionaDAO = new GestionaDAO();

            List<Gestiona> filas =
                    gestionaDAO.getPorDniUsuario(usuarioActual.getDNI());

            tablaInstancias.getItems().setAll(filas);

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarMensajeInstancia("No se pudieron cargar tus solicitudes.");
        }
    }

    @FXML
    private void crearInstancia() {
        if (usuarioActual == null) {
            mostrarMensajeInstancia("No se ha identificado al usuario.");
            return;
        }

        String asuntoIntroducido = asunto.getText().trim();
        String contenidoIntroducido = contenido.getText().trim();
        List<Departamento> departamentosSeleccionados =
                obtenerDepartamentosSeleccionados();

        try {
            InstanciaDAO instanciaDAO = new InstanciaDAO();
            List<Instancia> instancias = instanciaDAO.getAll();

            if (!validarFormulario(
                    asuntoIntroducido,
                    contenidoIntroducido,
                    instancias,
                    departamentosSeleccionados
            )) {
                return;
            }

            Instancia instanciaNueva = new Instancia(
                    LocalDate.now(),
                    asuntoIntroducido,
                    contenidoIntroducido,
                    usuarioActual
            );

            /*
             * save debe guardar la instancia y recuperar su numero_registro.
             * Después, GestionaDAO debe asociar ese número con cada
             * departamento seleccionado.
             */
            if (!instanciaDAO.save(instanciaNueva)) {
                mostrarMensajeInstancia("No se pudo guardar la instancia.");
                return;
            }

            GestionaDAO gestionaDAO = new GestionaDAO();

            boolean asignacionesGuardadas = gestionaDAO.asignarDepartamentos(aNueva.getN_Registro(), departamentosSeleccionados);

            if (!asignacionesGuardadas) {
                mostrarMensajeInstancia(
                        "La instancia se guardó, pero no se pudieron asignar los departamentos."
                );
                return;
            }

            mostrarMensajeInstancia("Instancia registrada correctamente.");
            asunto.clear();
            contenido.clear();
            limpiarDepartamentosSeleccionados();
            cargarInstanciasUsuario();
            abrirInstancias();

        } catch (SQLException e) {
            e.printStackTrace();
            mostrarMensajeInstancia("Error al guardar o cargar los datos.");
        }
    }

    private boolean validarFormulario(
            String asuntoTexto,
            String contenidoTexto,
            List<Instancia> instancias,
            List<Departamento> departamentos
    ) {
        if (asuntoTexto.isBlank()) {
            mostrarMensajeInstancia("Escribe el asunto de la solicitud.");
            asunto.requestFocus();
            return false;
        }

        if (contenidoTexto.isBlank()) {
            mostrarMensajeInstancia("Describe el contenido de tu solicitud.");
            contenido.requestFocus();
            return false;
        }

        if (departamentos.isEmpty()) {
            mostrarMensajeInstancia("Selecciona al menos un departamento.");
            departamentosContainer.requestFocus();
            return false;
        }

        for (Instancia instancia : instancias) {
            if (asuntoTexto.equalsIgnoreCase(instancia.getAsunto())) {
                mostrarMensajeInstancia(
                        "Ya existe una instancia con ese asunto."
                );
                asunto.requestFocus();
                return false;
            }
        }

        return true;
    }

    private void limpiarDepartamentosSeleccionados() {
        for (Node nodo : departamentosContainer.getChildren()) {
            if (nodo instanceof CheckBox) {
                ((CheckBox) nodo).setSelected(false);
            }
        }
    }

    private void mostrarMensajeInstancia(String texto) {
        mensajeInstancia.setText(texto);
        mensajeInstancia.setVisible(true);
        mensajeInstancia.setManaged(true);
    }

    private void ocultarMensajeInstancia() {
        mensajeInstancia.setText("");
        mensajeInstancia.setVisible(false);
        mensajeInstancia.setManaged(false);
    }

    @FXML
    private void abrirNueva() {
        ocultarMensajeInstancia();

        mostrarSeccion(
                panelNueva,
                botonNueva,
                "Nueva instancia",
                "Prepara una solicitud dirigida al Ayuntamiento."
        );
    }

    @FXML
    private void abrirInstancias() {
        mostrarSeccion(
                panelInstancias,
                botonInstancias,
                "Mis instancias",
                "Consulta tus solicitudes y su estado de tramitación."
        );

        cargarInstanciasUsuario();
    }

    @FXML
    private void abrirPerfil() {
        mostrarSeccion(
                panelPerfil,
                botonPerfil,
                "Mi perfil",
                "Consulta los datos de tu cuenta ciudadana."
        );
    }

    private void mostrarSeccion(
            VBox panelActivo,
            Button botonActivo,
            String titulo,
            String descripcion
    ) {
        VBox[] paneles = {
                panelNueva,
                panelInstancias,
                panelPerfil
        };

        for (VBox panel : paneles) {
            boolean activo = panel == panelActivo;
            panel.setVisible(activo);
            panel.setManaged(activo);
        }

        Button[] botones = {
                botonNueva,
                botonInstancias,
                botonPerfil
        };

        for (Button boton : botones) {
            boton.getStyleClass().remove("opcionActiva");
        }

        botonActivo.getStyleClass().add("opcionActiva");
        tituloSeccion.setText(titulo);
        descripcionSeccion.setText(descripcion);
    }

    @FXML
    private void cerrarSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "hello-view.fxml");
    }
}