package servicio;

import java.util.List;
import modelo.Pedido;

// Calcula las estadisticas de ventas del dia
public class ResumenDia {

    // Guarda una referencia privada al mismo CrearPedido del sistema para leer los pedidos registrados.
    private final CrearPedido crearPedido;

    // recibe el objeto CrearPedido creado en Main para trabajar sobre los mismos datos
    public ResumenDia(CrearPedido crearPedido) {
        this.crearPedido = crearPedido;
    }

    // Consulta la lista de solo lectura de CrearPedido y cuenta cuantos pedidos van hoy
    public int getPedidosAtendidos() {
        return crearPedido.getPedidos().size();
    }

    // Recorre todos los pedidos registrados, suma su total y redondea hacia arriba a la centena
    public double getTotalVendido() {
        double suma = 0.0;
        for (Pedido p : crearPedido.getPedidos()) {
            suma += p.getTotalRedondeado();
        }
        // usa el metodo estatico de Pedido para no repetir la formula de redondeo
        return Pedido.redondearHaciaArribaCentena(suma);
    }

    // Calcula el promedio de venta por pedido
    public double getTicketPromedio() {
        List<Pedido> lista = crearPedido.getPedidos();
        // si no hay pedidos devuelve 0.0 para evitar dividir entre cero
        if (lista.isEmpty()) {
            return 0.0;
        }
        return getTotalVendido() / lista.size();
    }
}
