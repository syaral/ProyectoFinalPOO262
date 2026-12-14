package servicio;

import excepciones.OperacionInvalidaException;
import excepciones.TurnoNoDisponibleException;
import modelo.Pedido;
import modelo.Turno;

// Controla las reglas de disponibilidad de la impresora
public class Agenda {

    // se define el tamano fijo del horario (3 franjas horarias x 5 dias)
    public static final int FILAS = 3;
    public static final int COLUMNAS = 5;


    // Arreglo bidimensional privado donde cada celda guarda un objeto Turno
    private final Turno[][] matrizTurnos = new Turno[FILAS][COLUMNAS];

    // referencia a CrearPedido para verificar que el pedido y su placa existan al reservar
    private final CrearPedido crearPedido;

    // Constructor: conecta con CrearPedido y llena las 15 casillas con turnos libres
    public Agenda(CrearPedido crearPedido) {
        this.crearPedido = crearPedido;
        inicializarMatriz();
    }

    // Recorre filas y columnas con ciclos anidados para crear cada Turno en estado LIBRE
    private void inicializarMatriz() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                matrizTurnos[f][c] = new Turno(f, c);
            }
        }
    }

    // Devuelve el objeto Turno de una casilla despues de validar que la posicion exista
    public Turno getTurno(int fila, int columna) throws OperacionInvalidaException {
        validarCoordenadas(fila, columna);
        return matrizTurnos[fila][columna];
    }

    // lanza TurnoNoDisponibleException o OperacionInvalidaException si algo falla
    public void reservarTurno(int fila, int columna, String pedidoId, int numeroPlaca)
            throws OperacionInvalidaException, TurnoNoDisponibleException {
        validarCoordenadas(fila, columna);
        Turno turno = matrizTurnos[fila][columna];

        // solo se puede reservar un turno que este LIBRE (no ocupado ni en mantenimiento)
        if (turno.getEstado() != Turno.Estado.LIBRE) {
            throw new TurnoNoDisponibleException(
                    "Solo se puede reservar un turno libre. Turno " + turno.getEtiquetaPosicion()
                            + " esta en estado " + turno.getEstado() + ".");
        }

        // busca el pedido en CrearPedido y verifica que el numero de placa sea valido
        Pedido pedido = crearPedido.buscarPorId(pedidoId);
        if (numeroPlaca < 1 || numeroPlaca > pedido.getCantidadPlacas()) {
            throw new OperacionInvalidaException("Seleccione una placa valida para el pedido " + pedidoId + ".");
        }

        // recorre toda la matriz para evitar que la misma placa de un pedido se agende dos veces
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                Turno t = matrizTurnos[f][c];
                if (t.getEstado() == Turno.Estado.RESERVADO
                        && pedidoId.equals(t.getPedidoId())
                        && t.getNumeroPlaca() == numeroPlaca) {
                    throw new TurnoNoDisponibleException(
                            "La Placa #" + numeroPlaca + " del pedido " + pedidoId + " ya esta agendada en " + t.getEtiquetaPosicion() + ".");
                }
            }
        }

        // Si paso todas las reglas, actualiza el estado del Turno y guarda pedido y placa
        turno.setEstado(Turno.Estado.RESERVADO);
        turno.setPedidoId(pedidoId);
        turno.setNumeroPlaca(numeroPlaca);
    }

    // MANTENIMIENTO bloquea un turno LIBRE para mantenimiento y limpia datos previos
    public void ponerEnMantenimiento(int fila, int columna)
            throws OperacionInvalidaException, TurnoNoDisponibleException {
        validarCoordenadas(fila, columna);
        Turno turno = matrizTurnos[fila][columna];
        if (turno.getEstado() != Turno.Estado.LIBRE) {
            throw new TurnoNoDisponibleException(
                    "Solo se puede poner en mantenimiento un turno libre. Turno " + turno.getEtiquetaPosicion()
                            + " esta en estado " + turno.getEstado() + ".");
        }
        turno.setEstado(Turno.Estado.MANTENIMIENTO);
        turno.setPedidoId(null);
        turno.setNumeroPlaca(0);
    }

    // LIBERAR TURNO devuelve a LIBRE un turno que estaba reservado o en mantenimiento
    public void liberarTurno(int fila, int columna)
            throws OperacionInvalidaException, TurnoNoDisponibleException {
        validarCoordenadas(fila, columna);
        Turno turno = matrizTurnos[fila][columna];
        if (turno.getEstado() == Turno.Estado.LIBRE) {
            throw new TurnoNoDisponibleException("El turno " + turno.getEtiquetaPosicion() + " ya esta libre.");
        }
        turno.setEstado(Turno.Estado.LIBRE);
        turno.setPedidoId(null);
        turno.setNumeroPlaca(0);
    }

    // LIBERAR TODO reinicia las 15 celdas de la matriz a LIBRE (usado al limpiar el historial)
    public void liberarTodo() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                matrizTurnos[f][c].setEstado(Turno.Estado.LIBRE);
                matrizTurnos[f][c].setPedidoId(null);
                matrizTurnos[f][c].setNumeroPlaca(0);
            }
        }
    }

    // protege la matriz para no salirse de los indices
    private void validarCoordenadas(int fila, int columna) throws OperacionInvalidaException {
        if (fila < 0 || fila >= FILAS || columna < 0 || columna >= COLUMNAS) {
            throw new OperacionInvalidaException("Coordenada de turno fuera de rango.");
        }
    }
}
