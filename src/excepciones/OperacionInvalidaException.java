package excepciones;
// Excepción verificada (Checked): obliga a capturar errores de negocio con try-catch
public class OperacionInvalidaException extends Exception {
    public OperacionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
