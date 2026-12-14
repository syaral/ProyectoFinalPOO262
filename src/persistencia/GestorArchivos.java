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
import modelo.Placa;
import modelo.Turno;
import servicio.Agenda;
import servicio.Catalogo;
import servicio.CrearPedido;

public class GestorArchivos {
    private final Path carpetaDatos;
    private final Path archivoPedidos;
    private final Path archivoAgenda;
//El constructor en caso de no encontrar ruta para los archivos,usara rutas por defecto
    public GestorArchivos() { 
        this(Paths.get("datos"));
    }

    public GestorArchivos(Path carpetaDatos) {
        this.carpetaDatos = carpetaDatos;
        this.archivoPedidos = carpetaDatos.resolve("pedidos.csv");
        this.archivoAgenda = carpetaDatos.resolve("agenda.csv");
    }
//Creacion del directorio final donde se guardara todo
    public void guardarTodo(CrearPedido crearPedido, Agenda agenda) throws IOException {
        Files.createDirectories(carpetaDatos);
        guardarPedidos(crearPedido);
        guardarAgenda(agenda);
    }

    private void guardarPedidos(CrearPedido crearPedido) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(archivoPedidos, StandardCharsets.UTF_8)) {
            //Primera linea
            writer.write("id;minutosTotales;cantidadPlacas;detallePlacas;subtotal;total");
            writer.newLine();
            //Recorre los pedidos y las respectivas placas,recupera sus atributos y si son null,se da uno por default
            for (Pedido p : crearPedido.getPedidos()) {
                List<String> itemsPlacas = new ArrayList<>();
                for (Placa pl : p.getPlacas()) {
                    Material mat = pl.getMaterial();
                    String tipo = mat != null ? mat.getTipoMaterial() : "PLA";
                    String codigo = mat != null ? mat.getCodigo() : "PLA-01";
                    String nombre = mat != null ? escapar(mat.getNombre()).replace("|", " ").replace("~", " ") : "PLA Basico";
                //Agrega a la lista itemsPlacas, una cadena String con los atributos de la placa, separados por ~
                    itemsPlacas.add(pl.getNumeroPlaca() + "~" + pl.getMinutosImpresion() + "~" + pl.getGramos()
                            + "~" + pl.isCobrarFilamento() + "~" + tipo + "~" + codigo + "~" + nombre);
                }
                //Dentro del archivo pedidos.csv se escribe una linea con los atributos del pedido
                writer.write(String.join(";",
                        escapar(p.getId()),
                        String.valueOf(p.getMinutosImpresion()),
                        String.valueOf(p.getCantidadPlacas()),
                        String.join("|", itemsPlacas),
                        String.valueOf(p.getSubtotalSinRedondeo()),
                        String.valueOf(p.getTotalRedondeado())));
                writer.newLine();
            }
        }
    }

    private void guardarAgenda(Agenda agenda) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(archivoAgenda, StandardCharsets.UTF_8)) {
            //La primera escritura corresponde a los encabezados de las columnas del archivo
            writer.write("fila;columna;estado;pedidoId;numeroPlaca");
            writer.newLine();
            //Recorre cada elemento de la agenda
            for (int f = 0; f < Agenda.FILAS; f++) {
                for (int c = 0; c < Agenda.COLUMNAS; c++) {
                    //Dentro de agenda.csv, escribe una linea con los atributos del turno, separados por (;)
                    try {
                        Turno t = agenda.getTurno(f, c);
                        String pedId = t.getPedidoId() == null ? "" : t.getPedidoId();
                        writer.write(f + ";" + c + ";" + t.getEstado().name() + ";" + escapar(pedId) + ";" + t.getNumeroPlaca());
                        writer.newLine();
                    } catch (OperacionInvalidaException ignored) {
                    }
                }
            }
        }
    }

    public void cargarTodo(CrearPedido crearPedido, Agenda agenda, Catalogo catalogo)
            throws IOException, OperacionInvalidaException {
                //Verifica la direccion de almacenamiento, si es necesario la crea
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
            throws IOException {
        List<Pedido> cargados = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(archivoPedidos, StandardCharsets.UTF_8)) {
            //Inicia la lectura de pedidos.csv, la primea linea corresponde a los encabezados
            reader.readLine();
            String linea;
            //Recorre cada linea de pedidos.csv
            while ((linea = reader.readLine()) != null) {
                //Filtra lineas que no sean coherente con el formato de datos
                if (linea.isBlank()) continue;
                String[] partes = linea.split(";", -1);
                if (partes.length < 6) continue;
                //Cada linea corresponde a un pedido, se dividen sus atributos en lista mediante(;)
                //El detalle de las placas, se separa por medio de (|) para obtener cada placa individual
                //La placa individual, divide sus atributos en una lista mediante(~)
            
                String id = partes[0].trim();
                String[] bloquesPlacas = partes[3].split("\\|");
                List<Placa> listaPlacas = new ArrayList<>();

                for (String bloque : bloquesPlacas) {
                    //Recupera los datos de cada placa e instancia el objeto Placa correspondiente
                    String[] datos = bloque.split("~", -1);
                    if (datos.length < 7) continue;
                    int numPlaca = Integer.parseInt(datos[0].trim());
                    int minutosPlaca = Integer.parseInt(datos[1].trim());
                    double gramos = Double.parseDouble(datos[2].trim());
                    boolean cobrar = Boolean.parseBoolean(datos[3].trim());
                    Material mat = reconstruirMaterial(catalogo, datos[4].trim(), datos[5].trim(), datos[6].trim());
                    listaPlacas.add(new Placa(numPlaca, minutosPlaca, gramos, cobrar, mat));
                }
                double subtotal = Double.parseDouble(partes[4].trim());
                double total = Double.parseDouble(partes[5].trim());
                cargados.add(new Pedido(id, listaPlacas, new Energia(), subtotal, total));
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
            //Lee la cada linea de agenda.csv y recupera los atributos de cada turno
        
            while ((linea = reader.readLine()) != null) {

                if (linea.isBlank()) continue;
                String[] partes = linea.split(";", -1);
                if (partes.length < 4) continue;

                int fila = Integer.parseInt(partes[0].trim());
                int columna = Integer.parseInt(partes[1].trim());
                Turno.Estado estado = Turno.Estado.valueOf(partes[2].trim());
                String pedidoId = partes[3].trim();
                int numPlaca = (partes.length >= 5 && !partes[4].trim().isEmpty())
                        ? Integer.parseInt(partes[4].trim()) : 1;

                Turno turno = agenda.getTurno(fila, columna);
                //Actualiza el turno con los datos recuperados del archivo
                turno.setEstado(estado);
                turno.setPedidoId(pedidoId.isEmpty() ? null : pedidoId);
                turno.setNumeroPlaca(pedidoId.isEmpty() ? 0 : numPlaca);
            }
        }
    }

    private String escapar(String texto) {
        return texto == null ? "" : texto.replace(";", ",");
    }
}