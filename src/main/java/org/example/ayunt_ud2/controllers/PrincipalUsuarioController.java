package org.example.ayunt_ud2.controllers;

import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.ayunt_ud2.model.entity.Usuario;
import org.example.ayunt_ud2.utils.utils;

public class PrincipalUsuarioController {
    @FXML private Label saludo;
    @FXML private Label nombreUsuario;
    @FXML private Label correoUsuario;
    @FXML private Label dniUsuario;
    @FXML private Label tituloSeccion;
    @FXML private Label descripcionSeccion;
    @FXML private VBox panelNueva;
    @FXML private VBox panelInstancias;
    @FXML private VBox panelPerfil;
    @FXML private Button botonNueva;
    @FXML private Button botonInstancias;
    @FXML private Button botonPerfil;
    @FXML private TextField asunto;
    @FXML private TextArea contenido;
    @FXML private ChoiceBox departamento;
    @FXML private Label mensajeInstancia;

    @FXML
    private void revisarInstancia() {
        if (asunto.getText().isBlank()) {
            mostrarErrorInstancia("Escribe el asunto de la solicitud.");
            asunto.requestFocus();
            return;
        }
        if (contenido.getText().isBlank()) {
            mostrarErrorInstancia("Describe el contenido de tu solicitud.");
            contenido.requestFocus();
            return;
        }
        if (departamento.getItems().isEmpty() || departamento.getSelectionModel().isEmpty()) {
            mostrarErrorInstancia("Selecciona el departamento al que deseas dirigir tu solicitud.");
            departamento.requestFocus();
            return;
        }
        ocultarErrorInstancia();
        Alert revision = new Alert(Alert.AlertType.INFORMATION);
        revision.initOwner(asunto.getScene().getWindow());
        revision.setTitle("Revisión de la instancia");
        revision.setHeaderText("Comprueba tu solicitud antes de presentarla");
        TextArea resumen = new TextArea("Solicitante: " + nombreUsuario.getText()
                + "\nDNI / NIE: " + dniUsuario.getText()
                + "\nCorreo: " + correoUsuario.getText()
                + "\n\nAsunto: " + asunto.getText().trim()
                + "\n\nContenido:\n" + contenido.getText().trim()
                + "\n\nDepartamento: " + departamento.getSelectionModel().getSelectedItem()
                + "\n\nEsta revisión no presenta ni guarda la instancia.");
        resumen.setEditable(false);
        resumen.setWrapText(true);
        resumen.setPrefSize(540, 330);
        revision.getDialogPane().setContent(resumen);
        revision.getDialogPane().getStylesheets().add(
                getClass().getResource("/org/example/ayunt_ud2/style.css").toExternalForm());
        revision.showAndWait();
    }

    @FXML
    private void limpiarInstancia() {
        asunto.clear();
        contenido.clear();
        departamento.getSelectionModel().clearSelection();
        ocultarErrorInstancia();
        asunto.requestFocus();
    }

    private void mostrarErrorInstancia(String texto) {
        mensajeInstancia.setText(texto);
        mensajeInstancia.setVisible(true);
        mensajeInstancia.setManaged(true);
    }

    private void ocultarErrorInstancia() {
        mensajeInstancia.setText("");
        mensajeInstancia.setVisible(false);
        mensajeInstancia.setManaged(false);
    }

    @FXML
    private void initialize() {
        abrirInstancias();
    }

    public void mostrarUsuario(Usuario usuario) {
        saludo.setText("Hola, " + usuario.getNombre());
        nombreUsuario.setText(usuario.getNombre());
        correoUsuario.setText(usuario.getEmail());
        dniUsuario.setText(usuario.getDNI());
    }

    @FXML
    private void abrirNueva() {
        mostrarSeccion(panelNueva, botonNueva, "Nueva instancia", "Prepara una solicitud dirigida al Ayuntamiento.");
    }

    @FXML
    private void abrirInstancias() {
        mostrarSeccion(panelInstancias, botonInstancias, "Mis instancias", "Consulta tus solicitudes y su estado de tramitación.");
    }

    @FXML
    private void abrirPerfil() {
        mostrarSeccion(panelPerfil, botonPerfil, "Mi perfil", "Consulta los datos de tu cuenta ciudadana.");
    }

    private void mostrarSeccion(VBox panelActivo, Button botonActivo, String titulo, String descripcion) {
        for (VBox panel : new VBox[]{panelNueva, panelInstancias, panelPerfil}) {
            panel.setVisible(panel == panelActivo);
            panel.setManaged(panel == panelActivo);
        }
        for (Button boton : new Button[]{botonNueva, botonInstancias, botonPerfil}) {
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
