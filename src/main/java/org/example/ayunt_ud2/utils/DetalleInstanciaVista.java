package org.example.ayunt_ud2.utils;

import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import org.example.ayunt_ud2.model.entity.Instancia;

/**
 * Construye los componentes visuales compartidos del detalle de una solicitud.
 */
public final class DetalleInstanciaVista {
    /**
     * Inicializa una instancia de DetalleInstanciaVista.
     */
    private DetalleInstanciaVista() { }

    /**
     * Crea una etiqueta multilínea con la clase CSS indicada.
     * @param texto texto utilizado en la operación
     * @param estilo clase CSS aplicada al texto
     * @return resultado de la operación descrita
     */
    public static Label texto(String texto, String estilo) {
        Label label = new Label(texto);
        label.setWrapText(true);
        label.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        label.getStyleClass().add(estilo);
        return label;
    }

    /**
     * Construye el bloque de consulta con los datos y el contenido de una solicitud.
     * @param instancia solicitud sobre la que se realiza la operación
     * @return resultado de la operación descrita
     */
    public static VBox solicitud(Instancia instancia) {
        TextArea contenido = new TextArea(instancia.getContenido());
        contenido.setEditable(false);
        contenido.setWrapText(true);
        contenido.setPrefRowCount(3);
        contenido.getStyleClass().add("campoAcceso");
        VBox datos = new VBox(12,
                texto("DATOS DE LA SOLICITUD", "textoAyuda"),
                texto(instancia.getAsunto(), "tituloTarjeta"),
                texto("Presentada el " + instancia.getF_Presentada(), "textoTarjeta"),
                texto("Solicitante · " + instancia.getUsuario().getDNI(), "textoTarjeta"),
                new Separator(), texto("Contenido", "etiquetaCampo"), contenido);
        datos.getStyleClass().add("tarjetaUsuario");
        return datos;
    }

    /**
     * Envuelve un bloque de contenido en un panel con desplazamiento vertical.
     * @param contenido contenido utilizado en la operación
     * @return resultado de la operación descrita
     */
    public static ScrollPane desplazamiento(VBox contenido) {
        ScrollPane scroll = new ScrollPane(contenido);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("detalleDesplazamiento");
        return scroll;
    }

    /**
     * Crea una ventana de detalle con el estilo común y los bloques de contenido indicados.
     * @param owner ventana propietaria del diálogo
     * @param instancia solicitud sobre la que se realiza la operación
     * @param secciones bloques de contenido que se muestran en el diálogo
     * @return resultado de la operación descrita
     */
    public static Dialog<ButtonType> dialogo(Window owner, Instancia instancia, VBox... secciones) {
        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.initOwner(owner);
        dialogo.setTitle("Instancia nº " + instancia.getNumero_registro());
        dialogo.getDialogPane().setId("pantalla");
        dialogo.getDialogPane().getStyleClass().add("detalleInstancia");
        dialogo.getDialogPane().getStylesheets().add(
                DetalleInstanciaVista.class.getResource("/org/example/ayunt_ud2/style.css").toExternalForm());
        VBox cuerpo = new VBox(16, secciones);
        ScrollPane scroll = desplazamiento(cuerpo);
        scroll.setPrefViewportHeight(430);
        dialogo.getDialogPane().setContent(scroll);
        dialogo.getDialogPane().setPrefWidth(660);
        dialogo.setResizable(true);
        return dialogo;
    }
}
