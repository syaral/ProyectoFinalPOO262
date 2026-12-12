package modelo;

public class MaterialTPU extends Material {
    public MaterialTPU(String codigo, String nombre) {
        super(codigo, nombre, 200.0);
    }

    @Override
    public String getTipoMaterial() { return "TPU"; }

    @Override
    public String getCaracteristicas() {
        return "Material flexible y elastico para piezas amortiguadoras o sellos.";
    }
}
