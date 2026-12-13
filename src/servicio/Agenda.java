package servicio;

import excepciones.OperacionInvalidaException;
import excepciones.TurnoNoDisponibleException;
import modelo.Pedido;
import modelo.Turno;

public class Agenda {
    public static final int FILAS = 3;
    public static final int COLUMNAS = 5;

    private final Turno[][] matrizTurnos = new Turno[FILAS][COLUMNAS];
    private final CrearPedido crearPedido;

    public Agenda(CrearPedido crearPedido) {
        this.crearPedido = crearPedido;
        inicializarMatriz();
    }

    private void inicializarMatriz() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                matrizTurnos[f][c] = new Turno(f, c);
            }
        }
    }

    public Turno getTurno(int fila, int columna) throws OperacionInvalidaException {
        validarCoordenadas(fila, columna);
        return matrizTurnos[fila][columna];
    }

    public void reservarTurno(int fila, int columna, String pedidoId, int numeroPlaca)
            throws OperacionInvalidaException, TurnoNoDisponibleException {
        validarCoordenadas(fila, columna);
        Turno turno = matrizTurnos[fila][columna];
        if (turno.getEstado() != Turno.Estado.LIBRE) {
            throw new TurnoNoDisponibleException(
                    "Solo se puede reservar un turno libre. Turno " + turno.getEtiquetaPosicion()
                            + " esta en estado " + turno.getEstado() + ".");
        }
        Pedido pedido = crearPedido.buscarPorId(pedidoId);
        if (numeroPlaca < 1 || numeroPlaca > pedido.getCantidadPlacas()) {
            throw new OperacionInvalidaException("Seleccione una placa valida para el pedido " + pedidoId + ".");
        }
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
        turno.setEstado(Turno.Estado.RESERVADO);
        turno.setPedidoId(pedidoId);
        turno.setNumeroPlaca(numeroPlaca);
    }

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

    public void liberarTodo() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                matrizTurnos[f][c].setEstado(Turno.Estado.LIBRE);
                matrizTurnos[f][c].setPedidoId(null);
                matrizTurnos[f][c].setNumeroPlaca(0);
            }
        }
    }

    private void validarCoordenadas(int fila, int columna) throws OperacionInvalidaException {
        if (fila < 0 || fila >= FILAS || columna < 0 || columna >= COLUMNAS) {
            throw new OperacionInvalidaException("Coordenada de turno fuera de rango.");
        }
    }
}