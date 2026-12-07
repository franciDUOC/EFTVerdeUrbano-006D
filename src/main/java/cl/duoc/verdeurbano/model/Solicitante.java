package cl.duoc.verdeurbano.model;

/** Entidad relacionada (C4): ENT-0001, nombre y correo ficticios. Tiene 0..N solicitudes. */
public class Solicitante {
    private int id;                 // 0 = aún no guardado en la base de datos
    private final String codigo;
    private String nombre;
    private String correo;

    public Solicitante(int id, String codigo, String nombre, String correo) {
        if (id < 0) throw new IllegalArgumentException("ID de solicitante inválido.");
        if (codigo == null || !codigo.trim().matches("ENT-\\d{4}")) {
            throw new IllegalArgumentException("El código del solicitante debe tener el formato ENT-0000 (ej.: ENT-0001).");
        }
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre del solicitante es obligatorio.");
        if (correo == null || correo.isBlank()) throw new IllegalArgumentException("El correo del solicitante es obligatorio.");
        if (!correo.trim().matches("[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+")) {
            throw new IllegalArgumentException("El correo del solicitante no tiene un formato válido (ej.: nombre@dominio.cl).");
        }
        this.id = id;
        this.codigo = codigo.trim();
        this.nombre = nombre.trim();
        this.correo = correo.trim();
    }

    /** Solicitante nuevo (sin ID todavía). */
    public Solicitante(String codigo, String nombre, String correo) {
        this(0, codigo, nombre, correo);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Solicitante otro && codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() { return codigo.hashCode(); }

    @Override
    public String toString() { return codigo + " - " + nombre; }
}

