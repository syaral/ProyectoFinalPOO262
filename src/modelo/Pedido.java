package modelo;

public class Pedido implements Cotizable {
    public static final double TARIFA_MANO_OBRA_HORA = 3000.0;

    private final String id;
    private final int minutosImpresion;
    private final Placas placas;
    private final Energia energia;
    private final double subtotalSinRedondeo;
    private final double totalRedondeado;

    public Pedido(String id, int minutosImpresion, Placas placas, Energia energia) {
        this.id = id;
        this.minutosImpresion = minutosImpresion;
        this.placas = placas;
        this.energia = energia;
        this.subtotalSinRedondeo = calcularSubtotalInterno();
        this.totalRedondeado = redondearHaciaArribaCentena(this.subtotalSinRedondeo);
    }

    public Pedido(String id, int minutosImpresion, Placas placas, Energia energia,
                  double subtotalSinRedondeo, double totalRedondeado) {
        this.id = id;
        this.minutosImpresion = minutosImpresion;
        this.placas = placas;
        this.energia = energia;
        this.subtotalSinRedondeo = subtotalSinRedondeo;
        this.totalRedondeado = totalRedondeado;
    }

    private double calcularSubtotalInterno() {
        return energia.calcularCosto(minutosImpresion)
                + (minutosImpresion / 60.0) * TARIFA_MANO_OBRA_HORA
                + placas.calcularCosto();
    }

    public static double redondearHaciaArribaCentena(double valor) {
        return Math.ceil(valor / 100.0) * 100.0;
    }

    public String getId() { return id; }
    public int getMinutosImpresion() { return minutosImpresion; }
    public Placas getPlacas() { return placas; }
    public Energia getEnergia() { return energia; }
    public double getCostoEnergia() { return energia.calcularCosto(minutosImpresion); }
    public double getCostoManoObra() { return (minutosImpresion / 60.0) * TARIFA_MANO_OBRA_HORA; }
    public double getSubtotalSinRedondeo() { return subtotalSinRedondeo; }
    public double getTotalRedondeado() { return totalRedondeado; }

    @Override
    public double calcularCosto() { return totalRedondeado; }

    @Override
    public String obtenerResumenCotizacion() {
        return String.format("Pedido %s | Placas: %d | Tiempo: %d min | Total: $%.0f",
                id, placas.getCantidad(), minutosImpresion, totalRedondeado);
    }
}