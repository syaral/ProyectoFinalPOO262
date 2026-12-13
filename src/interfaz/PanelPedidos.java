package interfaz;

import excepciones.OperacionInvalidaException;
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
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import modelo.Material;
import modelo.Pedido;
import modelo.Placa;
import servicio.Catalogo;
import servicio.CrearPedido;

public class PanelPedidos extends JPanel {
    private static final Color FONDO_DURAZNO = new Color(255, 224, 194);
    private static final Color BORDE_DORADO = new Color(186, 133, 25);
    private static final Color DORADO_BOTON = new Color(186, 133, 25);
    private static final Color FONDO_LILA = new Color(224, 227, 255);
    private static final Color AZUL_MARINO = new Color(7, 26, 74);

    private static class ConfigPlaca {
        String minutosTexto = "60";
        Material material;
        String gramosTexto = "50";
        boolean cobrarFilamento = true;
        ConfigPlaca(Material mat) { this.material = mat; }
    }

    private final CrearPedido crearPedido;
    private final Catalogo catalogo;
    private final Runnable onPedidoRegistrado;

    private final JSpinner spnCantidadPlacas = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JComboBox<String> cmbPlacaActual = new JComboBox<>();
    private final JTextField txtMinutosImpresion = new JTextField("60");
    private final JComboBox<Material> cmbMaterial = new JComboBox<>();
    private final JTextField txtGramosPieza = new JTextField("50");
    private final JCheckBox chkCobrarFilamento = new JCheckBox("", true);

    private final List<ConfigPlaca> configsPlacas = new ArrayList<>();
    private int indicePlacaEditando = 0;
    private boolean actualizandoUI = false;

    private final JLabel lblCostoEnergia = new JLabel("$0");
    private final JLabel lblCostoFilamento = new JLabel("$0");
    private final JLabel lblCostoDesgaste = new JLabel("$0");
    private final JLabel lblCostoManoObra = new JLabel("$0");
    private final JLabel lblCostoRecargo = new JLabel("$0");
    private final JLabel lblTotalPagar = new JLabel("$0");

    public PanelPedidos(CrearPedido crearPedido, Catalogo catalogo, Runnable onPedidoRegistrado) {
        this.crearPedido = crearPedido;
        this.catalogo = catalogo;
        this.onPedidoRegistrado = onPedidoRegistrado;

        setLayout(new GridLayout(1, 2, 36, 0));
        setBackground(VentanaPrincipal.GRIS_FONDO);
        setBorder(BorderFactory.createEmptyBorder(22, 42, 22, 42));

        cargarMateriales();
        sincronizarCantidadPlacas(1);

        add(construirTarjetaFormulario());
        add(construirTarjetaDesglose());

        spnCantidadPlacas.addChangeListener(e -> {
            guardarConfigPlacaActual();
            sincronizarCantidadPlacas((Integer) spnCantidadPlacas.getValue());
        });

        cmbPlacaActual.addActionListener(e -> {
            if (actualizandoUI) return;
            guardarConfigPlacaActual();
            int nuevoIdx = cmbPlacaActual.getSelectedIndex();
            if (nuevoIdx >= 0 && nuevoIdx < configsPlacas.size()) {
                indicePlacaEditando = nuevoIdx;
                cargarConfigEnCampos(indicePlacaEditando);
            }
        });

        chkCobrarFilamento.addActionListener(e -> cmbMaterial.setEnabled(chkCobrarFilamento.isSelected()));
    }

    private void cargarMateriales() {
        cmbMaterial.removeAllItems();
        for (Material m : catalogo.getMateriales()) {
            cmbMaterial.addItem(m);
        }
    }

    private void sincronizarCantidadPlacas(int cantidad) {
        actualizandoUI = true;
        Material matDefault = cmbMaterial.getItemCount() > 0 ? cmbMaterial.getItemAt(0) : null;
        while (configsPlacas.size() < cantidad) {
            configsPlacas.add(new ConfigPlaca(matDefault));
        }
        while (configsPlacas.size() > cantidad) {
            configsPlacas.remove(configsPlacas.size() - 1);
        }
        cmbPlacaActual.removeAllItems();
        for (int i = 1; i <= cantidad; i++) {
            cmbPlacaActual.addItem("Placa #" + i + " de " + cantidad);
        }
        if (indicePlacaEditando >= cantidad) {
            indicePlacaEditando = cantidad - 1;
        }
        cmbPlacaActual.setSelectedIndex(indicePlacaEditando);
        cargarConfigEnCampos(indicePlacaEditando);
        actualizandoUI = false;
    }

    private void guardarConfigPlacaActual() {
        if (indicePlacaEditando >= 0 && indicePlacaEditando < configsPlacas.size()) {
            ConfigPlaca cfg = configsPlacas.get(indicePlacaEditando);
            cfg.minutosTexto = txtMinutosImpresion.getText().trim();
            cfg.material = (Material) cmbMaterial.getSelectedItem();
            cfg.gramosTexto = txtGramosPieza.getText().trim();
            cfg.cobrarFilamento = chkCobrarFilamento.isSelected();
        }
    }

    private void cargarConfigEnCampos(int idx) {
        ConfigPlaca cfg = configsPlacas.get(idx);
        txtMinutosImpresion.setText(cfg.minutosTexto);
        cmbMaterial.setSelectedItem(cfg.material);
        txtGramosPieza.setText(cfg.gramosTexto);
        chkCobrarFilamento.setSelected(cfg.cobrarFilamento);
        cmbMaterial.setEnabled(cfg.cobrarFilamento);
    }

    private JPanel construirTarjetaFormulario() {
        TarjetaRedondeada tarjeta = new TarjetaRedondeada(FONDO_DURAZNO, null, 28, 0);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(18, 32, 20, 32));

        JLabel titulo = new JLabel("Datos del pedido", JLabel.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(Color.BLACK);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        tarjeta.add(titulo);
        tarjeta.add(Box.createVerticalStrut(10));

        JPanel filaPlacas = new JPanel(new GridLayout(1, 2, 12, 0));
        filaPlacas.setOpaque(false);
        filaPlacas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        spnCantidadPlacas.setFont(new Font("SansSerif", Font.BOLD, 15));
        filaPlacas.add(crearComponenteEtiquetado("Cantidad de placas", spnCantidadPlacas));
        filaPlacas.add(crearComboEtiquetado("Editar placa", cmbPlacaActual));

        tarjeta.add(filaPlacas);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(crearCampoEtiquetado("Tiempo de impresión de esta placa (min)", txtMinutosImpresion));
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(crearComboEtiquetado("Material de esta placa", cmbMaterial));
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(crearCampoEtiquetado("Peso de esta placa (gramos)", txtGramosPieza));
        tarjeta.add(Box.createVerticalStrut(10));

        JPanel filaCheck = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filaCheck.setOpaque(false);
        filaCheck.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JLabel lblCheck = new JLabel("Se cobra filamento en esta placa");
        lblCheck.setFont(new Font("SansSerif", Font.PLAIN, 16));
        lblCheck.setForeground(Color.BLACK);

        chkCobrarFilamento.setOpaque(false);
        chkCobrarFilamento.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        filaCheck.add(lblCheck);
        filaCheck.add(chkCobrarFilamento);
        tarjeta.add(filaCheck);
        tarjeta.add(Box.createVerticalStrut(12));

        JPanel filaBotones = new JPanel(new GridLayout(1, 2, 18, 0));
        filaBotones.setOpaque(false);
        filaBotones.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JButton btnCotizar = crearBotonPildora("Cotizar", Color.WHITE, Color.BLACK);
        JButton btnRegistrar = crearBotonPildora("Registrar", DORADO_BOTON, Color.WHITE);

        btnCotizar.addActionListener(e -> cotizarPedido());
        btnRegistrar.addActionListener(e -> registrarPedido());

        filaBotones.add(btnCotizar);
        filaBotones.add(btnRegistrar);
        tarjeta.add(filaBotones);

        return tarjeta;
    }

    private JPanel crearComponenteEtiquetado(String etiqueta, JComponent comp) {
        JPanel bloque = new JPanel(new BorderLayout(0, 4));
        bloque.setOpaque(false);
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lbl.setForeground(Color.BLACK);
        comp.setPreferredSize(new Dimension(0, 36));
        bloque.add(lbl, BorderLayout.NORTH);
        bloque.add(comp, BorderLayout.CENTER);
        return bloque;
    }

    private JPanel crearCampoEtiquetado(String etiqueta, JTextField campo) {
        JPanel bloque = new JPanel(new BorderLayout(0, 4));
        bloque.setOpaque(false);
        bloque.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lbl.setForeground(Color.BLACK);

        campo.setFont(new Font("SansSerif", Font.PLAIN, 15));
        campo.setBackground(Color.WHITE);
        campo.setForeground(Color.BLACK);
        campo.setBorder(new BordeCampoRedondeado(BORDE_DORADO, 20, 2));
        campo.setPreferredSize(new Dimension(0, 36));

        bloque.add(lbl, BorderLayout.NORTH);
        bloque.add(campo, BorderLayout.CENTER);
        return bloque;
    }

    private JPanel crearComboEtiquetado(String etiqueta, JComboBox<?> combo) {
        JPanel bloque = new JPanel(new BorderLayout(0, 4));
        bloque.setOpaque(false);
        bloque.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));

        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lbl.setForeground(Color.BLACK);

        combo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        combo.setBackground(Color.WHITE);
        combo.setForeground(Color.BLACK);
        combo.setBorder(BorderFactory.createLineBorder(BORDE_DORADO, 2, true));
        combo.setPreferredSize(new Dimension(0, 36));

        bloque.add(lbl, BorderLayout.NORTH);
        bloque.add(combo, BorderLayout.CENTER);
        return bloque;
    }

    private JPanel construirTarjetaDesglose() {
        TarjetaRedondeada tarjeta = new TarjetaRedondeada(FONDO_LILA, null, 28, 0);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBorder(BorderFactory.createEmptyBorder(22, 34, 22, 34));

        JLabel titulo = new JLabel("Desglose del costo", JLabel.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        titulo.setForeground(Color.BLACK);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        tarjeta.add(titulo);

        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(crearLineaAzul());
        tarjeta.add(Box.createVerticalStrut(14));

        tarjeta.add(crearFilaCosto("Consumo de luz", lblCostoEnergia));
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(crearFilaCosto("Filamento (todas las placas)", lblCostoFilamento));
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(crearFilaCosto("Desgaste de maquina", lblCostoDesgaste));
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(crearFilaCosto("Mano de obra", lblCostoManoObra));
        tarjeta.add(Box.createVerticalStrut(12));
        tarjeta.add(crearFilaCosto("Recargo por volumen", lblCostoRecargo));

        tarjeta.add(Box.createVerticalGlue());
        tarjeta.add(crearLineaAzul());
        tarjeta.add(Box.createVerticalStrut(14));

        JPanel filaTotal = new JPanel(new BorderLayout(12, 0));
        filaTotal.setOpaque(false);
        filaTotal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JLabel lblTituloTotal = new JLabel("TOTAL A PAGAR:");
        lblTituloTotal.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTituloTotal.setForeground(Color.BLACK);

        lblTotalPagar.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTotalPagar.setForeground(Color.WHITE);
        lblTotalPagar.setHorizontalAlignment(JLabel.CENTER);

        PildoraValor badgeTotal = new PildoraValor(AZUL_MARINO, lblTotalPagar);
        badgeTotal.setPreferredSize(new Dimension(170, 42));

        filaTotal.add(lblTituloTotal, BorderLayout.WEST);
        filaTotal.add(badgeTotal, BorderLayout.EAST);
        tarjeta.add(filaTotal);

        return tarjeta;
    }

    private JPanel crearFilaCosto(String concepto, JLabel valorLabel) {
        JPanel fila = new JPanel(new GridBagLayout());
        fila.setOpaque(false);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel lblConcepto = new JLabel(concepto);
        lblConcepto.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblConcepto.setForeground(Color.BLACK);

        JLabel lblPuntos = new JLabel("....................");
        lblPuntos.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblPuntos.setForeground(Color.BLACK);

        valorLabel.setFont(new Font("SansSerif", Font.PLAIN, 19));
        valorLabel.setForeground(Color.BLACK);
        valorLabel.setHorizontalAlignment(JLabel.RIGHT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 4);
        gbc.anchor = GridBagConstraints.WEST;
        fila.add(lblConcepto, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        fila.add(lblPuntos, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.insets = new Insets(0, 4, 0, 0);
        gbc.anchor = GridBagConstraints.EAST;
        fila.add(valorLabel, gbc);

        return fila;
    }

    private JPanel crearLineaAzul() {
        JPanel linea = new JPanel();
        linea.setBackground(AZUL_MARINO);
        linea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        linea.setPreferredSize(new Dimension(0, 2));
        return linea;
    }

    private JButton crearBotonPildora(String texto, Color fondo, Color textoColor) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("SansSerif", Font.BOLD, 17));
        btn.setForeground(textoColor);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private List<Placa> construirListaPlacas() throws OperacionInvalidaException {
        guardarConfigPlacaActual();
        List<Placa> lista = new ArrayList<>();
        for (int i = 0; i < configsPlacas.size(); i++) {
            ConfigPlaca cfg = configsPlacas.get(i);
            int minutos;
            double gramos;
            try {
                minutos = Integer.parseInt(cfg.minutosTexto);
            } catch (NumberFormatException ex) {
                throw new OperacionInvalidaException("Ingrese un tiempo entero valido en la Placa #" + (i + 1) + ".");
            }
            try {
                gramos = Double.parseDouble(cfg.gramosTexto.replace(',', '.'));
            } catch (NumberFormatException ex) {
                throw new OperacionInvalidaException("Ingrese un peso numerico valido en la Placa #" + (i + 1) + ".");
            }
            lista.add(new Placa(i + 1, minutos, gramos, cfg.cobrarFilamento, cfg.material));
        }
        return lista;
    }

    private void cotizarPedido() {
        try {
            List<Placa> placas = construirListaPlacas();
            Pedido borrador = crearPedido.validarYCalcular(placas);
            mostrarDesglose(borrador);
        } catch (OperacionInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void registrarPedido() {
        try {
            List<Placa> placas = construirListaPlacas();
            Pedido registrado = crearPedido.registrarPedido(placas);
            mostrarDesglose(registrado);
            if (onPedidoRegistrado != null) {
                onPedidoRegistrado.run();
            }
            JOptionPane.showMessageDialog(this, "Pedido " + registrado.getId() + " registrado con " + placas.size() + " placa(s) (" + registrado.getMinutosImpresion() + " min totales).", "Pedido registrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (OperacionInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void mostrarDesglose(Pedido p) {
        lblCostoEnergia.setText("$" + Math.round(p.getCostoEnergia()));
        lblCostoFilamento.setText("$" + Math.round(p.getCostoTotalFilamento()));
        lblCostoDesgaste.setText("$" + Math.round(p.getCostoTotalDesgaste()));
        lblCostoManoObra.setText("$" + Math.round(p.getCostoManoObra()));
        lblCostoRecargo.setText("$" + Math.round(p.getRecargoPorVolumen()));
        lblTotalPagar.setText(formatearPesos(p.getTotalRedondeado()));
    }

    static String formatearPesos(double valor) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.of("es", "CO"));
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("$#,##0", simbolos);
        return formato.format(Math.round(valor));
    }

    public void refrescarListaPedidos() {
        lblCostoEnergia.setText("$0");
        lblCostoFilamento.setText("$0");
        lblCostoDesgaste.setText("$0");
        lblCostoManoObra.setText("$0");
        lblCostoRecargo.setText("$0");
        lblTotalPagar.setText("$0");
    }

    static class TarjetaRedondeada extends JPanel {
        private final Color fondo;
        private final Color borde;
        private final int arco;
        private final int grosorBorde;

        TarjetaRedondeada(Color fondo, Color borde, int arco, int grosorBorde) {
            this.fondo = fondo;
            this.borde = borde;
            this.arco = arco;
            this.grosorBorde = grosorBorde;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), arco, arco);
            if (borde != null && grosorBorde > 0) {
                g2.setColor(borde);
                g2.setStroke(new java.awt.BasicStroke(grosorBorde));
                g2.drawRoundRect(grosorBorde / 2, grosorBorde / 2,
                        getWidth() - grosorBorde, getHeight() - grosorBorde, arco, arco);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class PildoraValor extends JPanel {
        private final Color fondo;

        PildoraValor(Color fondo, JComponent contenido) {
            this.fondo = fondo;
            setOpaque(false);
            setLayout(new BorderLayout());
            add(contenido, BorderLayout.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    static class BordeCampoRedondeado extends javax.swing.border.AbstractBorder {
        private final Color color;
        private final int arco;
        private final int grosor;

        BordeCampoRedondeado(Color color, int arco, int grosor) {
            this.color = color;
            this.arco = arco;
            this.grosor = grosor;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new java.awt.BasicStroke(grosor));
            g2.drawRoundRect(x + 1, y + 1, width - 2, height - 2, arco, arco);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 12, 4, 12);
        }
    }
}