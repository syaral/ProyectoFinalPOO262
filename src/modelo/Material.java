package modelo;

public abstract class Material {
    private final String codigo;
    private final String nombre;
    private final double precioPorGramo;

    // Clase abstracta: no se instancia directamente, define atributos comunes e implementa Cotizable
    protected Material(String codigo, String nombre, double precioPorGramo) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioPorGramo = precioPorGramo;
    }

    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public double getPrecioPorGramo() { return precioPorGramo; }

    public double calcularCostoFilamento(double gramos) {
        return gramos * precioPorGramo;
    }

    public abstract String getTipoMaterial();
    public abstract String getCaracteristicas();

    @Override
    public String toString() {
        return String.format("%s (%s) - $%.0f/g", nombre, getTipoMaterial(), precioPorGramo);
    }
}
