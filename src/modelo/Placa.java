package modelo;

// INTERFAZ PROPIA: implementa Cotizable para garantizar que cada Placa sepa calcular su costo
// y entregar un resumen formateado.
public class Placa implements Cotizable {

    // Constante del negocio: cada placa tiene un desgaste fijo de $6.000
    public static final double COSTO_DESGASTE_POR_PLACA = 6000.0;

    // Atributos privados (encapsulamiento): cada placa tiene su número, tiempo, gramos y opción de filamento
    private final int numeroPlaca;
    private final int minutosImpresion;
    private final double gramos;
    private final boolean cobrarFilamento;

    // COMPOSICIÓN: una Placa "tiene un" objeto Material (PLA, PETG o TPU)
    private final Material material;

    // Constructor: inicializa los datos individuales de esta placa
    public Placa(int numeroPlaca, int minutosImpresion, double gramos, boolean cobrarFilamento, Material material) {
        this.numeroPlaca = numeroPlaca;
        this.minutosImpresion = minutosImpresion;
        this.gramos = gramos;
        this.cobrarFilamento = cobrarFilamento;
        this.material = material;
    }

    // Getters de solo lectura
    public int getNumeroPlaca() { return numeroPlaca; }
    public int getMinutosImpresion() { return minutosImpresion; }
    public double getGramos() { return gramos; }
    public boolean isCobrarFilamento() { return cobrarFilamento; }
    public Material getMaterial() { return material; }

    // Devuelve el costo fijo de desgaste de esta placa ($6.000)
    public double getCostoDesgaste() { return COSTO_DESGASTE_POR_PLACA; }

    // POLIMORFISMO: si se cobra filamento, delega el cálculo al objeto Material
    // sin usar "if" para preguntar si es PLA, PETG o TPU; cada subclase aplica su tarifa.
    public double getCostoFilamento() {
        if (!cobrarFilamento || material == null) return 0.0;
        return material.calcularCostoFilamento(gramos);
    }

    // Método de Cotizable: costo total de esta placa individual (desgaste + filamento)
    @Override
    public double calcularCosto() {
        return getCostoDesgaste() + getCostoFilamento();
    }

    // Método de Cotizable: resumen legible con el número de placa, material, tiempo, peso y costo
    @Override
    public String obtenerResumenCotizacion() {
        String matNombre = (cobrarFilamento && material != null) ? material.getNombre() : "Sin filamento";
        return String.format("Placa #%d (%s, %d min, %.1f g): $%.0f",
                numeroPlaca, matNombre, minutosImpresion, gramos, calcularCosto());
    }
}
