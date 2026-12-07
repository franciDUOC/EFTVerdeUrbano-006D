package cl.duoc.verdeurbano.model;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

/** Clase abstracta (C1): atributos comunes. Poda y Riego redefinen calcularValor() (C2). */
public abstract class OrdenJardineria implements Resumible {
    public static final String PENDIENTE = "Pendiente";
    public static final String EN_PROCESO = "En proceso";
    public static final String FINALIZADA = "Finalizada";
    private static final String[] ESTADOS = {PENDIENTE, EN_PROCESO, FINALIZADA};

    private int id;                   // 0 = aún no guardada
    private final String codigo;      // inmutable (C5)
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Solicitante solicitante;

    protected OrdenJardineria(int id, String codigo, String descripcion, int cantidadVisitas,
                              String estado, Solicitante solicitante) {
        if (id < 0) throw new IllegalArgumentException("ID inválido.");
        if (codigo == null || !codigo.trim().matches("JAR-\\d{4}")) {
            throw new IllegalArgumentException("El código debe tener el formato JAR-0000 (ej.: JAR-0001).");
        }
        if (descripcion == null || descripcion.isBlank()) throw new IllegalArgumentException("La descripción es obligatoria.");
        if (cantidadVisitas < 1 || cantidadVisitas > 100) throw new IllegalArgumentException("La cantidad de visitas debe estar entre 1 y 100.");
        if (solicitante == null) throw new IllegalArgumentException("Debe seleccionar un solicitante existente o registrar uno nuevo.");
        if (indiceEstado(estado) < 0) throw new IllegalArgumentException("Estado inválido: " + estado);
        this.id = id;
        this.codigo = codigo.trim();
        this.descripcion = descripcion.trim();
        this.cantidadVisitas = cantidadVisitas;
        this.estado = estado;
        this.solicitante = solicitante;
    }

    public abstract int calcularValor();
    public abstract String getTipo();

    // ---------- estados (R1) ----------
    private static int indiceEstado(String estado) {
        for (int i = 0; i < ESTADOS.length; i++) {
            if (ESTADOS[i].equals(estado)) return i;
        }
        return -1;
    }

    public boolean estaFinalizada() { return FINALIZADA.equals(estado); }

    /** Estado siguiente, o null si ya está Finalizada. */
    public String estadoSiguiente() {
        int i = indiceEstado(estado);
        return i < ESTADOS.length - 1 ? ESTADOS[i + 1] : null;
    }

    public List<String> estadosPermitidos() {
        List<String> lista = new ArrayList<>();
        lista.add(estado);
        if (estadoSiguiente() != null) lista.add(estadoSiguiente());
        return lista;
    }

    public void avanzarEstado() {
        if (estaFinalizada()) throw new IllegalArgumentException("La solicitud " + codigo + " ya está Finalizada: no puede avanzar.");
        estado = estadoSiguiente();
    }

    /** R1: una Finalizada no se toca y solo se puede avanzar al estado siguiente. */
    public void validarCambioDeEstado(String nuevo) {
        if (estaFinalizada()) {
            throw new IllegalArgumentException("La solicitud " + codigo + " está Finalizada: no puede editarse ni eliminarse.");
        }
        if (!nuevo.equals(estado) && !nuevo.equals(estadoSiguiente())) {
            throw new IllegalArgumentException("Solo se puede avanzar al estado siguiente (" + estadoSiguiente()
                    + "). No se puede pasar de " + estado + " a " + nuevo + ".");
        }
    }

    // ---------- utilidades ----------
    /** Minúsculas y sin tildes: "Aspersión" -> "aspersion". */
    protected static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto.trim().toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    /** 3000 -> $3.000 */
    public static String pesos(int monto) {
        return "$" + String.format("%,d", monto).replace(',', '.');
    }

    public boolean coincideCon(String texto) {
        if (texto == null || texto.isBlank()) return true;
        String t = texto.trim().toLowerCase();
        return codigo.toLowerCase().contains(t) || solicitante.getNombre().toLowerCase().contains(t);
    }

    // ---------- accesores ----------
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public int getCantidadVisitas() { return cantidadVisitas; }
    public String getEstado() { return estado; }
    public Solicitante getSolicitante() { return solicitante; }

    @Override
    public String toString() { return getTipo() + " " + codigo + " - " + solicitante.getNombre(); }
}
