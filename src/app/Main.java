package app;

import excepciones.OperacionInvalidaException;
import interfaz.VentanaPrincipal;
import java.io.IOException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import persistencia.GestorArchivos;
import servicio.Agenda;
import servicio.Catalogo;
import servicio.CrearPedido;
import servicio.ResumenDia;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { 
            //Uso de lambdas para instaciacion de objetos e inicializacion de ventana principal
            Catalogo catalogo = new Catalogo();
            CrearPedido crearPedido = new CrearPedido();
            ResumenDia resumenDia = new ResumenDia(crearPedido);
            Agenda agenda = new Agenda(crearPedido);
            GestorArchivos gestorArchivos = new GestorArchivos();

            VentanaPrincipal ventana = new VentanaPrincipal(
                    crearPedido, resumenDia, catalogo, agenda, gestorArchivos);
            //Busca archivos previos,si no los encuentra o hay fallas en la carga
            //Controla el fallo por medio de una excepcion en una estructura try-catch
            try {
                gestorArchivos.cargarTodo(crearPedido, agenda, catalogo);
                ventana.refrescarVistas();
            } catch (IOException | OperacionInvalidaException ex) {
                JOptionPane.showMessageDialog(
                        ventana,
                        "No se pudieron cargar algunos datos previos: " + ex.getMessage(),
                        "Advertencia al iniciar",
                        JOptionPane.WARNING_MESSAGE);
            }

            ventana.setVisible(true); 
        });
    }
}