package modelo;

public class Turno implements Cotizable {
    public enum Estado { LIBRE, RESERVADO, MANTENIMIENTO }

    private final int fila;
    private final int columna;
    private Estado estado;
    private String pedidoId;
    private int numeroPlaca;

    public Turno(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
        this.estado = Estado.LIBRE;
        this.pedidoId = null;
        this.numeroPlaca = 0;
    }

    public int getFila() { return fila; }
    public int getColumna() { return columna; }
    public String getEtiquetaPosicion() { return String.format("F%d-C%d", fila + 1, columna + 1); }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public String getPedidoId() { return pedidoId; }
    public void setPedidoId(String pedidoId) { this.pedidoId = pedidoId; }
    public int getNumeroPlaca() { return numeroPlaca; }
    public void setNumeroPlaca(int numeroPlaca) { this.numeroPlaca = numeroPlaca; }

    @Override
    public double calcularCosto() { return 0.0; }

    @Override
    public String obtenerResumenCotizacion() {
        if (estado == Estado.RESERVADO) {
            return String.format("Turno %s: RESERVADO (%s - Placa #%d)", getEtiquetaPosicion(), pedidoId, numeroPlaca);
        }
        return String.format("Turno %s: %s", getEtiquetaPosicion(), estado);
    }
}