package excepciones;

public class TurnoNoDisponibleException extends OperacionInvalidaException {
    public TurnoNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
