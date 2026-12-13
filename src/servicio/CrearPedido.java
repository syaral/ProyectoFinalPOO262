package servicio;

import excepciones.OperacionInvalidaException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import modelo.Energia;
import modelo.Pedido;
import modelo.Placa;

public class CrearPedido {
    public static final int MIN_PLACAS = 1;
    public static final int MAX_PLACAS = 100;
    public static final int MIN_MINUTOS = 1;
    public static final int MAX_MINUTOS = 10000;
    public static final double MAX_GRAMOS_POR_PLACA = 750.0;

    private final List<Pedido> pedidos = new ArrayList<>();
    private final Map<String, Pedido> pedidosPorId = new HashMap<>();
    private int contadorSecuencial = 1;

    public Pedido validarYCalcular(List<Placa> placas) throws OperacionInvalidaException {
        if (placas == null || placas.size() < MIN_PLACAS || placas.size() > MAX_PLACAS) {
            throw new OperacionInvalidaException("La cantidad de placas debe estar entre " + MIN_PLACAS + " y " + MAX_PLACAS + ".");
        }
        for (Placa p : placas) {
            if (p.getMinutosImpresion() < MIN_MINUTOS || p.getMinutosImpresion() > MAX_MINUTOS) {
                throw new OperacionInvalidaException("Placa #" + p.getNumeroPlaca() + ": el tiempo debe estar entre " + MIN_MINUTOS + " y " + MAX_MINUTOS + " minutos.");
            }
            if (p.getGramos() <= 0.0 || p.getGramos() > MAX_GRAMOS_POR_PLACA) {
                throw new OperacionInvalidaException("Placa #" + p.getNumeroPlaca() + ": el peso debe ser mayor que 0 y maximo " + (int) MAX_GRAMOS_POR_PLACA + " g.");
            }
            if (p.isCobrarFilamento() && p.getMaterial() == null) {
                throw new OperacionInvalidaException("Placa #" + p.getNumeroPlaca() + ": debe elegir un material si cobra filamento.");
            }
        }
        String idTemporal = "PED-" + String.format("%03d", contadorSecuencial);
        return new Pedido(idTemporal, placas, new Energia());
    }

    public Pedido registrarPedido(List<Placa> placas) throws OperacionInvalidaException {
        Pedido borrador = validarYCalcular(placas);
        String idAsignado = generarSiguienteId();
        Pedido definitivo = new Pedido(idAsignado, borrador.getPlacas(), borrador.getEnergia());
        agregarPedidoCargado(definitivo);
        return definitivo;
    }

    public void agregarPedidoCargado(Pedido pedido) {
        pedidos.add(pedido);
        pedidosPorId.put(pedido.getId(), pedido);
        int numero = extraerNumero(pedido.getId());
        if (numero >= contadorSecuencial) {
            contadorSecuencial = numero + 1;
        }
    }

    public void reemplazarPedidos(List<Pedido> cargados) {
        limpiarHistorial();
        for (Pedido p : cargados) {
            agregarPedidoCargado(p);
        }
    }

    public void limpiarHistorial() {
        pedidos.clear();
        pedidosPorId.clear();
        contadorSecuencial = 1;
    }

    public Pedido buscarPorId(String id) throws OperacionInvalidaException {
        if (id == null || id.isBlank()) {
            throw new OperacionInvalidaException("Seleccione un pedido registrado.");
        }
        Pedido pedido = pedidosPorId.get(id.trim());
        if (pedido == null) {
            throw new OperacionInvalidaException("El pedido '" + id + "' no existe.");
        }
        return pedido;
    }

    public List<Pedido> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    private String generarSiguienteId() {
        String id = "PED-" + String.format("%03d", contadorSecuencial);
        contadorSecuencial++;
        return id;
    }

    private int extraerNumero(String id) {
        try {
            return Integer.parseInt(id.replace("PED-", "").trim());
        } catch (NumberFormatException e) {
            return contadorSecuencial;
        }
    }
}