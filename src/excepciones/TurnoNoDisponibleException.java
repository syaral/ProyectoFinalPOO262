package excepciones;
// Herencia entre excepciones: especializa errores de Agenda manteniendo compatibilidad polimórfica
public class TurnoNoDisponibleException extends OperacionInvalidaException {
    public TurnoNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
