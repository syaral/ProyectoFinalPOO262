package interfaz;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import modelo.Material;
import servicio.Catalogo;
import servicio.ResumenDia;

public class PanelCatalogoResumen extends JPanel {
    private final Catalogo catalogo;
    private final ResumenDia resumenDia;

    private final JTextField txtBuscar = new JTextField();
    private final DefaultTableModel modeloMateriales;
    private final JTable tablaMateriales;

    private final JLabel lblTotalPedidos = new JLabel();
    private final JLabel lblTotalIngresos = new JLabel();
    private final JLabel lblPromedio = new JLabel();

    public PanelCatalogoResumen(Catalogo catalogo, ResumenDia resumenDia) {
        this.catalogo = catalogo;
        this.resumenDia = resumenDia;

        this.modeloMateriales = new DefaultTableModel(
                new Object[]{"Codigo", "Nombre", "Tipo", "$/Gramo", "Caracteristicas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tablaMateriales = new JTable(modeloMateriales);

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        construirBuscadorYTabla();
        construirResumenInferior();
        conectarBusquedaEnVivo();
        filtrarTabla();
        refrescarResumen();
    }

    private void construirBuscadorYTabla() {
        JPanel norte = new JPanel(new BorderLayout(8, 0));
        norte.setBorder(BorderFactory.createTitledBorder("Buscar material por nombre o tipo"));
        norte.add(new JLabel("Buscar: "), BorderLayout.WEST);
        norte.add(txtBuscar, BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createTitledBorder("Catalogo de materiales"));
        centro.add(new JScrollPane(tablaMateriales), BorderLayout.CENTER);

        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
    }

    private void construirResumenInferior() {
        JPanel sur = new JPanel(new GridLayout(1, 3, 10, 0));
        sur.setBorder(BorderFactory.createTitledBorder("Resumen del dia"));
        sur.add(lblTotalPedidos);
        sur.add(lblTotalIngresos);
        sur.add(lblPromedio);
        add(sur, BorderLayout.SOUTH);
    }

    private void conectarBusquedaEnVivo() {
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrarTabla();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrarTabla();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrarTabla();
            }
        });
    }

    private void filtrarTabla() {
        modeloMateriales.setRowCount(0);
        List<Material> resultados = catalogo.buscarPorNombre(txtBuscar.getText());
        for (Material m : resultados) {
            modeloMateriales.addRow(new Object[]{
                    m.getCodigo(), m.getNombre(), m.getTipoMaterial(),
                    String.format("$%.0f", m.getPrecioPorGramo()), m.getCaracteristicas()
            });
        }
    }

    public void refrescarResumen() {
        lblTotalPedidos.setText("Pedidos atendidos: " + resumenDia.getPedidosAtendidos());
        lblTotalIngresos.setText(String.format("Vendido (redondeado): $%.0f", resumenDia.getTotalVendido()));
        lblPromedio.setText(String.format("Ticket promedio: $%.0f", resumenDia.getTicketPromedio()));
    }
}
