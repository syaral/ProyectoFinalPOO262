
package servicio;

import java.util.List;
import modelo.Pedido;

public class ResumenDia {
    private final CrearPedido crearPedido;

    public ResumenDia(CrearPedido crearPedido) {
        this.crearPedido = crearPedido;
    }

    public int getPedidosAtendidos() {
        return crearPedido.getPedidos().size();
    }

    public double getTotalVendido() {
        double suma = 0.0;
        for (Pedido p : crearPedido.getPedidos()) {
            suma += p.getTotalRedondeado();
        }
        return Pedido.redondearHaciaArribaCentena(suma);
    }

    public double getTicketPromedio() {
        List<Pedido> lista = crearPedido.getPedidos();
        if (lista.isEmpty()) {
            return 0.0;
        }
        return getTotalVendido() / lista.size();
    }
}