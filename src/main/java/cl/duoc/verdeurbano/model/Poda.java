package cl.duoc.verdeurbano.model;

/** Poda: plantas (1-500) y altura (baja o alta). */
public class Poda extends OrdenJardineria {
    private int plantas;
    private String altura;   // "baja" o "alta"

    public Poda(int id, String codigo, String descripcion, int cantidadVisitas, String estado,
                Solicitante solicitante, int plantas, String altura) {
        super(id, codigo, descripcion, cantidadVisitas, estado, solicitante);
        if (plantas < 1 || plantas > 500) throw new IllegalArgumentException("La cantidad de plantas debe estar entre 1 y 500.");
        String a = normalizar(altura);
        if (!a.equals("baja") && !a.equals("alta")) throw new IllegalArgumentException("Debe seleccionar la altura (baja o alta).");
        this.plantas = plantas;
        this.altura = a;
    }

    /** Solicitud nueva: sin ID y en estado Pendiente (C6). */
    public Poda(String codigo, String descripcion, int cantidadVisitas, Solicitante solicitante,
                int plantas, String altura) {
        this(0, codigo, descripcion, cantidadVisitas, PENDIENTE, solicitante, plantas, altura);
    }

    public int getPlantas() { return plantas; }
    public String getAltura() { return altura; }

    @Override
    public String getTipo() { return "Poda"; }

    /** visitas x plantas x tarifa ($50 baja, $150 alta) */
    @Override
    public int calcularValor() {
        int tarifa = altura.equals("alta") ? 150 : 50;
        return getCantidadVisitas() * plantas * tarifa;
    }

    @Override
    public String obtenerResumen() {
        return "Poda " + getCodigo() + ": " + getDescripcion() + " | " + plantas + " plantas, altura " + altura
                + " | " + getCantidadVisitas() + " visita(s) | " + getEstado()
                + " | Solicitante: " + getSolicitante().getNombre() + " | " + pesos(calcularValor());
    }
}

