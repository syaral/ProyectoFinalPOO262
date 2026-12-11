%%writefile src/interfaz/VentanaPrincipal.java
package interfaz;

import excepciones.OperacionInvalidaException;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import persistencia.GestorArchivos;
import servicio.Agenda;
import servicio.Catalogo;
import servicio.CrearPedido;
import servicio.ResumenDia;

public class VentanaPrincipal extends JFrame {
    private final CrearPedido crearPedido;
    private final ResumenDia resumenDia;
    private final Catalogo catalogo;
    private final Agenda agenda;
    private final GestorArchivos gestorArchivos;

    private final JLabel lblPedidosAtendidos = new JLabel();
    private final JLabel lblTotalVendido = new JLabel();
    private final JLabel lblTicketPromedio = new JLabel();

    private final PanelPedidos panelPedidos;
    private final PanelAgenda panelAgenda;
    private final PanelCatalogoResumen panelCatalogoResumen;

    public VentanaPrincipal(CrearPedido crearPedido, ResumenDia resumenDia,
                            Catalogo catalogo, Agenda agenda, GestorArchivos gestorArchivos) {
        super("Sistema de Impresion 3D - Entrega Final");
        this.crearPedido = crearPedido;
        this.resumenDia = resumenDia;
        this.catalogo = catalogo;
        this.agenda = agenda;
        this.gestorArchivos = gestorArchivos;

        this.panelPedidos = new PanelPedidos(crearPedido, catalogo, this::refrescarTodoYGuardar);
        this.panelAgenda = new PanelAgenda(agenda, crearPedido, this::refrescarTodoYGuardar);
        this.panelCatalogoResumen = new PanelCatalogoResumen(catalogo, resumenDia);

        configurarVentana();
        construirLayout();
        refrescarVistas();
    }

    private void configurarVentana() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                guardarSilencioso();
                dispose();
                System.exit(0);
            }
        });
    }

    private void construirLayout() {
        JPanel barraSuperior = new JPanel(new BorderLayout(10, 0));
        barraSuperior.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));

        JLabel titulo = new JLabel("Control de Impresion 3D");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        barraSuperior.add(titulo, BorderLayout.WEST);

        JPanel indicadores = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        lblPedidosAtendidos.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTotalVendido.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTicketPromedio.setFont(new Font("SansSerif", Font.PLAIN, 12));
        indicadores.add(lblPedidosAtendidos);
        indicadores.add(lblTotalVendido);
        indicadores.add(lblTicketPromedio);

        JButton btnGuardar = new JButton("Guardar datos");
        btnGuardar.addActionListener(e -> guardarConAviso());
        indicadores.add(btnGuardar);

        barraSuperior.add(indicadores, BorderLayout.EAST);
        add(barraSuperior, BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Pedidos y Cotizacion", panelPedidos);
        pestanas.addTab("Agenda 5x3", panelAgenda);
        pestanas.addTab("Catalogo y Resumen", panelCatalogoResumen);

        JPanel contenedorCentral = new JPanel(new GridLayout(1, 1));
        contenedorCentral.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        contenedorCentral.add(pestanas);
        add(contenedorCentral, BorderLayout.CENTER);
    }

    public void refrescarVistas() {
        lblPedidosAtendidos.setText("Pedidos: " + resumenDia.getPedidosAtendidos());
        lblTotalVendido.setText(String.format("Total vendido: $%.0f", resumenDia.getTotalVendido()));
        lblTicketPromedio.setText(String.format("Promedio: $%.0f", resumenDia.getTicketPromedio()));

        panelPedidos.refrescarListaPedidos();
        panelAgenda.refrescarTodo();
        panelCatalogoResumen.refrescarResumen();
    }

    private void refrescarTodoYGuardar() {
        refrescarVistas();
        guardarSilencioso();
    }

    private void guardarSilencioso() {
        try {
            gestorArchivos.guardarTodo(crearPedido, agenda);
        } catch (IOException ex) {
            mostrarError("Error al guardar archivos en datos/: " + ex.getMessage());
        }
    }

    private void guardarConAviso() {
        try {
            gestorArchivos.guardarTodo(crearPedido, agenda);
            JOptionPane.showMessageDialog(this, "Datos guardados correctamente en la carpeta datos/.",
                    "Persistencia", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            mostrarError("No se pudieron guardar los datos: " + ex.getMessage());
        }
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso / Error", JOptionPane.WARNING_MESSAGE);
    }

    public void mostrarError(OperacionInvalidaException ex) {
        mostrarError(ex.getMessage());
    }
}
