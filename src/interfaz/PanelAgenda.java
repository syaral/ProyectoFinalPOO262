package interfaz;

import excepciones.OperacionInvalidaException;
import excepciones.TurnoNoDisponibleException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import modelo.Pedido;
import modelo.Turno;
import servicio.Agenda;
import servicio.CrearPedido;

public class PanelAgenda extends JPanel {
    private final Agenda agenda;
    private final CrearPedido crearPedido;
    private final Runnable onCambioAgenda;

    private final JButton[][] botonesTurnos = new JButton[Agenda.FILAS][Agenda.COLUMNAS];
    private final JLabel lblSeleccion = new JLabel("Turno seleccionado: F1-C1");
    private final JComboBox<String> cmbPedidos = new JComboBox<>();

    private int filaSeleccionada = 0;
    private int columnaSeleccionada = 0;

    public PanelAgenda(Agenda agenda, CrearPedido crearPedido, Runnable onCambioAgenda) {
        this.agenda = agenda;
        this.crearPedido = crearPedido;
        this.onCambioAgenda = onCambioAgenda;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        construirCuadricula();
        construirControlesLaterales();
        refrescarTodo();
    }

    private void construirCuadricula() {
        JPanel grid = new JPanel(new GridLayout(Agenda.FILAS, Agenda.COLUMNAS, 8, 8));
        grid.setBorder(BorderFactory.createTitledBorder("Matriz de turnos (5 x 3)"));

        for (int f = 0; f < Agenda.FILAS; f++) {
            for (int c = 0; c < Agenda.COLUMNAS; c++) {
                final int fila = f;
                final int col = c;
                JButton btn = new JButton();
                btn.setOpaque(true);
                btn.addActionListener(e -> seleccionarTurno(fila, col));
                botonesTurnos[f][c] = btn;
                grid.add(btn);
            }
        }
        add(grid, BorderLayout.CENTER);
    }

    private void construirControlesLaterales() {
        JPanel lateral = new JPanel(new GridLayout(6, 1, 8, 8));
        lateral.setBorder(BorderFactory.createTitledBorder("Acciones del turno"));

        lateral.add(lblSeleccion);
        lateral.add(new JLabel("Pedido para reservar:"));
        lateral.add(cmbPedidos);

        JButton btnReservar = new JButton("Reservar turno");
        JButton btnMantenimiento = new JButton("Poner en mantenimiento");
        JButton btnLiberar = new JButton("Liberar turno");

        btnReservar.addActionListener(e -> ejecutarReserva());
        btnMantenimiento.addActionListener(e -> ejecutarMantenimiento());
        btnLiberar.addActionListener(e -> ejecutarLiberacion());

        JPanel filaAcciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filaAcciones.add(btnReservar);
        filaAcciones.add(btnLiberar);

        lateral.add(filaAcciones);
        lateral.add(btnMantenimiento);
        add(lateral, BorderLayout.EAST);
    }

    private void seleccionarTurno(int fila, int col) {
        this.filaSeleccionada = fila;
        this.columnaSeleccionada = col;
        actualizarEtiquetaSeleccion();
    }

    private void ejecutarReserva() {
        try {
            agenda.reservarTurno(filaSeleccionada, columnaSeleccionada, (String) cmbPedidos.getSelectedItem());
            if (onCambioAgenda != null) onCambioAgenda.run();
        } catch (OperacionInvalidaException | TurnoNoDisponibleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Agenda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ejecutarMantenimiento() {
        try {
            agenda.ponerEnMantenimiento(filaSeleccionada, columnaSeleccionada);
            if (onCambioAgenda != null) onCambioAgenda.run();
        } catch (OperacionInvalidaException | TurnoNoDisponibleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Agenda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ejecutarLiberacion() {
        try {
            agenda.liberarTurno(filaSeleccionada, columnaSeleccionada);
            if (onCambioAgenda != null) onCambioAgenda.run();
        } catch (OperacionInvalidaException | TurnoNoDisponibleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Agenda", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refrescarTodo() {
        cmbPedidos.removeAllItems();
        for (Pedido p : crearPedido.getPedidos()) {
            cmbPedidos.addItem(p.getId());
        }
        for (int f = 0; f < Agenda.FILAS; f++) {
            for (int c = 0; c < Agenda.COLUMNAS; c++) {
                try {
                    Turno t = agenda.getTurno(f, c);
                    JButton btn = botonesTurnos[f][c];
                    String texto = switch (t.getEstado()) {
                        case LIBRE -> t.getEtiquetaPosicion() + " - LIBRE";
                        case RESERVADO -> t.getEtiquetaPosicion() + " - " + t.getPedidoId();
                        case MANTENIMIENTO -> t.getEtiquetaPosicion() + " - MANT.";
                    };
                    btn.setText(texto);
                    btn.setBackground(colorPorEstado(t.getEstado()));
                } catch (OperacionInvalidaException ignored) {}
            }
        }
        actualizarEtiquetaSeleccion();
    }

    private void actualizarEtiquetaSeleccion() {
        try {
            Turno t = agenda.getTurno(filaSeleccionada, columnaSeleccionada);
            lblSeleccion.setText("Seleccionado: " + t.getEtiquetaPosicion() + " (" + t.getEstado() + ")");
        } catch (OperacionInvalidaException ignored) {}
    }

    private Color colorPorEstado(Turno.Estado estado) {
        return switch (estado) {
            case LIBRE -> new Color(200, 240, 205);
            case RESERVADO -> new Color(255, 224, 178);
            case MANTENIMIENTO -> new Color(210, 215, 225);
        };
    }
}
