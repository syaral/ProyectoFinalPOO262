package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Pedido implements Cotizable {
    public static final double TARIFA_MANO_OBRA_HORA = 3000.0;
    public static final double RECARGO_CADA_10_PLACAS = 5000.0;

    private final String id;
    private final List<Placa> placas;
    private final Energia energia;
    private final double subtotalSinRedondeo;
    private final double totalRedondeado;

    public Pedido(String id, List<Placa> placas, Energia energia) {
        this.id = id;
        this.placas = new ArrayList<>(placas);
        this.energia = energia;
        this.subtotalSinRedondeo = calcularSubtotalInterno();
        this.totalRedondeado = redondearHaciaArribaCentena(this.subtotalSinRedondeo);
    }

    public Pedido(String id, List<Placa> placas, Energia energia,
                  double subtotalSinRedondeo, double totalRedondeado) {
        this.id = id;
        this.placas = new ArrayList<>(placas);
        this.energia = energia;
        this.subtotalSinRedondeo = subtotalSinRedondeo;
        this.totalRedondeado = totalRedondeado;
    }

    private double calcularSubtotalInterno() {
        double sumaPlacas = 0.0;
        for (Placa p : placas) {
            sumaPlacas += p.calcularCosto();
        }
        return getCostoEnergia() + getCostoManoObra() + sumaPlacas + getRecargoPorVolumen();
    }

    public static double redondearHaciaArribaCentena(double valor) {
        return Math.ceil(valor / 100.0) * 100.0;
    }

    public String getId() { return id; }

    public int getMinutosImpresion() {
        return placas.stream().mapToInt(Placa::getMinutosImpresion).sum();
    }

    public List<Placa> getPlacas() { return Collections.unmodifiableList(placas); }
    public int getCantidadPlacas() { return placas.size(); }
    public Energia getEnergia() { return energia; }
    public double getCostoEnergia() { return energia.calcularCosto(getMinutosImpresion()); }
    public double getCostoManoObra() { return (getMinutosImpresion() / 60.0) * TARIFA_MANO_OBRA_HORA; }

    public double getCostoTotalFilamento() {
        return placas.stream().mapToDouble(Placa::getCostoFilamento).sum();
    }

    public double getCostoTotalDesgaste() {
        return placas.stream().mapToDouble(Placa::getCostoDesgaste).sum();
    }

    public double getRecargoPorVolumen() {
        return (placas.size() / 10) * RECARGO_CADA_10_PLACAS;
    }

    public String getResumenMateriales() {
        String res = placas.stream()
                .map(p -> (p.isCobrarFilamento() && p.getMaterial() != null) ? p.getMaterial().getTipoMaterial() : "Sin fil.")
                .distinct()
                .collect(Collectors.joining(", "));
        return res.isEmpty() ? "Sin filamento" : res;
    }

    public double getSubtotalSinRedondeo() { return subtotalSinRedondeo; }
    public double getTotalRedondeado() { return totalRedondeado; }

    @Override
    public double calcularCosto() { return totalRedondeado; }

    @Override
    public String obtenerResumenCotizacion() {
        return String.format("Pedido %s | Placas: %d | Tiempo total: %d min | Total: $%.0f",
                id, placas.size(), getMinutosImpresion(), totalRedondeado);
    }
}