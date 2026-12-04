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
import org.example.ayunt_ud2.model.entity.Departamento;
import org.example.ayunt_ud2.model.entity.Gestiona;
import org.example.ayunt_ud2.model.entity.Instancia;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.utils.utils;

// Controlador de la pantalla principal del usuario ciudadano.
public class PrincipalUsuarioController {

    // Campos Usados
    @FXML private Label saludo;
    @FXML private TextField campoNombrePerfil;
    @FXML private TextField campoCorreoPerfil;
    @FXML private Label dniUsuario;
    @FXML private Label tituloSeccion;
    @FXML private Label descripcionSeccion;
    @FXML private Label mensajeInstancia;
    @FXML private Label mensajePerfil;

    // Paneles que se muestran al elegir una sección del menú.
    @FXML private VBox panelNueva;
    @FXML private VBox panelInstancias;
    @FXML private VBox panelPerfil;

    // Contenedor de las casillas de departamentos.
    @FXML private VBox departamentosContainer;

    // Botones del menú.
    @FXML private Button botonNueva;
    @FXML private Button botonInstancias;
    @FXML private Button botonPerfil;

    // Campos del formulario para crear una instancia.
    @FXML private TextField asunto;
    @FXML private TextArea contenido;

    // Tabla de instancias y sus columnas.
    @FXML private TableView<Instancia> tablaInstancias;
    @FXML private TableColumn<Gestiona, Integer> columnaNumeroRegistro;
    @FXML private TableColumn<Gestiona, LocalDate> columnaFecha;
    @FXML private TableColumn<Gestiona, String> columnaAsunto;


    // Desplegable que filtra las instancias por un departamento.
    @FXML private ComboBox<Departamento> filtroDepartamento;

    // Usuario recibido desde la pantalla de inicio de sesión.
    private Usuario usuarioActual;

    // Método que JavaFX ejecuta al cargar el FXML.
    @FXML
    private void initialize() throws SQLException {
        configurarTabla();
        cargarDepartamentos();
        abrirInstancias();
    }

    //TODO Mostrar numero de solicitudes realizadas
    // Recibe y guarda el usuario que ha iniciado sesión.
    public void mostrarUsuario(Usuario usuario) {
        if (usuario == null) {
            return;
        }

        usuarioActual = usuario;

        // Rellena el saludo y los datos del perfil.
        saludo.setText("Bienvenido, " + usuario.getNombre());
        campoNombrePerfil.setText(usuario.getNombre());
        campoCorreoPerfil.setText(usuario.getEmail());
        dniUsuario.setText(usuario.getDNI());

        // Carga las instancias de este usuario.
        cargarInstanciasUsuario();
    }

    // Muestra un panel y actualiza el título y la descripción de la sección.
    private void mostrarSeccion(VBox panelActivo, Button botonActivo, String titulo, String descripcion) {
        VBox[] paneles = {panelNueva, panelInstancias, panelPerfil};

        // Hace visible únicamente el panel elegido.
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

        // Quita el estilo activo de todos los botones.
        for (Button boton : botones) {
            boton.getStyleClass().remove("opcionActiva");
        }

        // Marca como activo el botón de la sección actual.
        botonActivo.getStyleClass().add("opcionActiva");

        tituloSeccion.setText(titulo);
        descripcionSeccion.setText(descripcion);
    }

    // Indica qué propiedad del objeto Instancia muestra cada columna.
    private void configurarTabla() {
        // Para cada instancia de la tabla, toma su número de registro y lo muestra en la columnaNumeroRegistro.
        columnaNumeroRegistro.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(
                        fila.getValue().getInstancia().getNumero_registro()
                )
        );

        // Para cada instancia de la tabla, toma su fecha y lo muestra en la columnafecha.
        columnaFecha.setCellValueFactory(fila ->
                new ReadOnlyObjectWrapper<>(fila.getValue().getInstancia().getF_Presentada()
                )
        );

        // Para cada instancia, toma su asunto y lo muestra en la columnaAsunto.
        columnaAsunto.setCellValueFactory(fila ->
                new ReadOnlyStringWrapper(fila.getValue().getInstancia().getAsunto()
                )
        );

        // Activar el metodoDetalleInstacia cuando pulsemos una instancia
        tablaInstancias.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionada) -> {
                    if (seleccionada != null) {
                        mostrarDetalleInstancia(seleccionada);
                    }
                });
    }

    // Devuelve una lista con los departamentos cuyas casillas están marcadas.
    private List<Departamento> obtenerDepartamentosSeleccionados() {
        List<Departamento> seleccionados = new ArrayList<>();

        for (Node nodo : departamentosContainer.getChildren()) {
            if (nodo instanceof CheckBox casilla && casilla.isSelected()) {
                seleccionados.add((Departamento) casilla.getUserData());
            }
        }

        return seleccionados;
    }

    // Carga las instancias del usuario, aplicando el filtro si se ha elegido uno.
    private void cargarInstanciasUsuario() {

        try {
            InstanciaDAO instanciaDAO = new InstanciaDAO();
            Departamento departamentoSeleccioando = filtroDepartamento.getValue();

            List<Instancia> instancias;

            if (departamentoSeleccioando == null) {
                // Sin departamento seleccionado, muestra todas las instancias.
                instancias = instanciaDAO.getPorDniUsuario(usuarioActual);
            } else {
                // Con departamento seleccionado, muestra solo las relacionadas.
                instancias = instanciaDAO.getPorDniUsuarioYDepartamento(usuarioActual, departamentoSeleccioando);
            }

            tablaInstancias.getItems().setAll(instancias);

        } catch (SQLException e) {
            e.printStackTrace();
            utils.mostrarMensaje(mensajeInstancia, "No se pudieron cargar tus instancias.");
        }
    }

    // Quita el filtro y vuelve a mostrar todas las instancias del usuario.
    @FXML
    private void mostrarTodasInstancias() {
        filtroDepartamento.getSelectionModel().clearSelection();
        cargarInstanciasUsuario();
    }

    // Valida los datos y guarda una instancia dirigida a los departamentos marcados.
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

            // Construye la instancia asociándola al usuario conectado.
            Instancia instanciaNueva = new Instancia(LocalDate.now(), asuntoIntroducido, contenidoIntroducido, usuarioActual);

            // Guarda la instancia y obtiene su número de registro.
            if (!instanciaDAO.save(instanciaNueva)) {
                utils.mostrarMensaje(mensajeInstancia, "No se pudo guardar la instancia.");
                return;
            }


            try {
                boolean asignados = gestionaDAO.asignarDepartamentos(instanciaNueva, departamentosSeleccionados);

                if (!asignados) {
                    utils.mostrarMensaje(mensajeInstancia, "No se ha podido enviat la instancia al departamento");
                    System.out.println ("La instancia se guardó, pero faltan asignaciones. Registro: ");
                    return;
                }

                utils.mostrarMensaje(mensajeInstancia, "Instancia registrada correctamente.");

                asunto.clear();
                contenido.clear();
                limpiarDepartamentosSeleccionados();

                // Abre la sección de instancias y actualiza la tabla.
                abrirInstancias();

            } catch (SQLException e) {
                e.printStackTrace();
                utils.mostrarMensaje(mensajeInstancia, "No se ha podido guardar la instancia");
                System.out.println("Error al guardar o cargar los datos.");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        utils.mostrarMensaje(mensajeInstancia, "Instancia registrada correctamente.");
        asunto.clear();
        contenido.clear();
        limpiarDepartamentosSeleccionados();
        abrirInstancias();
    }

    // Comprueba que los campos obligatorios estén completos y que no se repita el asunto.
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

    // Desmarca todas las casillas de departamentos.
    private void limpiarDepartamentosSeleccionados() {
        for (Node nodo : departamentosContainer.getChildren()) {
            if (nodo instanceof CheckBox casilla) {
                casilla.setSelected(false);
            }
        }
    }

    // Muestra el formulario para crear una instancia.
    @FXML
    private void abrirNueva() {
        mostrarSeccion(
                panelNueva,
                botonNueva,
                "Nueva instancia",
                "Prepara una solicitud dirigida al Ayuntamiento."
        );
    }

    // Muestra la tabla de instancias y vuelve a cargar sus datos.
    @FXML
    private void abrirInstancias() {
        mostrarSeccion(
                panelInstancias,
                botonInstancias,
                "Mis instancias",
                "Consulta tus solicitudes."
        );

        cargarInstanciasUsuario();
    }

    // Muestra el perfil del usuario.
    @FXML
    private void abrirPerfil() {
        mostrarSeccion(
                panelPerfil,
                botonPerfil,
                "Mi perfil",
                "Consulta los datos de tu cuenta ciudadana."
        );
    }


    // Cierra la sesión y vuelve a la pantalla de inicio.
    @FXML
    private void cerrarSesion(ActionEvent evento) throws IOException {
        utils.abrirVista(evento, "inicio.fxml");
    }

    // Valida y guarda los cambios del perfil.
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

    // Carga los departamentos y crea una casilla para cada uno.
    private void cargarDepartamentos() throws SQLException {
        DepartamentoDAO departamentoDAO = new DepartamentoDAO();
        List<Departamento> departamentos = departamentoDAO.getAll();

        departamentosContainer.getChildren().clear();

        for (Departamento departamento : departamentos) {
            CheckBox casilla = new CheckBox(departamento.getNombre());
            casilla.setUserData(departamento);
            departamentosContainer.getChildren().add(casilla);
        }

        // Añade los departamentos al desplegable de filtro.
        filtroDepartamento.getItems().setAll(departamentos);

        // Hace que el desplegable muestre el nombre del departamento.
        filtroDepartamento.setConverter(new StringConverter<>() {
            @Override
            public String toString(Departamento departamento) {
                return departamento == null ? "" : departamento.getNombre();
            }

            @Override
            public Departamento fromString(String texto) {
                return null;
            }
        });

        // Al elegir un departamento, vuelve a cargar la tabla con ese filtro.
        filtroDepartamento.setOnAction(event -> cargarInstanciasUsuario());
    }


    //TODO Completar metodo
    // Recibe la fila seleccionada de la tabla.
    private void mostrarDetalleInstancia(Instancia instancia) throws SQLException {

        GestionaDAO gestionaDAO = new GestionaDAO();

        List<Gestiona> gestiones = gestionaDAO.getPorNumeroRegistro(instancia);

        // Obtiene la instancia relacionada con esta gestión.
        Instancia instancia = gestiona.ge();

        // Obtiene la observación registrada por el departamento.
        String observacion = gestiona.getObservacion();

        // Si no hay observación, muestra un texto alternativo.
        if (observacion == null || observacion.isBlank()) {
            observacion = "Sin observaciones";
        }

        // Obtiene el nombre del departamento.
        // Si no hay departamento asociado, muestra "No disponible".
        String nombreDepartamento = gestiona.getDepartamento().getNombre();

        // Prepara el texto que aparecerá en la alerta.
        String detalles =
                "Número de registro: " + instancia.getNumero_registro() + "\n" +
                        "Asunto: " + instancia.getAsunto() + "\n" +
                        "Fecha: " + instancia.getF_Presentada() + "\n" +
                        "Contenido: " + instancia.getContenido() + "\n" +
                        "Departamento: " + nombreDepartamento + "\n" +
                        "Estado: " + gestiones.getEstado() + "\n" +
                        "Observación: " + observacion;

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

        // Crea una alerta informativa.
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);

        // Define el título de la ventana.
        alerta.setTitle("Detalle de la instancia");

        // Define el encabezado de la ventana con el número de registro.
        alerta.setHeaderText(
                "Instancia " + instancia.getNumero_registro()
        );

        // Añade los datos preparados al cuerpo de la alerta.
        alerta.setContentText(detalles);

        // Muestra la alerta y espera a que el usuario la cierre.
        alerta.showAndWait();
    }


}