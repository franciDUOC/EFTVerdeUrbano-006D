package cl.duoc.verdeurbano.model;

public class Solicitante {

    private String codigo;
    private String nombre;
    private String correo;

    public Solicitante(String codigo, String nombre, String correo) {
        setCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    // Valida que el código tenga el formato ENT-0001
    public void setCodigo(String codigo) {
        if (codigo == null || !codigo.trim().matches("^ENT-\\d{4}$")) {
            throw new IllegalArgumentException("El código del solicitante debe tener el formato ENT-0001.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    // Valida que el nombre no esté vacío
    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del solicitante no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    // Valida que el correo tenga formato válido
    public void setCorreo(String correo) {
        if (correo == null || !correo.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Debe ingresar un correo electrónico válido.");
        }
        this.correo = correo.trim();
    }
}
