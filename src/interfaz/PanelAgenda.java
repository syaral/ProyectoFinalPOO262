package interfaz;

import excepciones.OperacionInvalidaException;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import modelo.Pedido;
import modelo.Placa;
import modelo.Turno;
import servicio.Agenda;
import servicio.CrearPedido;

public class PanelAgenda extends JPanel {
    private static final String[] DIAS = {"Lunes", "Martes", "Miercoles", "Jueves", "Viernes"};
    private static final String[] JORNADAS = {"Mañana", "Tarde", "Noche"};

    private static final Color VERDE_LIBRE = new Color(198, 255, 179);
    private static final Color ROJO_RESERVADO = new Color(255, 128, 128);
    private static final Color AMARILLO_MANT = new Color(255, 250, 194);
    private static final Color FONDO_JORNADAS = new Color(255, 224, 194);
    private static final Color BORDE_DORADO = new Color(186, 133, 25);
    private static final Color AZUL_MARINO = new Color(7, 26, 74);
    private static final Color GRIS_LEYENDA = new Color(188, 190, 194);

    private final Agenda agenda;
    private final CrearPedido crearPedido;
    private final Runnable onCambioAgenda;

    private final JButton[][] botonesTurnos = new JButton[Agenda.FILAS][Agenda.COLUMNAS];
    private final JComboBox<String> cmbPedidos = new JComboBox<>();
    private final JComboBox<String> cmbPlacasPedido = new JComboBox<>();

    private int filaSeleccionada = 0;
    private int columnaSeleccionada = 0;
    private boolean cargandoCombos = false;

    public PanelAgenda(Agenda agenda, CrearPedido crearPedido, Runnable onCambioAgenda) {
        this.agenda = agenda;
        this.crearPedido = crearPedido;
        this.onCambioAgenda = onCambioAgenda;

        setLayout(new BorderLayout(0, 16));
        setBackground(VentanaPrincipal.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 36, 18, 36));

        add(construirBarraDias(), BorderLayout.NORTH);
        add(construirZonaCentral(), BorderLayout.CENTER);
        add(construirBarraInferior(), BorderLayout.SOUTH);

        cmbPedidos.addActionListener(e -> {
            if (!cargandoCombos) {
                actualizarComboPlacas();
            }
        });

        refrescarTodo();
    }

    private JPanel construirBarraDias() {
        JPanel filaSuperior = new JPanel(new GridBagLayout());
        filaSuperior.setOpaque(false);

        JPanel espacioIzq = new JPanel();
        espacioIzq.setOpaque(false);
        espacioIzq.setPreferredSize(new Dimension(135, 1));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        filaSuperior.add(espacioIzq, gbc);

        PanelPedidos.TarjetaRedondeada barraDias =
                new PanelPedidos.TarjetaRedondeada(new Color(224, 227, 255), AZUL_MARINO, 42, 2);
        barraDias.setLayout(new GridLayout(1, DIAS.length, 4, 0));
        barraDias.setPreferredSize(new Dimension(0, 44));

        for (int i = 0; i < DIAS.length; i++) {
            JPanel celdaDia = new JPanel(new BorderLayout());
            celdaDia.setOpaque(false);

            JLabel lblDia = new JLabel(DIAS[i], JLabel.CENTER);
            lblDia.setFont(new Font("SansSerif", Font.BOLD, 17));
            lblDia.setForeground(AZUL_MARINO);
            celdaDia.add(lblDia, BorderLayout.CENTER);

            if (i < DIAS.length - 1) {
                JLabel sep = new JLabel("|", JLabel.RIGHT);
                sep.setFont(new Font("SansSerif", Font.PLAIN, 18));
                sep.setForeground(AZUL_MARINO);
                celdaDia.add(sep, BorderLayout.EAST);
            }
            barraDias.add(celdaDia);
        }

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 18, 0, 0);
        filaSuperior.add(barraDias, gbc);

        return filaSuperior;
    }

    private JPanel construirZonaCentral() {
        JPanel central = new JPanel(new GridBagLayout());
        central.setOpaque(false);

        PanelPedidos.TarjetaRedondeada colJornadas =
                new PanelPedidos.TarjetaRedondeada(FONDO_JORNADAS, BORDE_DORADO, 32, 2);
        colJornadas.setLayout(new GridLayout(JORNADAS.length, 1, 0, 10));
        colJornadas.setPreferredSize(new Dimension(135, 0));
        colJornadas.setBorder(BorderFactory.createEmptyBorder(14, 12, 14, 12));

        for (String jornada : JORNADAS) {
            JLabel lblJornada = new JLabel(jornada, JLabel.CENTER);
            lblJornada.setFont(new Font("SansSerif", Font.BOLD, 18));
            lblJornada.setForeground(BORDE_DORADO);
            colJornadas.add(lblJornada);
        }

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.weighty = 1.0;
        central.add(colJornadas, gbc);

        JPanel gridTurnos = new JPanel(new GridLayout(Agenda.FILAS, Agenda.COLUMNAS, 18, 14));
        gridTurnos.setOpaque(false);

        for (int f = 0; f < Agenda.FILAS; f++) {
            for (int c = 0; c < Agenda.COLUMNAS; c++) {
                final int fila = f;
                final int col = c;
                JButton btn = crearBotonTurno(fila, col);
                btn.addActionListener(e -> seleccionarTurno(fila, col));
                botonesTurnos[f][c] = btn;
                gridTurnos.add(btn);
            }
        }

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 18, 0, 0);
        central.add(gridTurnos, gbc);

        return central;
    }

    private JButton crearBotonTurno(int fila, int col) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 34, 34);
                boolean seleccionado = (fila == filaSeleccionada && col == columnaSeleccionada);
                g2.setColor(seleccionado ? AZUL_MARINO : Color.BLACK);
                g2.setStroke(new BasicStroke(seleccionado ? 4.5f : 2f));
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 34, 34);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 15));
        btn.setForeground(Color.BLACK);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel construirBarraInferior() {
        JPanel inferior = new JPanel(new GridBagLayout());
        inferior.setOpaque(false);

        PanelPedidos.TarjetaRedondeada leyenda =
                new PanelPedidos.TarjetaRedondeada(GRIS_LEYENDA, null, 42, 0);
        leyenda.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 10));
        leyenda.setPreferredSize(new Dimension(0, 56));

        leyenda.add(crearItemLeyenda(VERDE_LIBRE, "Libre"));
        leyenda.add(new JLabel("|"));
        leyenda.add(crearItemLeyenda(ROJO_RESERVADO, "Reservado"));
        leyenda.add(new JLabel("|"));
        leyenda.add(crearItemLeyenda(AMARILLO_MANT, "Mantenimiento"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.42;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 10);
        inferior.add(leyenda, gbc);

        PanelPedidos.TarjetaRedondeada panelAcciones =
                new PanelPedidos.TarjetaRedondeada(Color.WHITE, AZUL_MARINO, 42, 2);
        panelAcciones.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 8));
        panelAcciones.setPreferredSize(new Dimension(0, 56));

        cmbPedidos.setFont(new Font("SansSerif", Font.BOLD, 13));
        cmbPedidos.setBackground(Color.WHITE);
        cmbPedidos.setPreferredSize(new Dimension(98, 36));

        cmbPlacasPedido.setFont(new Font("SansSerif", Font.BOLD, 13));
        cmbPlacasPedido.setBackground(Color.WHITE);
        cmbPlacasPedido.setPreferredSize(new Dimension(125, 36));

        JButton btnReservar = crearBotonAccion("Reservar", 88, 38);
        JButton btnLiberar = crearBotonAccion("Liberar", 82, 38);
        JButton btnMantenimiento = crearBotonAccionMultilinea("Poner en\nmantenimiento", 120, 42);

        btnReservar.addActionListener(e -> ejecutarReserva());
        btnLiberar.addActionListener(e -> ejecutarLiberacion());
        btnMantenimiento.addActionListener(e -> ejecutarMantenimiento());

        panelAcciones.add(cmbPedidos);
        panelAcciones.add(cmbPlacasPedido);
        panelAcciones.add(btnReservar);
        panelAcciones.add(btnLiberar);
        panelAcciones.add(btnMantenimiento);

        gbc.gridx = 1;
        gbc.weightx = 0.58;
        gbc.insets = new Insets(0, 10, 0, 0);
        inferior.add(panelAcciones, gbc);

        return inferior;
    }

    private JPanel crearItemLeyenda(Color colorCirculo, String texto) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setOpaque(false);

        JPanel circulo = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(colorCirculo);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        circulo.setOpaque(false);
        circulo.setPreferredSize(new Dimension(24, 24));

        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        lbl.setForeground(Color.BLACK);

        item.add(circulo);
        item.add(lbl);
        return item;
    }

    private JButton crearBotonAccion(String texto, int ancho, int alto) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(27, 45, 92));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(ancho, alto));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton crearBotonAccionMultilinea(String texto, int ancho, int alto) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(27, 45, 92));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setLayout(new BoxLayout(btn, BoxLayout.Y_AXIS));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(ancho, alto));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        for (String linea : texto.split("\n")) {
            JLabel lbl = new JLabel(linea, JLabel.CENTER);
            lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
            lbl.setForeground(Color.WHITE);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.add(lbl);
        }
        return btn;
    }

    private void seleccionarTurno(int fila, int col) {
        this.filaSeleccionada = fila;
        this.columnaSeleccionada = col;
        for (int f = 0; f < Agenda.FILAS; f++) {
            for (int c = 0; c < Agenda.COLUMNAS; c++) {
                botonesTurnos[f][c].repaint();
            }
        }
    }

    private void actualizarComboPlacas() {
        cmbPlacasPedido.removeAllItems();
        String pedidoId = (String) cmbPedidos.getSelectedItem();
        if (pedidoId == null) return;
        try {
            Pedido p = crearPedido.buscarPorId(pedidoId);
            for (Placa pl : p.getPlacas()) {
                String mat = (pl.isCobrarFilamento() && pl.getMaterial() != null)
                        ? pl.getMaterial().getTipoMaterial() : "Sin fil.";
                cmbPlacasPedido.addItem("Placa #" + pl.getNumeroPlaca() + " (" + mat + ")");
            }
        } catch (OperacionInvalidaException ignored) {
        }
    }

    private void ejecutarReserva() {
        try {
            String pedidoId = (String) cmbPedidos.getSelectedItem();
            int numeroPlaca = cmbPlacasPedido.getSelectedIndex() + 1;
            agenda.reservarTurno(filaSeleccionada, columnaSeleccionada, pedidoId, numeroPlaca);
            if (onCambioAgenda != null) onCambioAgenda.run();
        } catch (OperacionInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Agenda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ejecutarMantenimiento() {
        try {
            agenda.ponerEnMantenimiento(filaSeleccionada, columnaSeleccionada);
            if (onCambioAgenda != null) onCambioAgenda.run();
        } catch (OperacionInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Agenda", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void ejecutarLiberacion() {
        try {
            agenda.liberarTurno(filaSeleccionada, columnaSeleccionada);
            if (onCambioAgenda != null) onCambioAgenda.run();
        } catch (OperacionInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Agenda", JOptionPane.WARNING_MESSAGE);
        }
    }

    public void refrescarTodo() {
        cargandoCombos = true;
        String seleccionadoPrevio = (String) cmbPedidos.getSelectedItem();
        cmbPedidos.removeAllItems();
        for (Pedido p : crearPedido.getPedidos()) {
            cmbPedidos.addItem(p.getId());
        }
        if (seleccionadoPrevio != null) {
            cmbPedidos.setSelectedItem(seleccionadoPrevio);
        }
        actualizarComboPlacas();
        cargandoCombos = false;

        for (int f = 0; f < Agenda.FILAS; f++) {
            for (int c = 0; c < Agenda.COLUMNAS; c++) {
                try {
                    Turno t = agenda.getTurno(f, c);
                    JButton btn = botonesTurnos[f][c];
                    switch (t.getEstado()) {
                        case LIBRE -> {
                            btn.setText("");
                            btn.setBackground(VERDE_LIBRE);
                        }
                        case RESERVADO -> {
                            String idCorto = t.getPedidoId() != null
                                    ? "(" + t.getPedidoId().replace("PED-", "#") + " - P" + t.getNumeroPlaca() + ")"
                                    : "(#)";
                            btn.setText(idCorto);
                            btn.setBackground(ROJO_RESERVADO);
                        }
                        case MANTENIMIENTO -> {
                            btn.setText("");
                            btn.setBackground(AMARILLO_MANT);
                        }
                    }
                    btn.repaint();
                } catch (OperacionInvalidaException ignored) {
                }
            }
        }
    }
}