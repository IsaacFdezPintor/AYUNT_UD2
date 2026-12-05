package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.ayunt_ud2.model.DAO.DepartamentoDAO;
import org.example.ayunt_ud2.model.DAO.GestionaDAO;
import org.example.ayunt_ud2.model.DAO.InstanciaDAO;
import org.example.ayunt_ud2.model.DAO.UsuarioDAO;
import org.example.ayunt_ud2.model.entity.*;
import org.example.ayunt_ud2.utils.utils;

/**
 * Controla los eventos y la presentación de la vista PrincipalUsuario.
 */
public class PrincipalUsuarioController {
    @FXML private Label saludo;
    @FXML private TextField campoNombrePerfil;
    @FXML private TextField campoCorreoPerfil;
    @FXML private Label dniUsuario;
    @FXML private Label tituloSeccion;
    @FXML private Label descripcionSeccion;
    @FXML private Label mensajeInstancia;
    @FXML private Label confirmacionInstancia;
    @FXML private Label errorListado;
    @FXML private Label mensajePerfil;
    @FXML private Label numeroSolicitudes;
    @FXML private VBox panelNueva;
    @FXML private VBox panelInstancias;
    @FXML private VBox panelDetalle;
    @FXML private TextArea textoDetalle;
    @FXML private VBox panelPerfil;
    @FXML private VBox departamentosContainer;
    @FXML private Button botonNueva;
    @FXML private Button botonInstancias;
    @FXML private Button botonPerfil;
    @FXML private TextField asunto;
    @FXML private TextArea contenido;
    @FXML private TableView<Instancia> tablaInstancias;
    @FXML private TableColumn<Instancia, Integer> columnaNumeroRegistro;
    @FXML private TableColumn<Instancia, LocalDate> columnaFecha;
    @FXML private TableColumn<Instancia, String> columnaAsunto;
    @FXML private ComboBox<Departamento> filtroDepartamento;
    @FXML private ComboBox<Estado> filtroEstado;

    private Usuario usuarioActual;

    /**
     * Configura los controles y los datos iniciales de la vista tras cargar el FXML.
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    @FXML
    private void initialize() throws SQLException {
        configurarTabla();
        cargarDepartamentos();
        filtroEstado.getItems().setAll(Estado.values());
        filtroEstado.setOnAction(event -> cargarInstanciasUsuario());
    }

    /**
     * Establece el usuario autenticado y carga su perfil y sus solicitudes.
     * @param usuario usuario cuyos datos se utilizan en la operación
     */
    public void mostrarUsuario(Usuario usuario) {
        if (usuario == null) {
            return;
        }

        usuarioActual = usuario;

        saludo.setText("Bienvenido, " + usuario.getNombre());
        campoNombrePerfil.setText(usuario.getNombre());
        campoCorreoPerfil.setText(usuario.getEmail());
        dniUsuario.setText(usuario.getDNI());

        abrirInstancias();
    }

    /**
     * Muestra el panel elegido y actualiza la navegación y los encabezados de la sección.
     * @param panelActivo panel que debe quedar visible
     * @param botonActivo botón de navegación que se resalta
     * @param titulo encabezado de la sección que se muestra
     * @param descripcion texto explicativo de la sección
     */
    private void mostrarSeccion(VBox panelActivo, Button botonActivo, String titulo, String descripcion) {
        VBox[] paneles = {panelNueva, panelInstancias, panelPerfil};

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

    /**
     * Enlaza las columnas con los datos de las solicitudes y configura la consulta de detalles.
     */
    private void configurarTabla() {
        tablaInstancias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        columnaNumeroRegistro.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(
                        fila.getValue().getNumero_registro()
                )
        );

        columnaFecha.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().getF_Presentada()
                )
        );

        columnaAsunto.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getAsunto()
                )
        );

        tablaInstancias.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionada) -> {
                    panelDetalle.setVisible(false);
                    panelDetalle.setManaged(false);
                    if (seleccionada != null) {
                        errorListado.setVisible(false);
                        errorListado.setManaged(false);
                        try {
                            mostrarDetalleInstancia(seleccionada);
                        } catch (SQLException e) {
                            e.printStackTrace();
                            utils.mostrarMensaje(errorListado, "No se pudo cargar el detalle de la instancia.");
                        }
                    }
                });
    }

    /**
     * Recoge los departamentos cuyas casillas están marcadas.
     * @return registros encontrados; una lista vacía si no hay resultados
     */
    private List<Departamento> obtenerDepartamentosSeleccionados() {
        List<Departamento> seleccionados = new ArrayList<>();

        for (Node nodo : departamentosContainer.getChildren()) {
            if (nodo instanceof CheckBox casilla && casilla.isSelected()) {
                seleccionados.add((Departamento) casilla.getUserData());
            }
        }

        return seleccionados;
    }

    /**
     * Carga las solicitudes del usuario autenticado combinando los filtros de departamento y estado.
     */
    private void cargarInstanciasUsuario() {
        cerrarDetalleInstancia();

        try {
            InstanciaDAO instanciaDAO = new InstanciaDAO();
            Departamento departamento = filtroDepartamento.getValue();
            Estado estado = filtroEstado.getValue();

            List<Instancia> instancias;
            if (estado != null) {
                instancias = instanciaDAO.getPorDniUsuarioYEstado(usuarioActual, estado, departamento);
            } else if (departamento != null) {
                instancias = instanciaDAO.getPorDniUsuarioYDepartamento(usuarioActual, departamento);
            } else {
                instancias = instanciaDAO.getPorDniUsuario(usuarioActual);
            }

            numeroSolicitudes.setText("Solicitudes enviadas: " + instancias.size());

            tablaInstancias.getItems().setAll(instancias);
            errorListado.setVisible(false);
            errorListado.setManaged(false);

        } catch (SQLException e) {
            e.printStackTrace();
            utils.mostrarMensaje(errorListado, "No se pudieron cargar tus instancias.");
        }
    }

    /**
     * Quita los filtros de departamento y estado y recarga todas las solicitudes del usuario.
     */
    @FXML
    private void mostrarTodasInstancias() {
        filtroDepartamento.setValue(null);
        filtroEstado.setValue(null);
        cargarInstanciasUsuario();
    }

    /**
     * Valida y registra una solicitud y la asigna a los departamentos seleccionados.
     */
    @FXML
    private void crearInstancia() {
        String asuntoIntroducido = asunto.getText().trim();
        String contenidoIntroducido = contenido.getText().trim();
        List<Departamento> departamentosSeleccionados =
                obtenerDepartamentosSeleccionados();
        GestionaDAO gestionaDAO = new GestionaDAO();

        try {
            InstanciaDAO instanciaDAO = new InstanciaDAO();
            List<Instancia> instancias = instanciaDAO.getAll();

            if (!validarFormulario(asuntoIntroducido, contenidoIntroducido, instancias, departamentosSeleccionados)) {
                return;
            }

            Instancia instanciaNueva = new Instancia(LocalDate.now(), asuntoIntroducido, contenidoIntroducido, usuarioActual);

            if (!instanciaDAO.save(instanciaNueva)) {
                utils.mostrarMensaje(mensajeInstancia, "No se pudo guardar la instancia.");
                return;
            }

            if (!gestionaDAO.asignarDepartamentos(instanciaNueva, departamentosSeleccionados)) {
                utils.mostrarMensaje(mensajeInstancia,
                        "La instancia se guardó, pero no se pudo asignar a los departamentos seleccionados.");
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensajeInstancia, "No se pudo completar el registro de la instancia.");
            return;
        }

        mensajeInstancia.setVisible(false);
        mensajeInstancia.setManaged(false);
        asunto.clear();
        contenido.clear();
        limpiarDepartamentosSeleccionados();
        abrirInstancias();
        utils.mostrarMensaje(confirmacionInstancia, "Instancia registrada correctamente.");
    }

    /**
     * Valida los campos obligatorios y los duplicados antes de guardar el formulario.
     * @param asuntoTexto asunto introducido en el formulario
     * @param contenidoTexto descripción de los hechos y de lo solicitado al Ayuntamiento
     * @param instancias solicitudes existentes utilizadas para validar el formulario
     * @param departamentos departamentos seleccionados como destinatarios de la solicitud
     * @return true si los datos son válidos; false si alguna validación falla
     */
    private boolean validarFormulario(String asuntoTexto, String contenidoTexto, List<Instancia> instancias, List<Departamento> departamentos) {
        if (asuntoTexto.isBlank()) {
            utils.mostrarMensaje(
                    mensajeInstancia,
                    "Escribe el asunto de la solicitud."
            );
            asunto.requestFocus();
            return false;
        }

        if (contenidoTexto.isBlank()) {
            utils.mostrarMensaje(
                    mensajeInstancia,
                    "Describe el contenido de tu solicitud."
            );
            contenido.requestFocus();
            return false;
        }

        if (departamentos.isEmpty()) {
            utils.mostrarMensaje(
                    mensajeInstancia,
                    "Selecciona al menos un departamento."
            );
            departamentosContainer.requestFocus();
            return false;
        }

        for (Instancia instancia : instancias) {
            if (asuntoTexto.equalsIgnoreCase(instancia.getAsunto())) {
                utils.mostrarMensaje(
                        mensajeInstancia,
                        "Ya existe una instancia con ese asunto."
                );
                asunto.requestFocus();
                return false;
            }
        }

        return true;
    }

    /**
     * Desmarca las casillas de departamentos del formulario de solicitud.
     */
    private void limpiarDepartamentosSeleccionados() {
        for (Node nodo : departamentosContainer.getChildren()) {
            if (nodo instanceof CheckBox casilla) {
                casilla.setSelected(false);
            }
        }
    }

    /**
     * Muestra el formulario para crear una solicitud.
     */
    @FXML
    private void abrirNueva() {
        mostrarSeccion(
                panelNueva,
                botonNueva,
                "Nueva instancia",
                "Prepara una solicitud dirigida al Ayuntamiento."
        );
    }

    /**
     * Muestra el listado de solicitudes y actualiza sus datos.
     */
    @FXML
    private void abrirInstancias() {
        confirmacionInstancia.setVisible(false);
        confirmacionInstancia.setManaged(false);
        mostrarSeccion(
                panelInstancias,
                botonInstancias,
                "Mis instancias",
                "Consulta tus solicitudes."
        );

        cargarInstanciasUsuario();
    }

    /**
     * Muestra los datos personales del usuario actual.
     */
    @FXML
    private void abrirPerfil() {
        mostrarSeccion(
                panelPerfil,
                botonPerfil,
                "Mi perfil",
                "Consulta los datos de tu cuenta ciudadana."
        );
    }


    /**
     * Regresa al inicio y descarta los datos de la sesión actual.
     * @param evento evento que origina la acción
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    @FXML
    private void cerrarSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicio.fxml");
    }

    /**
     * Valida y guarda el nombre y el correo electrónico del usuario.
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    @FXML
    private void actualizarPerfil() throws SQLException {
        UsuarioDAO usuarioDAO = new UsuarioDAO();
        if (usuarioActual == null) {
            utils.mostrarMensaje(
                    mensajePerfil,
                    "No se ha identificado al usuario."
            );
            return;
        }

        String nombreNuevo = campoNombrePerfil.getText().trim();
        String correoNuevo = campoCorreoPerfil.getText().trim();

        if (nombreNuevo.isBlank() || correoNuevo.isBlank()) {
            utils.mostrarMensaje(
                    mensajePerfil,
                    "El nombre y el correo son obligatorios."
            );
            return;
        }

        for (Usuario usuario : usuarioDAO.getAll()) {
            boolean esOtroUsuario = !usuarioActual.getDNI().equalsIgnoreCase(usuario.getDNI());

            if (esOtroUsuario && correoNuevo.equalsIgnoreCase(usuario.getEmail())) {
                utils.mostrarMensaje(mensajePerfil, "Ese correo ya está en uso.");
                campoCorreoPerfil.requestFocus();
                return;
            }
        }

        if (!correoNuevo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            utils.mostrarMensaje(
                    mensajePerfil,
                    "Introduce un correo electrónico válido."
            );
            return;
        }


        try {
                usuarioActual.setNombre(nombreNuevo);
                usuarioActual.setEmail(correoNuevo);
            if (usuarioDAO.actualizarPerfil(usuarioActual)) {
                saludo.setText("Bienvenido, " + nombreNuevo);

                utils.mostrarMensaje(mensajePerfil, "Perfil actualizado correctamente.");
            } else {
                utils.mostrarMensaje(mensajePerfil, "No se pudo actualizar el perfil.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            utils.mostrarMensaje(
                    mensajePerfil,
                    "Error al actualizar el perfil."
            );
        }
    }

    /**
     * Carga los departamentos y configura las casillas y el selector de filtro.
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    private void cargarDepartamentos() throws SQLException {
        DepartamentoDAO departamentoDAO = new DepartamentoDAO();
        List<Departamento> departamentos = departamentoDAO.getAll();

        departamentosContainer.getChildren().clear();

        for (Departamento departamento : departamentos) {
            CheckBox casilla = new CheckBox(departamento.getNombre());
            casilla.setUserData(departamento);
            departamentosContainer.getChildren().add(casilla);
        }

        filtroDepartamento.getItems().setAll(departamentos);

        filtroDepartamento.setConverter(new StringConverter<>() {

            /**
             * Obtiene el nombre del departamento para mostrarlo en el selector.
             * @param departamento departamento al que se aplica la operación
             * @return nombre del departamento o una cadena vacía si no hay selección
             */
            @Override
            public String toString(Departamento departamento) {
                return departamento == null ? "" : departamento.getNombre();
            }

            /**
             * Devuelve nulo porque el selector de departamentos no admite entrada libre.
             * @param texto texto utilizado en la operación
             * @return null, ya que el selector no permite introducir valores nuevos
             */
            @Override
            public Departamento fromString(String texto) {
                return null;
            }
        });

        filtroDepartamento.setOnAction(event -> cargarInstanciasUsuario());
    }


    /**
     * Consulta la gestión de la solicitud y muestra su estado y observaciones por departamento.
     * @param instancia solicitud sobre la que se realiza la operación
     * @throws SQLException si falla el acceso o la operación en la base de datos
     */
    private void mostrarDetalleInstancia(Instancia instancia) throws SQLException {

        GestionaDAO gestionaDAO = new GestionaDAO();

        List<Gestiona> gestiones = gestionaDAO.getPorNumeroRegistro(instancia);

        StringBuilder detalles = new StringBuilder()
                .append("Número de registro: ").append(instancia.getNumero_registro())
                .append("\nAsunto: ").append(instancia.getAsunto())
                .append("\nFecha: ").append(instancia.getF_Presentada())
                .append("\nContenido: ").append(instancia.getContenido());

        for (Gestiona gestiona : gestiones) {
            String observacion = gestiona.getObservacion();

            if (observacion == null || observacion.isBlank()) {
                observacion = "Sin observaciones";
            }

            detalles.append("\n\nDepartamento: ")
                    .append(gestiona.getDepartamento().getNombre())
                    .append("\nEstado: ")
                    .append(gestiona.getEstado())
                    .append("\nObservación: ")
                    .append(observacion);
        }

        textoDetalle.setText(detalles.toString());
        textoDetalle.positionCaret(0);
        panelDetalle.setManaged(true);
        panelDetalle.setVisible(true);
    }

    /**
     * Oculta el detalle y desmarca la solicitud seleccionada.
     */
    @FXML
    private void cerrarDetalleInstancia() {
        tablaInstancias.getSelectionModel().clearSelection();
    }

    /**
     * Solicita la eliminación de la instancia seleccionada, si existe.
     */
    @FXML
    private void eliminarInstanciaSeleccionada() {
        Instancia instancia = tablaInstancias.getSelectionModel().getSelectedItem();
        if (instancia != null) {
            confirmarEliminacionInstancia(instancia);
        }
    }

    /**
     * Pide confirmación y elimina la solicitud y sus asignaciones, actualizando el listado.
     * @param instancia solicitud sobre la que se realiza la operación
     */
    private void confirmarEliminacionInstancia(Instancia instancia) {
        ButtonType eliminar = new ButtonType("Eliminar");
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "Se eliminará la instancia y su seguimiento por los departamentos.",
                ButtonType.CANCEL, eliminar);
        confirmacion.setTitle("Eliminar instancia");
        confirmacion.setHeaderText("¿Eliminar la instancia " + instancia.getNumero_registro() + "?");
        if (confirmacion.showAndWait().filter(eliminar::equals).isEmpty()) {
            return;
        }

        confirmacionInstancia.setVisible(false);
        confirmacionInstancia.setManaged(false);
        try {
            if (new InstanciaDAO().eliminar(instancia)) {
                cargarInstanciasUsuario();
                utils.mostrarMensaje(confirmacionInstancia, "Instancia eliminada correctamente.");
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        utils.mostrarMensaje(errorListado, "No se pudo eliminar la instancia.");
    }

    /**
     * Elimina al usuario actual si no tiene instancias asociadas y cierra su sesión.
     * @param evento evento que origina la acción
     */
    @FXML
    private void eliminarPerfil(ActionEvent evento) {
        UsuarioDAO usuarioDAO = new UsuarioDAO();

        try {
            if (usuarioDAO.eliminar(usuarioActual)) {
                cerrarSesion(evento);
            }
            utils.mostrarMensaje(mensajePerfil,"Error al eliminar el usuario");
        } catch (SQLException e) {
            utils.mostrarMensaje(mensajePerfil,"No puedes eliminar el usuario ya que tienes Instancias asociadas");
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}
