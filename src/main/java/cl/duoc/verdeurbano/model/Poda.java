package cl.duoc.verdeurbano.model;

public class Poda extends OrdenJardineria {

    private int cantidadPlantas;
    private String altura;

    public Poda(String codigo, String descripcion, int cantidadVisitas, Solicitante solicitante,
                int cantidadPlantas, String altura) {
        super(codigo, descripcion, cantidadVisitas, solicitante);
        setCantidadPlantas(cantidadPlantas);
        setAltura(altura);
    }

    public Poda(String codigo, String descripcion, int cantidadVisitas, String estado, Solicitante solicitante,
                int cantidadPlantas, String altura) {
        super(codigo, descripcion, cantidadVisitas, estado, solicitante);
        setCantidadPlantas(cantidadPlantas);
        setAltura(altura);
    }

    // Calcula el valor total en CLP: visitas * plantas * tarifa ($50 baja / $150 alta)
    @Override
    public double calcularValor() {
        double tarifaPorPlanta = "alta".equalsIgnoreCase(this.altura) ? 150.0 : 50.0;
        return getCantidadVisitas() * this.cantidadPlantas * tarifaPorPlanta;
    }

    // Entrega el resumen descriptivo del contrato Resumible (C3)
    @Override
    public String obtenerResumen() {
        String nombreSolicitante = getSolicitante().getNombre();
        return String.format(
                "[%s] Poda | Solicitante: %s | Visitas: %d | Plantas: %d | Altura: %s | Estado: %s | Total: $%.0f",
                getCodigo(),
                nombreSolicitante,
                getCantidadVisitas(),
                this.cantidadPlantas,
                this.altura,
                getEstado(),
                calcularValor()
        );
    }

    public int getCantidadPlantas() {
        return cantidadPlantas;
    }

    // Valida que la cantidad de plantas esté entre 1 y 500
    public void setCantidadPlantas(int cantidadPlantas) {
        if (cantidadPlantas < 1 || cantidadPlantas > 500) {
            throw new IllegalArgumentException("La cantidad de plantas para poda debe estar entre 1 y 500.");
        }
        this.cantidadPlantas = cantidadPlantas;
    }

    public String getAltura() {
        return altura;
    }

    // Valida que la altura sea "baja" o "alta"
    public void setAltura(String altura) {
        if (altura == null) {
            throw new IllegalArgumentException("La altura de la poda no puede ser nula.");
        }
        String normalizada = altura.trim().toLowerCase();
        if (!normalizada.equals("baja") && !normalizada.equals("alta")) {
            throw new IllegalArgumentException("La altura de la poda debe ser 'baja' o 'alta'.");
        }
        this.altura = normalizada;
    }
}
