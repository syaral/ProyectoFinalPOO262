package interfaz;

import excepciones.OperacionInvalidaException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import modelo.Material;
import modelo.Pedido;
import servicio.Catalogo;
import servicio.CrearPedido;

public class PanelPedidos extends JPanel {
    private final CrearPedido crearPedido;
    private final Catalogo catalogo;
    private final Runnable onPedidoRegistrado;

    private final JSpinner spnPlacas = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JSpinner spnMinutos = new JSpinner(new SpinnerNumberModel(60, 1, 10000, 15));
    private final JCheckBox chkCobrarFilamento = new JCheckBox("Cobrar filamento", true);
    private final JComboBox<Material> cmbMaterial = new JComboBox<>();
    private final JSpinner spnGramos = new JSpinner(new SpinnerNumberModel(50.0, 0.5, 750.0, 5.0));

    private final JTextArea txtDesglose = new JTextArea(7, 36);
    private final DefaultTableModel modeloTabla;
    private final JTable tablaPedidos;

    public PanelPedidos(CrearPedido crearPedido, Catalogo catalogo, Runnable onPedidoRegistrado) {
        this.crearPedido = crearPedido;
        this.catalogo = catalogo;
        this.onPedidoRegistrado = onPedidoRegistrado;

        this.modeloTabla = new DefaultTableModel(
                new Object[]{"ID", "Placas", "Minutos", "Filamento", "Total ($)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        this.tablaPedidos = new JTable(modeloTabla);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        cargarMateriales();
        construirFormularioIzquierdo();
        construirPanelDerecho();
        chkCobrarFilamento.addActionListener(e -> cmbMaterial.setEnabled(chkCobrarFilamento.isSelected()));
        refrescarListaPedidos();
    }

    private void cargarMateriales() {
        cmbMaterial.removeAllItems();
        for (Material m : catalogo.getMateriales()) {
            cmbMaterial.addItem(m);
        }
    }

    private void construirFormularioIzquierdo() {
        JPanel contenedorIzq = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del pedido"));

        form.add(new JLabel("Cantidad de placas (1-100):"));
        form.add(spnPlacas);
        form.add(new JLabel("Tiempo impresion (min, 1-10000):"));
        form.add(spnMinutos);
        form.add(new JLabel("Filamento:"));
        form.add(chkCobrarFilamento);
        form.add(new JLabel("Material:"));
        form.add(cmbMaterial);
        form.add(new JLabel("Gramos por placa (0-750 g):"));
        form.add(spnGramos);

        JButton btnCotizar = new JButton("Cotizar");
        JButton btnRegistrar = new JButton("Registrar pedido");
        btnCotizar.addActionListener(e -> cotizarPedido());
        btnRegistrar.addActionListener(e -> registrarPedido());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.add(btnCotizar);
        botones.add(btnRegistrar);
        form.add(new JLabel());
        form.add(botones);

        txtDesglose.setEditable(false);
        txtDesglose.setLineWrap(true);
        txtDesglose.setWrapStyleWord(true);
        JPanel panelDesglose = new JPanel(new BorderLayout());
        panelDesglose.setBorder(BorderFactory.createTitledBorder("Desglose de costos"));
        panelDesglose.add(new JScrollPane(txtDesglose), BorderLayout.CENTER);

        contenedorIzq.add(form, BorderLayout.NORTH);
        contenedorIzq.add(panelDesglose, BorderLayout.CENTER);
        add(contenedorIzq, BorderLayout.WEST);
    }

    private void construirPanelDerecho() {
        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBorder(BorderFactory.createTitledBorder("Pedidos registrados"));
        panelTabla.add(new JScrollPane(tablaPedidos), BorderLayout.CENTER);
        add(panelTabla, BorderLayout.CENTER);
    }

    private void cotizarPedido() {
        try {
            Pedido borrador = crearPedido.validarYCalcular(
                    (Integer) spnPlacas.getValue(),
                    (Integer) spnMinutos.getValue(),
                    chkCobrarFilamento.isSelected(),
                    (Material) cmbMaterial.getSelectedItem(),
                    ((Double) spnGramos.getValue()));
            txtDesglose.setText(formatearDesglose(borrador));
        } catch (OperacionInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void registrarPedido() {
        try {
            Pedido registrado = crearPedido.registrarPedido(
                    (Integer) spnPlacas.getValue(),
                    (Integer) spnMinutos.getValue(),
                    chkCobrarFilamento.isSelected(),
                    (Material) cmbMaterial.getSelectedItem(),
                    ((Double) spnGramos.getValue()));
            txtDesglose.setText(formatearDesglose(registrado));
            if (onPedidoRegistrado != null) onPedidoRegistrado.run();
        } catch (OperacionInvalidaException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validacion", JOptionPane.WARNING_MESSAGE);
        }
    }

    private String formatearDesglose(Pedido p) {
        return String.format(
                "Pedido: %s%nEnergia: $%.0f%nFilamento: $%.0f%nDesgaste placas: $%.0f%nMano de obra: $%.0f%nRecargo (cada 10 placas): $%.0f%nSubtotal: $%.0f | Total (centena): $%.0f",
                p.getId(), p.getCostoEnergia(), p.getPlacas().getCostoFilamento(),
                p.getPlacas().getCostoDesgaste(), p.getCostoManoObra(),
                p.getPlacas().getRecargoPorVolumen(), p.getSubtotalSinRedondeo(), p.getTotalRedondeado());
    }

    public void refrescarListaPedidos() {
        modeloTabla.setRowCount(0);
        for (Pedido p : crearPedido.getPedidos()) {
            String fil = p.getPlacas().isCobrarFilamento() && p.getPlacas().getMaterial() != null
                    ? p.getPlacas().getMaterial().getTipoMaterial() : "No";
            modeloTabla.addRow(new Object[]{
                    p.getId(), p.getPlacas().getCantidad(), p.getMinutosImpresion(),
                    fil, String.format("$%.0f", p.getTotalRedondeado())
            });
        }
    }
}
