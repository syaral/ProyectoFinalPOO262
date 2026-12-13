package modelo;

public class Placa implements Cotizable {
    public static final double COSTO_DESGASTE_POR_PLACA = 6000.0;

    private final int numeroPlaca;
    private final int minutosImpresion;
    private final double gramos;
    private final boolean cobrarFilamento;
    private final Material material;

    public Placa(int numeroPlaca, int minutosImpresion, double gramos, boolean cobrarFilamento, Material material) {
        this.numeroPlaca = numeroPlaca;
        this.minutosImpresion = minutosImpresion;
        this.gramos = gramos;
        this.cobrarFilamento = cobrarFilamento;
        this.material = material;
    }

    public int getNumeroPlaca() { return numeroPlaca; }
    public int getMinutosImpresion() { return minutosImpresion; }
    public double getGramos() { return gramos; }
    public boolean isCobrarFilamento() { return cobrarFilamento; }
    public Material getMaterial() { return material; }
    public double getCostoDesgaste() { return COSTO_DESGASTE_POR_PLACA; }

    public double getCostoFilamento() {
        if (!cobrarFilamento || material == null) return 0.0;
        return material.calcularCostoFilamento(gramos);
    }

    @Override
    public double calcularCosto() {
        return getCostoDesgaste() + getCostoFilamento();
    }

    @Override
    public String obtenerResumenCotizacion() {
        String matNombre = (cobrarFilamento && material != null) ? material.getNombre() : "Sin filamento";
        return String.format("Placa #%d (%s, %d min, %.1f g): $%.0f",
                numeroPlaca, matNombre, minutosImpresion, gramos, calcularCosto());
    }
}