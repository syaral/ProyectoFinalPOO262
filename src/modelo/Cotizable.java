package modelo;
// Interfaz propia: contrato común para todo objeto cotizable (Placa, Pedido y Turno)
public interface Cotizable {
    double calcularCosto();
    String obtenerResumenCotizacion();
}
