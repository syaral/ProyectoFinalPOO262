package persistencia;

import excepciones.OperacionInvalidaException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import modelo.Energia;
import modelo.Material;
import modelo.MaterialPETG;
import modelo.MaterialPLA;
import modelo.MaterialTPU;
import modelo.Pedido;
import modelo.Placas;
import modelo.Turno;
import servicio.Agenda;
import servicio.Catalogo;
import servicio.CrearPedido;

public class GestorArchivos {
    private final Path carpetaDatos;
    private final Path archivoPedidos;
    private final Path archivoAgenda;

    public GestorArchivos() {
        this(Paths.get("datos"));
    }

    public GestorArchivos(Path carpetaDatos) {
        this.carpetaDatos = carpetaDatos;
        this.archivoPedidos = carpetaDatos.resolve("pedidos.csv");
        this.archivoAgenda = carpetaDatos.resolve("agenda.csv");
    }

    public void guardarTodo(CrearPedido crearPedido, Agenda agenda) throws IOException {
        Files.createDirectories(carpetaDatos);
        guardarPedidos(crearPedido);
        guardarAgenda(agenda);
    }

    private void guardarPedidos(CrearPedido crearPedido) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(archivoPedidos, StandardCharsets.UTF_8)) {
            writer.write("id;minutos;placas;gramosPorPlaca;cobrarFilamento;tipoMaterial;codigoMaterial;nombreMaterial;subtotal;total");
            writer.newLine();
            for (Pedido p : crearPedido.getPedidos()) {
                Placas pl = p.getPlacas();
                Material mat = pl.getMaterial();
                String tipo = mat != null ? mat.getTipoMaterial() : "PLA";
                String codigo = mat != null ? mat.getCodigo() : "PLA-01";
                String nombre = mat != null ? mat.getNombre().replace(";", ",") : "PLA Basico";
                writer.write(String.join(";",
                        escapar(p.getId()),
                        String.valueOf(p.getMinutosImpresion()),
                        String.valueOf(pl.getCantidad()),
                        String.valueOf(pl.getGramosPorPlaca()),
                        String.valueOf(pl.isCobrarFilamento()),
                        escapar(tipo),
                        escapar(codigo),
                        escapar(nombre),
                        String.valueOf(p.getSubtotalSinRedondeo()),
                        String.valueOf(p.getTotalRedondeado())));
                writer.newLine();
            }
        }
    }

    private void guardarAgenda(Agenda agenda) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(archivoAgenda, StandardCharsets.UTF_8)) {
            writer.write("fila;columna;estado;pedidoId");
            writer.newLine();
            for (int f = 0; f < Agenda.FILAS; f++) {
                for (int c = 0; c < Agenda.COLUMNAS; c++) {
                    try {
                        Turno t = agenda.getTurno(f, c);
                        String pedId = t.getPedidoId() == null ? "" : t.getPedidoId();
                        writer.write(f + ";" + c + ";" + t.getEstado().name() + ";" + escapar(pedId));
                        writer.newLine();
                    } catch (OperacionInvalidaException ignored) {
                    }
                }
            }
        }
    }

    public void cargarTodo(CrearPedido crearPedido, Agenda agenda, Catalogo catalogo)
            throws IOException, OperacionInvalidaException {
        if (!Files.exists(carpetaDatos)) {
            Files.createDirectories(carpetaDatos);
        }
        if (Files.exists(archivoPedidos)) {
            cargarPedidos(crearPedido, catalogo);
        }
        if (Files.exists(archivoAgenda)) {
            cargarAgenda(agenda);
        }
    }

    private void cargarPedidos(CrearPedido crearPedido, Catalogo catalogo)
            throws IOException, OperacionInvalidaException {
        List<Pedido> cargados = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(archivoPedidos, StandardCharsets.UTF_8)) {
            reader.readLine();
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(";", -1);
                if (partes.length < 10) {
                    continue;
                }
                String id = partes[0].trim();
                int minutos = Integer.parseInt(partes[1].trim());
                int cantidadPlacas = Integer.parseInt(partes[2].trim());
                double gramos = Double.parseDouble(partes[3].trim());
                boolean cobrarFilamento = Boolean.parseBoolean(partes[4].trim());
                String tipo = partes[5].trim();
                String codigo = partes[6].trim();
                String nombre = partes[7].trim();
                double subtotal = Double.parseDouble(partes[8].trim());
                double total = Double.parseDouble(partes[9].trim());

                Material material = reconstruirMaterial(catalogo, tipo, codigo, nombre);
                Placas placas = new Placas(cantidadPlacas, gramos, cobrarFilamento, material);
                cargados.add(new Pedido(id, minutos, placas, new Energia(), subtotal, total));
            }
        }
        crearPedido.reemplazarPedidos(cargados);
    }

    private Material reconstruirMaterial(Catalogo catalogo, String tipo, String codigo, String nombre) {
        try {
            return catalogo.buscarPorCodigo(codigo);
        } catch (OperacionInvalidaException e) {
            return switch (tipo.toUpperCase()) {
                case "PETG" -> new MaterialPETG(codigo, nombre);
                case "TPU" -> new MaterialTPU(codigo, nombre);
                default -> new MaterialPLA(codigo, nombre);
            };
        }
    }

    private void cargarAgenda(Agenda agenda) throws IOException, OperacionInvalidaException {
        try (BufferedReader reader = Files.newBufferedReader(archivoAgenda, StandardCharsets.UTF_8)) {
            reader.readLine();
            String linea;
            while ((linea = reader.readLine()) != null) {
                if (linea.isBlank()) {
                    continue;
                }
                String[] partes = linea.split(";", -1);
                if (partes.length < 4) {
                    continue;
                }
                int fila = Integer.parseInt(partes[0].trim());
                int columna = Integer.parseInt(partes[1].trim());
                Turno.Estado estado = Turno.Estado.valueOf(partes[2].trim());
                String pedidoId = partes[3].trim();

                Turno turno = agenda.getTurno(fila, columna);
                turno.setEstado(estado);
                turno.setPedidoId(pedidoId.isEmpty() ? null : pedidoId);
            }
        }
    }

    private String escapar(String texto) {
        return texto == null ? "" : texto.replace(";", ",");
    }
}
