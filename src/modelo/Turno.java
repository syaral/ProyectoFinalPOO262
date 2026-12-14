package modelo;

// Representa cada celda de la matriz semanal de la impresora (Mañana/Tarde/Noche x Lunes-Viernes)
// Implementa Cotizable para cumplir con múltiples clases usando la misma interfaz propia.
public class Turno implements Cotizable {

    // ENUM: controla los 3 únicos estados válidos de un turno para evitar errores de texto
    public enum Estado { LIBRE, RESERVADO, MANTENIMIENTO }

    // Coordenadas fijas del turno en la matriz de Agenda
    private final int fila;
    private final int columna;

    // Estado del turno, ID del pedido y número de placa asignada cuando está RESERVADO
    private Estado estado;
    private String pedidoId;
    private int numeroPlaca;

    // Constructor: todo turno inicia LIBRE, sin pedido y con numeroPlaca en 0
    public Turno(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
        this.estado = Estado.LIBRE;
        this.pedidoId = null;
        this.numeroPlaca = 0;
    }

    public int getFila() { return fila; }
    public int getColumna() { return columna; }

    // Convierte índices internos (desde 0) a etiqueta legible para el usuario (ej: F1-C1)
    public String getEtiquetaPosicion() { return String.format("F%d-C%d", fila + 1, columna + 1); }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
    public String getPedidoId() { return pedidoId; }
    public void setPedidoId(String pedidoId) { this.pedidoId = pedidoId; }
    public int getNumeroPlaca() { return numeroPlaca; }
    public void setNumeroPlaca(int numeroPlaca) { this.numeroPlaca = numeroPlaca; }

    // El turno no cobra un valor extra; el cobro está en el Pedido asociado
    @Override
    public double calcularCosto() { return 0.0; }

    // Método de Cotizable: si está reservado muestra el pedido y la placa específica; si no, su estado
    @Override
    public String obtenerResumenCotizacion() {
        if (estado == Estado.RESERVADO) {
            return String.format("Turno %s: RESERVADO (%s - Placa #%d)", getEtiquetaPosicion(), pedidoId, numeroPlaca);
        }
        return String.format("Turno %s: %s", getEtiquetaPosicion(), estado);
    }
}
