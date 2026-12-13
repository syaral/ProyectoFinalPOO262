package interfaz;

import excepciones.OperacionInvalidaException;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import persistencia.GestorArchivos;
import servicio.Agenda;
import servicio.Catalogo;
import servicio.CrearPedido;
import servicio.ResumenDia;

public class VentanaPrincipal extends JFrame {
    public static final Color AZUL_OSCURO = new Color(7, 26, 74);
    public static final Color AZUL_PESTANA = new Color(24, 44, 92);
    public static final Color GRIS_FONDO = new Color(230, 232, 236);
    public static final Color BLANCO_PURO = Color.WHITE;

    private static final String VISTA_PEDIDOS = "PEDIDOS";
    private static final String VISTA_RESUMEN = "RESUMEN";
    private static final String VISTA_CATALOGO = "CATALOGO";
    private static final String VISTA_AGENDA = "AGENDA";

    private final CrearPedido crearPedido;
    private final ResumenDia resumenDia;
    private final Catalogo catalogo;
    private final Agenda agenda;
    private final GestorArchivos gestorArchivos;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelVistas = new JPanel(cardLayout);

    private final JButton btnTabPedidos = crearBotonPestana("Pedidos");
    private final JButton btnTabResumen = crearBotonPestana("Resumen del día");
    private final JButton btnTabCatalogo = crearBotonPestana("Catálogo");
    private final JButton btnTabAgenda = crearBotonPestana("Agenda");

    private final PanelPedidos panelPedidos;
    private final PanelCatalogoResumen panelResumenCatalogo;
    private final PanelAgenda panelAgenda;

    private String vistaActual = VISTA_PEDIDOS;

    public VentanaPrincipal(CrearPedido crearPedido, ResumenDia resumenDia,
                            Catalogo catalogo, Agenda agenda, GestorArchivos gestorArchivos) {
        super("Kantan Print");
        this.crearPedido = crearPedido;
        this.resumenDia = resumenDia;
        this.catalogo = catalogo;
        this.agenda = agenda;
        this.gestorArchivos = gestorArchivos;

        this.panelPedidos = new PanelPedidos(crearPedido, catalogo, this::refrescarTodoYGuardar);
        this.panelResumenCatalogo = new PanelCatalogoResumen(catalogo, resumenDia, crearPedido);
        this.panelAgenda = new PanelAgenda(agenda, crearPedido, this::refrescarTodoYGuardar);

        configurarVentana();
        construirLayout();
        seleccionarVista(VISTA_PEDIDOS);
        refrescarVistas();
    }

    private void configurarVentana() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1120, 680);
        setMinimumSize(new Dimension(960, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(GRIS_FONDO);
        setLayout(new BorderLayout());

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
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(AZUL_OSCURO);

        JPanel filaMarca = new JPanel(new BorderLayout());
        filaMarca.setBackground(AZUL_OSCURO);
        filaMarca.setBorder(BorderFactory.createEmptyBorder(6, 12, 4, 12));

        JLabel lblMarca = new JLabel("Kantan Print");
        lblMarca.setForeground(BLANCO_PURO);
        lblMarca.setFont(new Font("SansSerif", Font.PLAIN, 13));
        filaMarca.add(lblMarca, BorderLayout.WEST);

        JPanel botonesTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botonesTop.setOpaque(false);

        JButton btnLimpiar = new JButton("Limpiar historial");
        btnLimpiar.setBackground(new Color(165, 42, 42));
        btnLimpiar.setForeground(BLANCO_PURO);
        btnLimpiar.setFocusPainted(false);
        btnLimpiar.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        btnLimpiar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLimpiar.addActionListener(e -> limpiarTodoElHistorial());

        JButton btnGuardarRapido = new JButton("Guardar");
        btnGuardarRapido.setBackground(AZUL_PESTANA);
        btnGuardarRapido.setForeground(BLANCO_PURO);
        btnGuardarRapido.setFocusPainted(false);
        btnGuardarRapido.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        btnGuardarRapido.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnGuardarRapido.addActionListener(e -> guardarConAviso());

        botonesTop.add(btnLimpiar);
        botonesTop.add(btnGuardarRapido);
        filaMarca.add(botonesTop, BorderLayout.EAST);

        JPanel filaPestanas = new JPanel(new BorderLayout());
        filaPestanas.setBackground(AZUL_PESTANA);
        filaPestanas.setPreferredSize(new Dimension(0, 44));

        JPanel grupoPestanas = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        grupoPestanas.setBackground(AZUL_PESTANA);

        btnTabPedidos.addActionListener(e -> seleccionarVista(VISTA_PEDIDOS));
        btnTabResumen.addActionListener(e -> seleccionarVista(VISTA_RESUMEN));
        btnTabCatalogo.addActionListener(e -> seleccionarVista(VISTA_CATALOGO));
        btnTabAgenda.addActionListener(e -> seleccionarVista(VISTA_AGENDA));

        grupoPestanas.add(btnTabPedidos);
        grupoPestanas.add(agregarSeparador());
        grupoPestanas.add(btnTabResumen);
        grupoPestanas.add(agregarSeparador());
        grupoPestanas.add(btnTabCatalogo);
        grupoPestanas.add(agregarSeparador());
        grupoPestanas.add(btnTabAgenda);

        filaPestanas.add(grupoPestanas, BorderLayout.CENTER);

        barraSuperior.add(filaMarca, BorderLayout.NORTH);
        barraSuperior.add(filaPestanas, BorderLayout.SOUTH);
        add(barraSuperior, BorderLayout.NORTH);

        panelVistas.setBackground(GRIS_FONDO);
        panelVistas.add(panelPedidos, VISTA_PEDIDOS);
        panelVistas.add(panelResumenCatalogo.getVistaResumenDia(), VISTA_RESUMEN);
        panelVistas.add(panelResumenCatalogo.getVistaCatalogo(), VISTA_CATALOGO);
        panelVistas.add(panelAgenda, VISTA_AGENDA);

        add(panelVistas, BorderLayout.CENTER);
    }

    private JButton crearBotonPestana(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(245, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JLabel agregarSeparador() {
        JLabel sep = new JLabel("|", JLabel.CENTER);
        sep.setForeground(new Color(140, 155, 190));
        sep.setFont(new Font("SansSerif", Font.PLAIN, 18));
        sep.setPreferredSize(new Dimension(12, 44));
        return sep;
    }

    private void seleccionarVista(String vista) {
        this.vistaActual = vista;
        cardLayout.show(panelVistas, vista);
        actualizarEstilosPestanas();
    }

    private void actualizarEstilosPestanas() {
        estilizarPestana(btnTabPedidos, VISTA_PEDIDOS.equals(vistaActual));
        estilizarPestana(btnTabResumen, VISTA_RESUMEN.equals(vistaActual));
        estilizarPestana(btnTabCatalogo, VISTA_CATALOGO.equals(vistaActual));
        estilizarPestana(btnTabAgenda, VISTA_AGENDA.equals(vistaActual));
    }

    private void estilizarPestana(JButton boton, boolean activa) {
        if (activa) {
            boton.setBackground(BLANCO_PURO);
            boton.setForeground(AZUL_OSCURO);
            boton.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, AZUL_OSCURO));
        } else {
            boton.setBackground(AZUL_PESTANA);
            boton.setForeground(BLANCO_PURO);
            boton.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        }
    }

    public void refrescarVistas() {
        panelPedidos.refrescarListaPedidos();
        panelAgenda.refrescarTodo();
        panelResumenCatalogo.refrescarResumen();
    }

    private void refrescarTodoYGuardar() {
        refrescarVistas();
        guardarSilencioso();
    }

    private void limpiarTodoElHistorial() {
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "¿Seguro que deseas borrar todos los pedidos registrados y liberar toda la agenda?",
                "Confirmar limpieza de historial",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (opcion == JOptionPane.YES_OPTION) {
            crearPedido.limpiarHistorial();
            agenda.liberarTodo();
            refrescarTodoYGuardar();
            JOptionPane.showMessageDialog(this, "Historial limpiado correctamente.", "Historial", JOptionPane.INFORMATION_MESSAGE);
        }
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