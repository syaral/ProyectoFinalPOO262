package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

// Segunda clase del modelo que implementa Cotizable (junto con Placa y Turno)
public class Pedido implements Cotizable {

    // Constantes del negocio: $3.000 por hora de mano de obra y $5.000 de recargo cada 10 placas
    public static final double TARIFA_MANO_OBRA_HORA = 3000.0;
    public static final double RECARGO_CADA_10_PLACAS = 5000.0;

    private final String id;

    // COMPOSICIÓN Y COLECCIÓN: un Pedido "tiene una" lista de Placa (ArrayList) y un objeto Energia
    private final List<Placa> placas;
    private final Energia energia;

    private final double subtotalSinRedondeo;
    private final double totalRedondeado;

    // Constructor 1 (pedidos nuevos): copia la lista, calcula el subtotal y redondea hacia arriba a la centena
    public Pedido(String id, List<Placa> placas, Energia energia) {
        this.id = id;
        this.placas = new ArrayList<>(placas);
        this.energia = energia;
        this.subtotalSinRedondeo = calcularSubtotalInterno();
        this.totalRedondeado = redondearHaciaArribaCentena(this.subtotalSinRedondeo);
    }

    // SOBRECARGA DE CONSTRUCTORES (Constructor 2): reconstruye pedidos guardados desde el CSV
    // conservando los valores históricos sin volver a calcularlos.
    public Pedido(String id, List<Placa> placas, Energia energia,
                  double subtotalSinRedondeo, double totalRedondeado) {
        this.id = id;
        this.placas = new ArrayList<>(placas);
        this.energia = energia;
        this.subtotalSinRedondeo = subtotalSinRedondeo;
        this.totalRedondeado = totalRedondeado;
    }

    // Suma el costo de todas las placas + energía + mano de obra + recargo por volumen
    private double calcularSubtotalInterno() {
        double sumaPlacas = 0.0;
        for (Placa p : placas) {
            sumaPlacas += p.calcularCosto();
        }
        return getCostoEnergia() + getCostoManoObra() + sumaPlacas + getRecargoPorVolumen();
    }

    // Regla del negocio: redondea hacia arriba a la centena más cercana (ej: 12.110 -> 12.200)
    public static double redondearHaciaArribaCentena(double valor) {
        return Math.ceil(valor / 100.0) * 100.0;
    }

    public String getId() { return id; }

    // STREAM: suma los minutos de impresión de todas las placas del pedido
    public int getMinutosImpresion() {
        return placas.stream().mapToInt(Placa::getMinutosImpresion).sum();
    }

    // ENCAPSULAMIENTO: devuelve una vista inmutable de la lista para que no la modifiquen desde afuera
    public List<Placa> getPlacas() { return Collections.unmodifiableList(placas); }
    public int getCantidadPlacas() { return placas.size(); }
    public Energia getEnergia() { return energia; }

    // Costos calculados a partir del tiempo total del pedido
    public double getCostoEnergia() { return energia.calcularCosto(getMinutosImpresion()); }
    public double getCostoManoObra() { return (getMinutosImpresion() / 60.0) * TARIFA_MANO_OBRA_HORA; }

    // STREAMS: suman el costo total de filamento y el desgaste total recorriendo cada Placa
    public double getCostoTotalFilamento() {
        return placas.stream().mapToDouble(Placa::getCostoFilamento).sum();
    }

    public double getCostoTotalDesgaste() {
        return placas.stream().mapToDouble(Placa::getCostoDesgaste).sum();
    }

    // División entera: cobra $5.000 solo por cada bloque completo de 10 placas
    public double getRecargoPorVolumen() {
        return (placas.size() / 10) * RECARGO_CADA_10_PLACAS;
    }

    // LAMBDA + STREAM: extrae los tipos de material usados, quita repetidos (.distinct) y los une con coma
    public String getResumenMateriales() {
        String res = placas.stream()
                .map(p -> (p.isCobrarFilamento() && p.getMaterial() != null) ? p.getMaterial().getTipoMaterial() : "Sin fil.")
                .distinct()
                .collect(Collectors.joining(", "));
        return res.isEmpty() ? "Sin filamento" : res;
    }

    public double getSubtotalSinRedondeo() { return subtotalSinRedondeo; }
    public double getTotalRedondeado() { return totalRedondeado; }

    // Método de Cotizable: devuelve el total final redondeado
    @Override
    public double calcularCosto() { return totalRedondeado; }

    // Método de Cotizable: resumen del pedido con cantidad de placas, tiempo total y precio final
    @Override
    public String obtenerResumenCotizacion() {
        return String.format("Pedido %s | Placas: %d | Tiempo total: %d min | Total: $%.0f",
                id, placas.size(), getMinutosImpresion(), totalRedondeado);
    }
}
