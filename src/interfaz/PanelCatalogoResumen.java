package interfaz;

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
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import modelo.Energia;
import modelo.Material;
import modelo.Pedido;
import modelo.Placa;
import servicio.Catalogo;
import servicio.CrearPedido;
import servicio.ResumenDia;

public class PanelCatalogoResumen {
    private static final Color AZUL_MARINO = new Color(7, 26, 74);
    private static final Color FONDO_TABLA_LILA = new Color(224, 227, 255);
    private static final Color FONDO_CARD_DURAZNO = new Color(255, 224, 194);
    private static final Color BORDE_DORADO = new Color(186, 133, 25);
    private static final Color DORADO_PILL = new Color(186, 133, 25);

    private final Catalogo catalogo;
    private final ResumenDia resumenDia;
    private final CrearPedido crearPedido;

    private final JPanel vistaCatalogo;
    private final JPanel vistaResumenDia;

    private final JTextField txtBuscar = new JTextField();
    private final JPanel panelListaCatalogo = new JPanel();

    private final JPanel panelFilasPedidos = new JPanel();
    private final JLabel lblPedidosAtendidosValor = new JLabel("0", JLabel.CENTER);
    private final JLabel lblTotalVendidoValor = new JLabel("$0", JLabel.CENTER);

    public PanelCatalogoResumen(Catalogo catalogo, ResumenDia resumenDia, CrearPedido crearPedido) {
        this.catalogo = catalogo;
        this.resumenDia = resumenDia;
        this.crearPedido = crearPedido;

        this.vistaCatalogo = construirVistaCatalogo();
        this.vistaResumenDia = construirVistaResumenDia();

        conectarBusqueda();
        filtrarCatalogo();
        refrescarResumen();
    }

    public JPanel getVistaCatalogo() {
        return vistaCatalogo;
    }

    public JPanel getVistaResumenDia() {
        return vistaResumenDia;
    }

    private JPanel construirVistaCatalogo() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(VentanaPrincipal.GRIS_FONDO);
        root.setBorder(BorderFactory.createEmptyBorder(20, 44, 24, 44));

        JPanel barraBusqueda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        barraBusqueda.setOpaque(false);

        JPanel bloqueCampo = new JPanel(new BorderLayout(0, 6));
        bloqueCampo.setOpaque(false);

        JLabel lblBuscarTitulo = new JLabel("Buscar material o servicio");
        lblBuscarTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblBuscarTitulo.setForeground(Color.BLACK);

        txtBuscar.setFont(new Font("SansSerif", Font.PLAIN, 15));
        txtBuscar.setBackground(FONDO_TABLA_LILA);
        txtBuscar.setForeground(Color.BLACK);
        txtBuscar.setPreferredSize(new Dimension(340, 42));
        txtBuscar.setBorder(new PanelPedidos.BordeCampoRedondeado(AZUL_MARINO, 40, 2));

        bloqueCampo.add(lblBuscarTitulo, BorderLayout.NORTH);
        bloqueCampo.add(txtBuscar, BorderLayout.CENTER);

        JButton btnBuscar = new JButton("Buscar") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AZUL_MARINO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnBuscar.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnBuscar.setForeground(Color.WHITE);
        btnBuscar.setContentAreaFilled(false);
        btnBuscar.setBorderPainted(false);
        btnBuscar.setFocusPainted(false);
        btnBuscar.setPreferredSize(new Dimension(105, 42));
        btnBuscar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBuscar.addActionListener(e -> filtrarCatalogo());

        JPanel wrapperBtn = new JPanel(new BorderLayout());
        wrapperBtn.setOpaque(false);
        wrapperBtn.add(Box.createVerticalStrut(22), BorderLayout.NORTH);
        wrapperBtn.add(btnBuscar, BorderLayout.CENTER);

        barraBusqueda.add(bloqueCampo);
        barraBusqueda.add(wrapperBtn);
        root.add(barraBusqueda, BorderLayout.NORTH);

        PanelPedidos.TarjetaRedondeada marcoCatalogo =
                new PanelPedidos.TarjetaRedondeada(Color.WHITE, AZUL_MARINO, 0, 2);
        marcoCatalogo.setLayout(new BorderLayout());
        marcoCatalogo.setBorder(BorderFactory.createEmptyBorder(26, 36, 26, 36));

        panelListaCatalogo.setLayout(new BoxLayout(panelListaCatalogo, BoxLayout.Y_AXIS));
        panelListaCatalogo.setOpaque(false);

        marcoCatalogo.add(panelListaCatalogo, BorderLayout.CENTER);
        root.add(marcoCatalogo, BorderLayout.CENTER);

        return root;
    }

    private void conectarBusqueda() {
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarCatalogo();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarCatalogo();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarCatalogo();
            }
        });
    }

    private void filtrarCatalogo() {
        panelListaCatalogo.removeAll();
        String consulta = txtBuscar.getText().trim().toLowerCase();

        List<Material> materialesFiltrados = catalogo.buscarPorNombre(consulta);

        JPanel colIzquierda = new JPanel();
        colIzquierda.setLayout(new BoxLayout(colIzquierda, BoxLayout.Y_AXIS));
        colIzquierda.setOpaque(false);

        if (materialesFiltrados.isEmpty()) {
            JLabel lblVacio = new JLabel("Sin materiales coincidentes");
            lblVacio.setFont(new Font("SansSerif", Font.ITALIC, 16));
            lblVacio.setForeground(Color.DARK_GRAY);
            colIzquierda.add(lblVacio);
        } else {
            for (Material m : materialesFiltrados) {
                colIzquierda.add(crearFilaCatalogo(
                        m.getNombre(),
                        "$" + Math.round(m.getPrecioPorGramo()) + " / g",
                        18, true));
                colIzquierda.add(Box.createVerticalStrut(16));
            }
        }

        JPanel colDerecha = new JPanel();
        colDerecha.setLayout(new BoxLayout(colDerecha, BoxLayout.Y_AXIS));
        colDerecha.setOpaque(false);

        double costoMinutoLuz = (Energia.POTENCIA_KW * Energia.TARIFA_POR_KWH) / 60.0;
        String[][] tarifas = {
                {"Consumo de energia", "$" + Math.round(costoMinutoLuz) + " / minuto"},
                {"Desgaste de maquina", PanelPedidos.formatearPesos(Placa.COSTO_DESGASTE_POR_PLACA) + " / placa"},
                {"Mano de obra", PanelPedidos.formatearPesos(Pedido.TARIFA_MANO_OBRA_HORA / 60.0) + " / minuto"},
                {"Recargo por volumen", PanelPedidos.formatearPesos(Pedido.RECARGO_CADA_10_PLACAS) + " cada 10 placas"}
        };

        for (String[] item : tarifas) {
            if (consulta.isEmpty() || item[0].toLowerCase().contains(consulta)
                    || item[1].toLowerCase().contains(consulta)) {
                colDerecha.add(crearFilaCatalogo(item[0], item[1], 17, false));
                colDerecha.add(Box.createVerticalStrut(16));
            }
        }

        JPanel contenedorCentral = new JPanel(new GridBagLayout());
        contenedorCentral.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weightx = 0.48;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        contenedorCentral.add(colIzquierda, gbc);

        JPanel divisorVertical = new JPanel();
        divisorVertical.setBackground(AZUL_MARINO);
        divisorVertical.setPreferredSize(new Dimension(2, 0));

        gbc.gridx = 1;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.insets = new Insets(0, 18, 0, 18);
        contenedorCentral.add(divisorVertical, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.52;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 0, 0, 0);
        contenedorCentral.add(colDerecha, gbc);

        panelListaCatalogo.add(contenedorCentral);
        panelListaCatalogo.revalidate();
        panelListaCatalogo.repaint();
    }

    private JPanel crearFilaCatalogo(String etiqueta, String valor, int tamFuente, boolean esNegritaEtiqueta) {
        JPanel fila = new JPanel(new GridBagLayout());
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JLabel lblLeft = new JLabel(etiqueta);
        lblLeft.setFont(new Font("SansSerif", esNegritaEtiqueta ? Font.BOLD : Font.PLAIN, tamFuente));
        lblLeft.setForeground(Color.BLACK);

        JLabel lblDots = new JLabel("................");
        lblDots.setFont(new Font("SansSerif", Font.PLAIN, tamFuente));
        lblDots.setForeground(Color.BLACK);

        JLabel lblRight = new JLabel(valor);
        lblRight.setFont(new Font("SansSerif", esNegritaEtiqueta ? Font.PLAIN : Font.BOLD, tamFuente));
        lblRight.setForeground(Color.BLACK);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        fila.add(lblLeft, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 8, 0, 8);
        fila.add(lblDots, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.anchor = GridBagConstraints.EAST;
        fila.add(lblRight, gbc);

        return fila;
    }

    private JPanel construirVistaResumenDia() {
        JPanel root = new JPanel(new BorderLayout(0, 22));
        root.setBackground(VentanaPrincipal.GRIS_FONDO);
        root.setBorder(BorderFactory.createEmptyBorder(22, 44, 24, 44));

        PanelPedidos.TarjetaRedondeada contenedorTabla =
                new PanelPedidos.TarjetaRedondeada(FONDO_TABLA_LILA, null, 28, 0);
        contenedorTabla.setLayout(new BorderLayout(0, 12));
        contenedorTabla.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel cabecera = new JPanel(new GridLayout(1, 5, 10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AZUL_MARINO);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        cabecera.setOpaque(false);
        cabecera.setPreferredSize(new Dimension(0, 44));

        String[] columnas = {"N° Pedido", "Cantidad de placas", "Tiempo total", "Materiales", "Costo"};
        for (String col : columnas) {
            JLabel lblCol = new JLabel(col, JLabel.CENTER);
            lblCol.setFont(new Font("SansSerif", Font.BOLD, 16));
            lblCol.setForeground(Color.WHITE);
            cabecera.add(lblCol);
        }
        contenedorTabla.add(cabecera, BorderLayout.NORTH);

        panelFilasPedidos.setLayout(new BoxLayout(panelFilasPedidos, BoxLayout.Y_AXIS));
        panelFilasPedidos.setOpaque(false);

        JScrollPane scroll = new JScrollPane(panelFilasPedidos);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        contenedorTabla.add(scroll, BorderLayout.CENTER);

        root.add(contenedorTabla, BorderLayout.CENTER);

        JPanel filaInferior = new JPanel(new GridLayout(1, 2, 44, 0));
        filaInferior.setOpaque(false);
        filaInferior.setPreferredSize(new Dimension(0, 125));

        lblPedidosAtendidosValor.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblPedidosAtendidosValor.setForeground(Color.BLACK);

        lblTotalVendidoValor.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblTotalVendidoValor.setForeground(Color.BLACK);

        filaInferior.add(crearTarjetaMetricas("Pedidos atendidos hoy", lblPedidosAtendidosValor));
        filaInferior.add(crearTarjetaMetricas("Total vendido hoy", lblTotalVendidoValor));

        root.add(filaInferior, BorderLayout.SOUTH);

        return root;
    }

    private JPanel crearTarjetaMetricas(String tituloPill, JLabel lblValor) {
        PanelPedidos.TarjetaRedondeada card =
                new PanelPedidos.TarjetaRedondeada(FONDO_CARD_DURAZNO, BORDE_DORADO, 24, 2);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 28, 14, 28));

        JPanel pill = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(DORADO_PILL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pill.setOpaque(false);
        pill.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        pill.setPreferredSize(new Dimension(0, 38));

        JLabel lblTitulo = new JLabel(tituloPill, JLabel.CENTER);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitulo.setForeground(Color.WHITE);
        pill.add(lblTitulo, BorderLayout.CENTER);

        lblValor.setAlignmentX(Component.CENTER_ALIGNMENT);
        pill.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(pill);
        card.add(Box.createVerticalStrut(10));
        card.add(lblValor);

        return card;
    }

    public void refrescarResumen() {
        lblPedidosAtendidosValor.setText(String.valueOf(resumenDia.getPedidosAtendidos()));
        lblTotalVendidoValor.setText(PanelPedidos.formatearPesos(resumenDia.getTotalVendido()));

        panelFilasPedidos.removeAll();
        List<Pedido> pedidos = crearPedido.getPedidos();

        for (Pedido p : pedidos) {
            JPanel fila = new JPanel(new GridLayout(1, 5, 10, 0));
            fila.setOpaque(false);
            fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            fila.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

            String numeroCorto = p.getId().replace("PED-", "#");
            String placasTexto = p.getCantidadPlacas() + " Placas";
            String tiempoTexto = p.getMinutosImpresion() + " Minutos";
            String materialTexto = p.getResumenMateriales();
            String costoTexto = PanelPedidos.formatearPesos(p.getTotalRedondeado());

            fila.add(crearCapsulaCelda(numeroCorto));
            fila.add(crearCapsulaCelda(placasTexto));
            fila.add(crearCapsulaCelda(tiempoTexto));
            fila.add(crearCapsulaCelda(materialTexto));
            fila.add(crearCapsulaCelda(costoTexto));

            panelFilasPedidos.add(fila);
        }

        panelFilasPedidos.revalidate();
        panelFilasPedidos.repaint();
    }

    private JPanel crearCapsulaCelda(String texto) {
        JLabel lbl = new JLabel(texto, JLabel.CENTER);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 15));
        lbl.setForeground(Color.BLACK);
        return new PanelPedidos.PildoraValor(Color.WHITE, lbl);
    }
}