package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.ayunt_ud2.model.DAO.GestionaDAO;
import org.example.ayunt_ud2.model.DAO.DepartamentoDAO;
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.model.entity.Estado;
import org.example.ayunt_ud2.model.entity.Gestiona;
import org.example.ayunt_ud2.utils.utils;
import org.example.ayunt_ud2.utils.DetalleInstanciaVista;

/**
 * Controla los eventos y la presentación de la vista PrincipalDepartamento.
 */
public class PrincipalDepartamentoController {
    @FXML private HBox cabecera;
    @FXML private Button botonDetalle;
    @FXML private BorderPane pantalla;
    @FXML
    private Label nSolicitudesRealizadas;
    @FXML
    private Label saludo;
    @FXML
    private Label tituloSeccion;
    @FXML
    private Label descripcionSeccion;
    @FXML
    private TextField nombreDepartamento;
    @FXML
    private PasswordField nuevaContrasenaDepartamento;
    @FXML
    private PasswordField repetirContrasenaDepartamento;
    @FXML
    private Label mensajeDepartamento;
    @FXML
    private Label idDepartamento;
    @FXML
    private VBox panelInstancias;
    @FXML
    private VBox panelDepartamento;
    @FXML
    private Button botonInstancias;
    @FXML
    private Button botonDepartamento;
    @FXML
    private TableView<Gestiona> tablaInstancias;

    @FXML
    private TextField filtroUsuario;
    @FXML
    private ComboBox<String> filtroEstado;
    @FXML
    private DatePicker filtroFecha;
    @FXML
    private TableColumn<Gestiona, Integer> columnaRegistro;
    @FXML
    private TableColumn<Gestiona, LocalDate> columnaFecha;
    @FXML
    private TableColumn<Gestiona, String> columnaAsunto;
    @FXML
    private TableColumn<Gestiona, String> columnaEstado;
    @FXML
    private TableColumn<Gestiona, String> columnaUsuario;

    private Departamento departamentoActual;
    private final ObservableList<Gestiona> instanciasDepartamento = FXCollections.observableArrayList();
    private final FilteredList<Gestiona> instanciasFiltradas = new FilteredList<>(instanciasDepartamento);
    private boolean errorCargaInstancias;

    /**
     * Configura los controles y los datos iniciales de la vista tras cargar el FXML.
     */
    @FXML
    private void initialize() {
        tablaInstancias.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        SortedList<Gestiona> instanciasOrdenadas = new SortedList<>(instanciasFiltradas);
        instanciasOrdenadas.comparatorProperty().bind(tablaInstancias.comparatorProperty());
        tablaInstancias.setItems(instanciasOrdenadas);
        filtroEstado.getItems().add("Todos");
        for (Estado estado : Estado.values()) {
            filtroEstado.getItems().add(estado.name());
        }
        filtroEstado.setValue("Todos");
        filtroEstado.valueProperty().addListener((observable, anterior, estado) -> aplicarFiltros());
        filtroUsuario.textProperty().addListener((observable, anterior, texto) -> aplicarFiltros());
        filtroFecha.valueProperty().addListener((observable, anterior, fecha) -> aplicarFiltros());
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
        nSolicitudesRealizadas.setText("Solicitudes asignadas: 0");
        abrirInstancias();
    }

    /**
     * Abre el detalle de la solicitud seleccionada, si existe.
     */
    @FXML
    private void abrirDetalleSeleccionado() {
        Gestiona seleccionada = tablaInstancias.getSelectionModel().getSelectedItem();
        if (seleccionada != null) mostrarDetalle(seleccionada);
    }

    /**
     * Muestra los datos de la solicitud y permite editar su estado y observación.
     * @param gestion asignación con el estado, la observación y la fecha que se guardarán
     */
    private void mostrarDetalle(Gestiona gestion) {
        var instancia = gestion.getInstancia();
        ComboBox<Estado> estado = new ComboBox<>();
        estado.getItems().setAll(Estado.values());
        if (gestion.getEstado() != null) {
            estado.setValue(Estado.valueOf(gestion.getEstado()));
        }
        TextArea observacion = new TextArea(gestion.getObservacion());
        observacion.setWrapText(true);
        observacion.setPrefRowCount(3);
        observacion.setPromptText("Escribe una observación (máximo 255 caracteres)");
        Label error = new Label();
        error.setWrapText(true);
        error.getStyleClass().add("mensajeAcceso");
        error.setVisible(false);
        error.setManaged(false);
        error.textProperty().addListener((observable, anterior, mensaje) -> {
            error.setVisible(mensaje != null && !mensaje.isBlank());
            error.setManaged(error.isVisible());
        });
        Label tituloGestion = new Label("Gestión de la instancia");
        tituloGestion.getStyleClass().add("tituloTarjeta");
        Label etiquetaEstado = new Label("Estado");
        Label etiquetaObservacion = new Label("Observación");
        etiquetaEstado.getStyleClass().add("etiquetaCampo");
        etiquetaObservacion.getStyleClass().add("etiquetaCampo");
        estado.getStyleClass().add("campoAcceso");
        estado.setMaxWidth(Double.MAX_VALUE);
        observacion.getStyleClass().add("campoAcceso");
        VBox gestionFormulario = new VBox(10, tituloGestion, etiquetaEstado, estado,
                etiquetaObservacion, observacion, error);
        gestionFormulario.getStyleClass().add("tarjetaUsuario");
        gestionFormulario.getStyleClass().setAll("tarjetaUsuario");
        gestionFormulario.getChildren().add(DetalleInstanciaVista.texto("Fecha de aprobación: "
                + (gestion.getFechaAprobacion() == null ? "Sin aprobar" : gestion.getFechaAprobacion()), "textoAyuda"));
        Dialog<ButtonType> ventana = DetalleInstanciaVista.dialogo(tablaInstancias.getScene().getWindow(), instancia,
                DetalleInstanciaVista.solicitud(instancia),
                gestionFormulario);
        ButtonType guardar = new ButtonType("Guardar cambios", ButtonBar.ButtonData.OK_DONE);
        ventana.getDialogPane().getButtonTypes().setAll(guardar, ButtonType.CANCEL);
        ventana.getDialogPane().lookupButton(guardar).setId("sesion");
        Button cancelar = (Button) ventana.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelar.setText("Cancelar");
        cancelar.getStyleClass().add("botonSecundario");
        ventana.getDialogPane().lookupButton(guardar).addEventFilter(ActionEvent.ACTION, evento -> {
            evento.consume();
            if (estado.getValue() == null) {
                error.setText("Selecciona un estado.");
                return;
            }
            String texto = observacion.getText() == null ? "" : observacion.getText().trim();
            if (texto.length() > 255) {
                error.setText("La observación no puede superar los 255 caracteres.");
                return;
            }
            if (departamentoActual == null
                    || gestion.getDepartamento().getId() != departamentoActual.getId()) {
                error.setText("La instancia no pertenece al departamento actual.");
                return;
            }
            LocalDate fecha = estado.getValue() == Estado.APROBADO
                    ? (gestion.getFechaAprobacion() == null ? LocalDate.now() : gestion.getFechaAprobacion())
                    : null;
            Gestiona cambios = new Gestiona(instancia, departamentoActual,
                    estado.getValue().name(), texto, fecha);
            try {
                if (!new GestionaDAO().actualizarEstado(cambios)) {
                    error.setText("No se pudo guardar: la asignación ya no existe.");
                    return;
                }
                gestion.setEstado(cambios.getEstado());
                gestion.setObservacion(texto);
                gestion.setFechaAprobacion(fecha);
                aplicarFiltros();
                tablaInstancias.refresh();
                ventana.close();
            } catch (SQLException e) {
                error.setText("No se pudieron guardar los cambios. Vuelve a intentarlo.");
                e.printStackTrace();
            }
        });
        ventana.setResizable(true);
        ventana.showAndWait();
    }

    /**
     * Establece el departamento autenticado y carga sus datos y solicitudes.
     * @param departamento departamento al que se aplica la operación
     */
    public void mostrarDepartamento(Departamento departamento) {
        if (departamento == null) {
            return;
        }
        departamentoActual = departamento;
        saludo.setText("Bienvenido, " + departamento.getNombre());
        nombreDepartamento.setText(departamento.getNombre());
        idDepartamento.setText(String.valueOf(departamento.getId()));
        cargarInstanciasDepartamento();
        mostrarEstadisticas();
    }

    /**
     * Carga las solicitudes asignadas al departamento autenticado y aplica los filtros actuales.
     */
    private void cargarInstanciasDepartamento() {
        instanciasDepartamento.clear();
        errorCargaInstancias = false;
        if (departamentoActual == null) {
            aplicarFiltros();
            return;
        }
        Departamento departamento = departamentoActual;
        tablaInstancias.setPlaceholder(new Label("Cargando instancias…"));
        try {
            instanciasDepartamento.setAll(new GestionaDAO().getPorDepartamento(departamento));
            aplicarFiltros();
        } catch (SQLException e) {
            e.printStackTrace();
            errorCargaInstancias = true;
            aplicarFiltros();
        }
    }

    /**
     * Filtra las solicitudes del departamento combinando DNI, estado y fecha de presentación.
     */
    private void aplicarFiltros() {
        String dni = filtroUsuario.getText().trim().toLowerCase(Locale.ROOT);
        String estado = filtroEstado.getValue();
        LocalDate fecha = filtroFecha.getValue();
        boolean todosEstados = estado == null || "Todos".equals(estado);
        instanciasFiltradas.setPredicate(gestion -> (dni.isEmpty()
                || gestion.getInstancia().getUsuario().getDNI().toLowerCase(Locale.ROOT).contains(dni))
                && (todosEstados || estado.equals(gestion.getEstado()))
                && (fecha == null || fecha.equals(gestion.getInstancia().getF_Presentada())));
        tablaInstancias.setPlaceholder(new Label(errorCargaInstancias
                ? "No se pudieron cargar las instancias. Vuelve a pulsar Instancias recibidas."
                : dni.isEmpty() && todosEstados && fecha == null ? "No hay instancias asignadas."
                : "No hay instancias que coincidan con los filtros."));
        mostrarEstadisticas();
    }

    /**
     * Restablece los filtros de solicitudes y devuelve el foco al DNI.
     */
    @FXML
    private void limpiarFiltros() {
        filtroUsuario.clear();
        filtroEstado.setValue("Todos");
        filtroFecha.setValue(null);
        filtroUsuario.requestFocus();
    }

    /**
     * Muestra el panel elegido y actualiza la navegación y los encabezados de la sección.
     * @param panelActivo panel que debe quedar visible
     * @param botonActivo botón de navegación que se resalta
     * @param titulo titulo utilizado en la operación
     * @param descripcion descripcion utilizado en la operación
     */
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

    /**
     * Muestra el listado de solicitudes y actualiza sus datos.
     */
    @FXML
    private void abrirInstancias() {
        mostrarSeccion(panelInstancias, botonInstancias, "Instancias recibidas",
                "Consulta las solicitudes asignadas a tu departamento.");
        cargarInstanciasDepartamento();
    }

    /**
     * Muestra el área de departamentos o la sección de datos del departamento actual.
     */
    @FXML
    private void abrirDepartamento() {
        mostrarSeccion(panelDepartamento, botonDepartamento, "Mi departamento",
                "Consulta y actualiza los datos de tu departamento.");
        if (departamentoActual != null) {
            nombreDepartamento.setText(departamentoActual.getNombre());
        }
        nuevaContrasenaDepartamento.clear();
        repetirContrasenaDepartamento.clear();
        mensajeDepartamento.setText("");
    }

    /**
     * Valida y guarda los datos del departamento con una contraseña nueva obligatoria.
     */
    @FXML
    private void actualizarDepartamento() {
        if (departamentoActual == null) {
            utils.mostrarMensaje(mensajeDepartamento, "No se ha identificado al departamento.");
            return;
        }
        String nombre = nombreDepartamento.getText().trim();
        String contrasena = nuevaContrasenaDepartamento.getText();
        if (nombre.isEmpty() || nombre.length() > 100) {
            utils.mostrarMensaje(mensajeDepartamento, "Introduce un nombre de entre 1 y 100 caracteres.");
            nombreDepartamento.requestFocus();
            return;
        }
        if (contrasena.isBlank() || repetirContrasenaDepartamento.getText().isBlank()) {
            utils.mostrarMensaje(mensajeDepartamento, "Introduce la nueva contraseña y su confirmación.");
            nuevaContrasenaDepartamento.requestFocus();
            return;
        }
        if (!contrasena.equals(repetirContrasenaDepartamento.getText())) {
            utils.mostrarMensaje(mensajeDepartamento, "Las contraseñas no coinciden.");
            return;
        }
        if (!contrasena.matches("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")) {
            utils.mostrarMensaje(mensajeDepartamento,
                    "La contraseña debe tener al menos 8 caracteres, una mayúscula y un número.");
            nuevaContrasenaDepartamento.requestFocus();
            return;
        }
        Departamento cambios = new Departamento(departamentoActual.getId(), nombre, contrasena);
        try {
            DepartamentoDAO dao = new DepartamentoDAO();
            if (dao.coincideContrasena(cambios.getId(), contrasena)) {
                utils.mostrarMensaje(mensajeDepartamento, "La nueva contraseña debe ser distinta de la actual.");
                return;
            }
            if (!dao.update(cambios)) {
                utils.mostrarMensaje(mensajeDepartamento, "No se pudo actualizar el departamento.");
                return;
            }
            departamentoActual.setNombre(nombre);
            saludo.setText("Bienvenido, " + nombre);
            nuevaContrasenaDepartamento.clear();
            repetirContrasenaDepartamento.clear();
            utils.mostrarMensaje(mensajeDepartamento, "Departamento actualizado correctamente.");
        } catch (SQLException e) {
            utils.mostrarMensaje(mensajeDepartamento, (e.getErrorCode() == 1062 || "23505".equals(e.getSQLState()))
                    ? "Ya existe un departamento con ese nombre."
                    : "No se pudo actualizar el departamento. Vuelve a intentarlo.");
        }
    }

    /**
     * Elimina el departamento si todas sus asignaciones están aprobadas o no tiene ninguna.
     */
    @FXML
    private void eliminarDepartamento() {
        if (departamentoActual == null) {
            utils.mostrarMensaje(mensajeDepartamento, "No se ha identificado al departamento.");
            return;
        }
        ButtonType eliminar = new ButtonType("Eliminar departamento", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "Solo se puede eliminar si no tiene instancias o todas sus asignaciones están APROBADAS. "
                        + "Se borrarán sus asignaciones aprobadas y se conservarán las instancias. "
                        + "Esta acción no se puede deshacer y se cerrará la sesión.", eliminar, cancelar);
        confirmacion.initOwner(panelDepartamento.getScene().getWindow());
        confirmacion.setTitle("Eliminar departamento");
        confirmacion.setHeaderText("¿Eliminar el departamento «" + departamentoActual.getNombre() + "»?");
        confirmacion.getDialogPane().setId("pantalla");
        confirmacion.getDialogPane().getStylesheets().add(
                getClass().getResource("/org/example/ayunt_ud2/style.css").toExternalForm());
        confirmacion.getDialogPane().lookupButton(eliminar).getStyleClass().add("botonEliminar");
        Button botonCancelar = (Button) confirmacion.getDialogPane().lookupButton(cancelar);
        botonCancelar.getStyleClass().add("botonSecundario");
        ((Button) confirmacion.getDialogPane().lookupButton(eliminar)).setDefaultButton(false);
        botonCancelar.setDefaultButton(true);
        if (confirmacion.showAndWait().orElse(cancelar) != eliminar) {
            return;
        }
        Parent inicio;
        try {
            inicio = FXMLLoader.load(getClass().getResource("/org/example/ayunt_ud2/inicio.fxml"));
        } catch (IOException e) {
            utils.mostrarMensaje(mensajeDepartamento, "No se pudo preparar la pantalla de inicio. No se ha eliminado el departamento.");
            return;
        }
        int id = departamentoActual.getId();
        try {
            if (!new DepartamentoDAO().delete(id)) {
                utils.mostrarMensaje(mensajeDepartamento, "No se puede eliminar: tiene alguna instancia sin aprobar o el departamento ya no existe.");
                return;
            }
            panelDepartamento.getScene().setRoot(inicio);
            departamentoActual = null;
            instanciasDepartamento.clear();
            limpiarFiltros();
            nuevaContrasenaDepartamento.clear();
            repetirContrasenaDepartamento.clear();
        } catch (SQLException e) {
            utils.mostrarMensaje(mensajeDepartamento, e.getSQLState() != null && e.getSQLState().startsWith("23")
                    ? "No se puede eliminar: existen asignaciones que impiden el borrado. Actualiza el listado e inténtalo de nuevo."
                    : "No se pudo eliminar el departamento. Vuelve a intentarlo.");
        }
    }

    /**
     * Regresa al inicio y descarta los datos de la sesión actual.
     * @param evento evento que origina la acción
     * @throws IOException si no se puede cargar el recurso de la vista
     */
    @FXML
    private void cerrarSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicio.fxml");
        departamentoActual = null;
        instanciasDepartamento.clear();
        filtroUsuario.clear();
        filtroEstado.setValue("Todos");
        filtroFecha.setValue(null);
    }

    /**
     * Actualiza el recuento de solicitudes totales y visibles con los filtros actuales.
     */
    private void mostrarEstadisticas() {
        nSolicitudesRealizadas.setText(filtroUsuario.getText().isBlank()
                && (filtroEstado.getValue() == null || "Todos".equals(filtroEstado.getValue()))
                && filtroFecha.getValue() == null
                ? "Solicitudes asignadas: " + instanciasDepartamento.size()
                : "Mostrando " + instanciasFiltradas.size() + " de " + instanciasDepartamento.size());
    }
}
