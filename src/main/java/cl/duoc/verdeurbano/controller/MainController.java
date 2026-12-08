package cl.duoc.verdeurbano.controller;

import cl.duoc.verdeurbano.dao.PersistenciaException;
import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.repository.VerdeUrbanoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class MainController {

    private static final String VISTA_REGISTRO = "/cl/duoc/verdeurbano/registro-view.fxml";
    private static final String HOJA_ESTILOS = "/cl/duoc/verdeurbano/verdeurbano.css";


    @FXML
    private TextField txtBuscar;

    @FXML
    private TableView<OrdenJardineria> tabla;

    @FXML
    private TableColumn<OrdenJardineria, String> colCodigo;

    @FXML
    private TableColumn<OrdenJardineria, String> colTipo;

    @FXML
    private TableColumn<OrdenJardineria, String> colSolicitante;

    @FXML
    private TableColumn<OrdenJardineria, String> colEstado;

    @FXML
    private TableColumn<OrdenJardineria, Number> colValor;

    @FXML
    private Label lblTotal;

    @FXML
    private Label lblEstado;

    private final ObservableList<OrdenJardineria> datos = FXCollections.observableArrayList();
    private FilteredList<OrdenJardineria> filtrados;
    private VerdeUrbanoRepository repository;


    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colSolicitante.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSolicitante().getNombre() + " (" + d.getValue().getSolicitante().getCodigo() + ")"));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado()));
        colValor.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().calcularValor()));
        colValor.setCellFactory(columna -> new TableCell<>() {
            {
                setAlignment(Pos.CENTER_RIGHT);
            }

            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : OrdenJardineria.pesos(item.intValue()));
            }
        });

        filtrados = new FilteredList<>(datos, o -> true);
        SortedList<OrdenJardineria> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            filtrados.setPredicate(orden -> orden.coincideCon(texto));
            actualizarTotales();
        });
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> actualizarTotales());
    }

    public void setRepository(VerdeUrbanoRepository repository) {
        this.repository = repository;
        cargar(true);
    }


    @FXML
    private void onNueva(ActionEvent actionEvent) {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar(ActionEvent actionEvent) {
        OrdenJardineria seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            avisar("Seleccione una solicitud para editar.");
            return;
        }
        if (seleccionada.estaFinalizada()) {
            avisar("La solicitud " + seleccionada.getCodigo() + " está Finalizada: no puede editarse.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onAvanzarEstado(ActionEvent actionEvent) {
        OrdenJardineria seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            avisar("Seleccione una solicitud para avanzar de estado.");
            return;
        }
        try {
            repository.avanzarEstado(seleccionada.getId());
            cargar(false);
            mostrarEstado("La solicitud " + seleccionada.getCodigo() + " avanzó de estado correctamente.", false);
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarEstado("Error: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onEliminar(ActionEvent actionEvent) {OrdenJardineria seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            avisar("Seleccione una solicitud para eliminar.");
            return;
        }
        if (seleccionada.estaFinalizada()) {
            avisar("La solicitud " + seleccionada.getCodigo() + " está Finalizada: no puede eliminarse.");
            return;
        }
        if (!confirmar("¿Eliminar la solicitud " + seleccionada.getCodigo() + "? Esta acción no se puede deshacer.")) {
            mostrarEstado("Eliminación cancelada.", false);
            return;
        }
        try {
            repository.eliminar(seleccionada.getId());
            cargar(false);
            mostrarEstado("Solicitud " + seleccionada.getCodigo() + " eliminada.", false);
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarEstado("Error: " + e.getMessage(), true);
        }

    }

    @FXML
    private void onRecargar(ActionEvent actionEvent) {
        cargar(false);
    }

    //auxiliar
    private void cargar(boolean inicial) {
        try {
            datos.setAll(repository.obtenerOrdenes());
            actualizarTotales();
            if (!inicial) {
                mostrarEstado("Tabla actualizada: " + datos.size() + " solicitud(es).", false);
            }
        } catch (PersistenciaException e) {
            mostrarEstado("Error: " + e.getMessage(), true);
        }
    }

    private void abrirFormulario(OrdenJardineria orden) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(VISTA_REGISTRO));
            Scene escena = new Scene(loader.load());
            escena.getStylesheets().add(getClass().getResource(HOJA_ESTILOS).toExternalForm());
            RegistroController controlador = loader.getController();
            controlador.setRepository(repository);
            controlador.setOrden(orden);

            Stage ventana = new Stage();
            ventana.setTitle(orden == null ? "Nueva solicitud" : "Editar solicitud " + orden.getCodigo());
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setScene(escena);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargar(false);
                mostrarEstado(orden == null ? "Solicitud registrada correctamente."
                        : "Solicitud " + orden.getCodigo() + " actualizada correctamente.", false);
            }
        } catch (IOException | IllegalStateException e) {
            mostrarEstado("Error: no se pudo abrir el formulario (" + e.getMessage() + ").", true);
        }
    }

    private void actualizarTotales() {
        int suma = 0;
        for (OrdenJardineria o : filtrados) {
            suma += o.calcularValor();
        }
        String texto = "Solicitudes mostradas: " + filtrados.size() + "  |  Valor total: " + OrdenJardineria.pesos(suma);
        OrdenJardineria seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            texto += "  |  Seleccionada " + seleccionada.getCodigo() + ": " + OrdenJardineria.pesos(seleccionada.calcularValor());
        }
        lblTotal.setText(texto);
    }

    private void mostrarEstado(String mensaje, boolean error) {
        lblEstado.setText(mensaje);
        lblEstado.getStyleClass().removeAll("estado-ok", "estado-error");
        lblEstado.getStyleClass().add(error ? "estado-error" : "estado-ok");
    }

    private void avisar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION, mensaje, ButtonType.OK);
        alerta.setHeaderText(null);
        aplicarEstilo(alerta);
        alerta.showAndWait();
    }

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.OK, ButtonType.CANCEL);
        alerta.setHeaderText(null);
        aplicarEstilo(alerta);
        return alerta.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }

    private void aplicarEstilo(Alert alerta) {
        alerta.getDialogPane().getStylesheets().add(getClass().getResource(HOJA_ESTILOS).toExternalForm());
    }


}
