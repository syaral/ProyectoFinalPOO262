package modelo;

public class MaterialPETG extends Material {
    public MaterialPETG(String codigo, String nombre) {
        super(codigo, nombre, 150.0);
    }

    @Override
    public String getTipoMaterial() { return "PETG"; }

    @Override
    public String getCaracteristicas() {
        return "Mayor resistencia mecanica y termica que PLA, buena flexibilidad.";
    }
}
