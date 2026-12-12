package modelo;

public class Turno implements Cotizable {
    public enum Estado {
        LIBRE,
        RESERVADO,
        MANTENIMIENTO
    }

    private final int fila;
    private final int columna;
    private Estado estado;
    private String pedidoId;

    public Turno(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
        this.estado = Estado.LIBRE;
        this.pedidoId = null;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public String getEtiquetaPosicion() {
        return String.format("F%d-C%d", fila + 1, columna + 1);
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public String getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(String pedidoId) {
        this.pedidoId = pedidoId;
    }

    @Override
    public double calcularCosto() {
        return 0.0;
    }

    @Override
    public String obtenerResumenCotizacion() {
        if (estado == Estado.RESERVADO) {
            return String.format("Turno %s: RESERVADO (Pedido %s)", getEtiquetaPosicion(), pedidoId);
        }
        return String.format("Turno %s: %s", getEtiquetaPosicion(), estado);
    }
}