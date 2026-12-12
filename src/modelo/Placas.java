package modelo;

public class Placas implements Cotizable {
    public static final double COSTO_DESGASTE_POR_PLACA = 6000.0;
    public static final double RECARGO_CADA_10_PLACAS = 5000.0;

    private final int cantidad;
    private final double gramosPorPlaca;
    private final boolean cobrarFilamento;
    private final Material material;

    public Placas(int cantidad, double gramosPorPlaca, boolean cobrarFilamento, Material material) {
        this.cantidad = cantidad;
        this.gramosPorPlaca = gramosPorPlaca;
        this.cobrarFilamento = cobrarFilamento;
        this.material = material;
    }

    public int getCantidad() { return cantidad; }
    public double getGramosPorPlaca() { return gramosPorPlaca; }
    public boolean isCobrarFilamento() { return cobrarFilamento; }
    public Material getMaterial() { return material; }
    public double getGramosTotales() { return cantidad * gramosPorPlaca; }
    public double getCostoDesgaste() { return cantidad * COSTO_DESGASTE_POR_PLACA; }

    public double getCostoFilamento() {
        if (!cobrarFilamento || material == null) return 0.0;
        return material.calcularCostoFilamento(getGramosTotales());
    }

    public double getRecargoPorVolumen() {
        return (cantidad / 10) * RECARGO_CADA_10_PLACAS;
    }

    @Override
    public double calcularCosto() {
        return getCostoDesgaste() + getCostoFilamento() + getRecargoPorVolumen();
    }

    @Override
    public String obtenerResumenCotizacion() {
        return String.format("%d placa(s) %s (%.1f g/placa): $%.0f",
                cantidad,
                material != null ? material.getTipoMaterial() : "Sin filamento",
                gramosPorPlaca,
                calcularCosto());
    }
}