package modelo;
// Clase independiente: encapsula constantes de tarifa eléctrica y calcula el consumo por minutos
public class Energia {
    public static final double POTENCIA_KW = 0.3;
    public static final double TARIFA_POR_KWH = 2000.0;

    public double calcularCosto(int minutosImpresion) {
        double horas = minutosImpresion / 60.0;
        return horas * POTENCIA_KW * TARIFA_POR_KWH;
    }
}
