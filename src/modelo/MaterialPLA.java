package modelo;

public class MaterialPLA extends Material {
    public MaterialPLA(String codigo, String nombre) {
        super(codigo, nombre, 100.0);
    }

    @Override
    public String getTipoMaterial() { return "PLA"; }

    @Override
    public String getCaracteristicas() {
        return "Facil impresion, baja deformacion, ideal para prototipos y figuras.";
    }
}
