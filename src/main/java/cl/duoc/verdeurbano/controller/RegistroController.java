package cl.duoc.verdeurbano.controller;

import cl.duoc.verdeurbano.dao.PersistenciaException;
import cl.duoc.verdeurbano.model.OrdenJardineria;
import cl.duoc.verdeurbano.model.Poda;
import cl.duoc.verdeurbano.model.Riego;
import cl.duoc.verdeurbano.model.Solicitante;
import cl.duoc.verdeurbano.repository.VerdeUrbanoRepository;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegistroController {

    private static final String PODA = "Poda";
    private static final String RIEGO = "Riego";

    @FXML
    private Label lblTitulo;

    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TextField txtCodigo;
    @FXML
    private TextField txtDescripcion;
    @FXML
    private TextField txtVisitas;
    @FXML
    private ComboBox<String> cmbEstado;

    @FXML
    private TextField txtPlantas;
    @FXML
    private ComboBox<String> cmbAltura;
    @FXML
    private ComboBox<String> cmbSistema;
    @FXML
    private ComboBox<String> cmbSector;
    @FXML
    private CheckBox chkSolicitanteNuevo;
    @FXML
    private ComboBox<Solicitante> cmbSolicitante;
    @FXML
    private TextField txtSolCodigo;
    @FXML
    private TextField txtSolNombre;
    @FXML
    private TextField txtSolCorreo;
    @FXML
    private Label lblError;
    @FXML
    private Button btnGuardar;

    private VerdeUrbanoRepository repository;
    private OrdenJardineria orden;
    private boolean guardado = false;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(PODA, RIEGO));
        cmbEstado.setItems(FXCollections.observableArrayList(
                OrdenJardineria.PENDIENTE, OrdenJardineria.EN_PROCESO, OrdenJardineria.FINALIZADA));
        cmbAltura.setItems(FXCollections.observableArrayList("Baja", "Alta"));
        cmbSistema.setItems(FXCollections.observableArrayList("Goteo", "Aspersión"));
        cmbSector.setItems(FXCollections.observableArrayList("Interior", "Exterior"));

        // Solo se habilitan los campos del tipo elegido (RF6)
        cmbTipo.valueProperty().addListener((obs, anterior, tipo) -> actualizarCamposPorTipo(tipo));
        actualizarCamposPorTipo(null);

        // Solicitante existente o nuevo
        chkSolicitanteNuevo.selectedProperty().addListener((obs, anterior, nuevo) -> actualizarSolicitante(nuevo));
        actualizarSolicitante(false);

        lblError.setText("");

    }

    public void setRepository(VerdeUrbanoRepository repository) {
        this.repository = repository;
        try {
            cmbSolicitante.setItems(FXCollections.observableArrayList(repository.obtenerSolicitantes()));
        } catch (PersistenciaException e) {
            lblError.setText("Error: " + e.getMessage());
        }
    }

    public void setOrden(OrdenJardineria orden) {
        this.orden = orden;
        if (orden == null) {
            lblTitulo.setText("Nueva solicitud");
            btnGuardar.setText("Registrar");
            cmbTipo.setValue(PODA);
            cmbEstado.setValue(OrdenJardineria.PENDIENTE);
            cmbEstado.setDisable(true);          // toda solicitud nueva nace Pendiente
            return;
        }

        lblTitulo.setText("Editar solicitud " + orden.getCodigo());
        btnGuardar.setText("Guardar cambios");

        cmbTipo.setValue(orden.getTipo());
        cmbTipo.setDisable(true);                // no se puede cambiar el tipo
        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);              // el código es inmutable
        txtDescripcion.setText(orden.getDescripcion());
        txtVisitas.setText(String.valueOf(orden.getCantidadVisitas()));
        cmbEstado.setItems(FXCollections.observableArrayList(orden.estadosPermitidos()));
        cmbEstado.setValue(orden.getEstado());
        cmbSolicitante.setValue(orden.getSolicitante());

        if (orden instanceof Poda p) {
            txtPlantas.setText(String.valueOf(p.getPlantas()));
            cmbAltura.setValue(mayuscula(p.getAltura()));
        } else if (orden instanceof Riego r) {
            cmbSistema.setValue(r.getSistema().equals("aspersion") ? "Aspersión" : "Goteo");
            cmbSector.setValue(mayuscula(r.getSector()));
        }
    }

    public boolean isGuardado() {
        return guardado;
    }


    @FXML
    private void onCancelar(ActionEvent actionEvent) {
        cerrar();
    }

    @FXML
    private void onGuardar(ActionEvent actionEvent) {
        lblError.setText("");
        try {
            OrdenJardineria resultado = construirOrden();
            if (orden == null) {
                repository.registrar(resultado);
            } else {
                repository.actualizar(resultado);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | PersistenciaException e) {
            // NumberFormatException también cae aquí (es subclase de IllegalArgumentException)
            lblError.setText("Error: " + e.getMessage());
        }
    }


    private OrdenJardineria construirOrden() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) throw new IllegalArgumentException("Debe seleccionar el tipo de solicitud.");
        if (cmbEstado.getValue() == null) throw new IllegalArgumentException("Debe seleccionar el estado.");

        int id = orden == null ? 0 : orden.getId();
        String codigo = txtCodigo.getText();
        String descripcion = txtDescripcion.getText();
        int visitas = entero(txtVisitas, "La cantidad de visitas");
        String estado = cmbEstado.getValue();
        Solicitante solicitante = construirSolicitante();

        if (tipo.equals(PODA)) {
            int plantas = entero(txtPlantas, "La cantidad de plantas");
            return new Poda(id, codigo, descripcion, visitas, estado, solicitante, plantas, cmbAltura.getValue());
        }
        return new Riego(id, codigo, descripcion, visitas, estado, solicitante,
                cmbSistema.getValue(), cmbSector.getValue());
    }

    private Solicitante construirSolicitante() {
        if (chkSolicitanteNuevo.isSelected()) {
            return new Solicitante(txtSolCodigo.getText(), txtSolNombre.getText(), txtSolCorreo.getText());
        }
        return cmbSolicitante.getValue();   // si es null, la solicitud lanza el mensaje correspondiente
    }

    private int entero(TextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero.");
        }
    }

    private void actualizarCamposPorTipo(String tipo) {
        boolean esPoda = PODA.equals(tipo);
        boolean esRiego = RIEGO.equals(tipo);
        txtPlantas.setDisable(!esPoda);
        cmbAltura.setDisable(!esPoda);
        cmbSistema.setDisable(!esRiego);
        cmbSector.setDisable(!esRiego);
        if (!esPoda) {
            txtPlantas.clear();
            cmbAltura.setValue(null);
        }
        if (!esRiego) {
            cmbSistema.setValue(null);
            cmbSector.setValue(null);
        }
    }

    private void actualizarSolicitante(boolean nuevo) {
        cmbSolicitante.setDisable(nuevo);
        txtSolCodigo.setDisable(!nuevo);
        txtSolNombre.setDisable(!nuevo);
        txtSolCorreo.setDisable(!nuevo);
        if (nuevo) {
            cmbSolicitante.setValue(null);
        } else {
            txtSolCodigo.clear();
            txtSolNombre.clear();
            txtSolCorreo.clear();
        }
    }

    private String mayuscula(String texto) {
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }

    private void cerrar() {
        lblError.getScene().getWindow().hide();
    }

}
