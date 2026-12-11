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
            Catalogo catalogo = new Catalogo();
            CrearPedido crearPedido = new CrearPedido();
            ResumenDia resumenDia = new ResumenDia(crearPedido);
            Agenda agenda = new Agenda(crearPedido);
            GestorArchivos gestorArchivos = new GestorArchivos();

            VentanaPrincipal ventana = new VentanaPrincipal(
                    crearPedido, resumenDia, catalogo, agenda, gestorArchivos);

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
```[cite: 1]

<FollowUp label="¿Quieres revisar cómo compilar y probar el Main con el resto de clases?" query="Muéstrame cómo compilar y probar Main.java junto con el resto de clases del proyecto."/>
