package cl.duoc.verdeurbano.model;

/** Riego: sistema (goteo o aspersión) y sector (interior o exterior). */
public class Riego extends OrdenJardineria {
    private String sistema;   // "goteo" o "aspersion"
    private String sector;    // "interior" o "exterior"

    public Riego(int id, String codigo, String descripcion, int cantidadVisitas, String estado,
                 Solicitante solicitante, String sistema, String sector) {
        super(id, codigo, descripcion, cantidadVisitas, estado, solicitante);
        String si = normalizar(sistema);
        String se = normalizar(sector);
        if (!si.equals("goteo") && !si.equals("aspersion")) throw new IllegalArgumentException("Debe seleccionar el sistema de riego (goteo o aspersión).");
        if (!se.equals("interior") && !se.equals("exterior")) throw new IllegalArgumentException("Debe seleccionar el sector (interior o exterior).");
        this.sistema = si;
        this.sector = se;
    }

    /** Solicitud nueva: sin ID y en estado Pendiente (C6). */
    public Riego(String codigo, String descripcion, int cantidadVisitas, Solicitante solicitante,
                 String sistema, String sector) {
        this(0, codigo, descripcion, cantidadVisitas, PENDIENTE, solicitante, sistema, sector);
    }

    public String getSistema() { return sistema; }
    public String getSector() { return sector; }

    @Override
    public String getTipo() { return "Riego"; }

    /** visitas x (tarifa del sistema + recargo del sector) */
    @Override
    public int calcularValor() {
        int tarifa = sistema.equals("goteo") ? 2000 : 3500;
        int recargo = sector.equals("exterior") ? 500 : 0;
        return getCantidadVisitas() * (tarifa + recargo);
    }

    @Override
    public String obtenerResumen() {
        return "Riego " + getCodigo() + ": " + getDescripcion() + " | sistema " + sistema + ", sector " + sector
                + " | " + getCantidadVisitas() + " visita(s) | " + getEstado()
                + " | Solicitante: " + getSolicitante().getNombre() + " | " + pesos(calcularValor());
    }
}
