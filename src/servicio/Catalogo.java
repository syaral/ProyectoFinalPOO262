package serivicio;

import excepciones.OperacionInvalidaException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import modelo.Material;
import modelo.MaterialPETG;
import modelo.MaterialPLA;
import modelo.MaterialTPU;

public class Catalogo {
    private final List<Material> materiales = new ArrayList<>();
    private final Map<String, Material> indicePorCodigo = new HashMap<>();

    public Catalogo() {
        registrarMaterialInicial(new MaterialPLA("PLA-01", "PLA Basico Blanco"));
        registrarMaterialInicial(new MaterialPLA("PLA-02", "PLA Silk Dorado"));
        registrarMaterialInicial(new MaterialPETG("PETG-01", "PETG Estructural Negro"));
        registrarMaterialInicial(new MaterialPETG("PETG-02", "PETG Traslucido Azul"));
        registrarMaterialInicial(new MaterialTPU("TPU-01", "TPU Flexible 95A"));
    }

    private void registrarMaterialInicial(Material material) {
        materiales.add(material);
        indicePorCodigo.put(material.getCodigo().toUpperCase(Locale.ROOT), material);
    }

    public List<Material> getMateriales() {
        return Collections.unmodifiableList(materiales);
    }

    public Material buscarPorCodigo(String codigo) throws OperacionInvalidaException {
        if (codigo == null || codigo.isBlank()) {
            throw new OperacionInvalidaException("Debe seleccionar un material valido.");
        }
        Material encontrado = indicePorCodigo.get(codigo.trim().toUpperCase(Locale.ROOT));
        if (encontrado == null) {
            throw new OperacionInvalidaException("No se encontro el material con codigo: " + codigo);
        }
        return encontrado;
    }

    public List<Material> buscarPorNombre(String consulta) {
        String filtro = consulta == null ? "" : consulta.trim().toLowerCase(Locale.ROOT);
        if (filtro.isEmpty()) {
            return new ArrayList<>(materiales);
        }
        return materiales.stream()
                .filter(m -> m.getNombre().toLowerCase(Locale.ROOT).contains(filtro)
                        || m.getTipoMaterial().toLowerCase(Locale.ROOT).contains(filtro))
                .sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
                .collect(Collectors.toList());
    }
}