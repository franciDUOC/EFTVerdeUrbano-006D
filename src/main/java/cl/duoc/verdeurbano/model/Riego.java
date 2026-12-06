package cl.duoc.verdeurbano.model;

public class Riego extends OrdenJardineria {

    private String sistema;
    private String sector;

    public Riego(String codigo, String descripcion, int cantidadVisitas, Solicitante solicitante,
                 String sistema, String sector) {
        super(codigo, descripcion, cantidadVisitas, solicitante);
        setSistema(sistema);
        setSector(sector);
    }

    public Riego(String codigo, String descripcion, int cantidadVisitas, String estado, Solicitante solicitante,
                 String sistema, String sector) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        setSistema(sistema);
        setSector(sector);
    }

    // Calcula el valor total en CLP: visitas * (tarifa sistema + recargo sector)
    @Override
    public double calcularValor() {
        double tarifaSistema = "aspersion".equalsIgnoreCase(this.sistema) ? 3500.0 : 2000.0;
        double recargoSector = "exterior".equalsIgnoreCase(this.sector) ? 500.0 : 0.0;
        return getCantidadVisitas() * (tarifaSistema + recargoSector);
    }

    // Entrega el resumen descriptivo del contrato Resumible
    @Override
    public String obtenerResumen() {
        String nombreSolicitante = getSolicitante().getNombre();
        String sistemaVisible = "aspersion".equals(this.sistema) ? "Aspersión" : "Goteo";
        return String.format(
                "[%s] Riego | Solicitante: %s | Visitas: %d | Sistema: %s | Sector: %s | Estado: %s | Total: $%.0f",
                getCodigo(),
                nombreSolicitante,
                getCantidadVisitas(),
                sistemaVisible,
                this.sector,
                getEstado(),
                calcularValor()
        );
    }

    public String getSistema() {
        return sistema;
    }

    // Valida que el sistema sea "goteo" o "aspersion" (normaliza "aspersión" sin tilde) (C1, C7)
    public void setSistema(String sistema) {
        if (sistema == null) {
            throw new IllegalArgumentException("El sistema de riego no puede ser nulo.");
        }
        String normalizado = sistema.trim().toLowerCase();
        if (normalizado.equals("aspersión")) {
            normalizado = "aspersion";
        }
        if (!normalizado.equals("goteo") && !normalizado.equals("aspersion")) {
            throw new IllegalArgumentException("El sistema de riego debe ser 'goteo' o 'aspersion'.");
        }
        this.sistema = normalizado;
    }

    public String getSector() {
        return sector;
    }

    // Valida que el sector sea "interior" o "exterior"
    public void setSector(String sector) {
        if (sector == null) {
            throw new IllegalArgumentException("El sector del riego no puede ser nulo.");
        }
        String normalizado = sector.trim().toLowerCase();
        if (!normalizado.equals("interior") && !normalizado.equals("exterior")) {
            throw new IllegalArgumentException("El sector del riego debe ser 'interior' o 'exterior'.");
        }
        this.sector = normalizado;
    }
}

