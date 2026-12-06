package cl.duoc.verdeurbano.model;

import java.util.List;

public abstract class OrdenJardineria implements Resumible {

    // Estados válidos según reglas y variante
    private static final List<String> ESTADOS_VALIDOS = List.of("Pendiente", "En proceso", "Finalizada");

    private String codigo;
    private String descripcion;
    private int cantidadVisitas;
    private String estado;
    private Solicitante solicitante;

    // Constructor para crear una orden nueva: siempre inicia en "Pendiente"
    public OrdenJardineria(String codigo, String descripcion, int cantidadVisitas, Solicitante solicitante) {
        validarYAsignarCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadVisitas(cantidadVisitas);
        setSolicitante(solicitante);
        this.estado = "Pendiente";
    }

    // Constructor para reconstruir una orden existente desde la base de datos
    public OrdenJardineria(String codigo, String descripcion, int cantidadVisitas, String estado, Solicitante solicitante) {
        validarYAsignarCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadVisitas(cantidadVisitas);
        setSolicitante(solicitante);
        asignarEstadoValidado(estado);
    }

    // Cada subtipo (Poda y Riego) implementa su fórmula de cobro en CLP
    public abstract double calcularValor();

    // Avance secuencial según variante R1: Pendiente -> En proceso -> Finalizada.
    public boolean avanzarEstado() {
        if (esFinalizada()) {
            throw new IllegalStateException("La solicitud ya está Finalizada y no puede cambiar de estado.");
        }
        if ("Pendiente".equals(this.estado)) {
            this.estado = "En proceso";
            return true;
        }
        if ("En proceso".equals(this.estado)) {
            this.estado = "Finalizada";
            return true;
        }
        return false;
    }

    public boolean esFinalizada() {
        return "Finalizada".equals(this.estado);
    }

    // Valida el formato JAR-0001 una sola vez al crear el objeto (C5, C7).
    // No existe setCodigo() público para mantenerlo inmutable tras el registro.
    private void validarYAsignarCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^JAR-\\d{4}$")) {
            throw new IllegalArgumentException("El código de la solicitud debe tener el formato JAR-0001.");
        }
        this.codigo = codigo.trim();
    }

    // Valida y asigna un estado permitido
    void asignarEstadoValidado(String estado) {
        if (estado == null || !ESTADOS_VALIDOS.contains(estado.trim())) {
            throw new IllegalArgumentException("Estado inválido. Debe ser Pendiente, En proceso o Finalizada.");
        }
        this.estado = estado.trim();
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    // Valida que la descripción exista y no esté vacía
    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción de la solicitud no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getCantidadVisitas() {
        return cantidadVisitas;
    }

    // Valida que la cantidad de visitas esté entre 1 y 100
    public void setCantidadVisitas(int cantidadVisitas) {
        if (cantidadVisitas < 1 || cantidadVisitas > 100) {
            throw new IllegalArgumentException("La cantidad de visitas debe estar entre 1 y 100.");
        }
        this.cantidadVisitas = cantidadVisitas;
    }

    public String getEstado() {
        return estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    // Valida que toda solicitud tenga una entidad Solicitante asociada
    public void setSolicitante(Solicitante solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("Debe asociar un solicitante válido a la solicitud.");
        }
        this.solicitante = solicitante;
    }
}
