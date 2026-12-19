package envios;

import clientes.Cliente;
import utilidades.Validador;

public class EnvioRefrigerado extends Envio implements Refrigerable, Asegurable {

    private static final double PESO_MAXIMO_KG = 25.0;
    private static final int PLAZO_BASE_DIAS = 1;
    private static final double TEMP_MIN_C = -25.0;
    private static final double TEMP_MAX_C = 8.0;
    private static final double SUPLEMENTO_REFRIGERADO = 10.00;
    private static final double SUPLEMENTO_CONGELADO = 16.00;
    private static final double PORCENTAJE_SEGURO = 0.025;
    private static final double PRIMA_MINIMA = 3.50;

    private final double temperaturaObjetivo;
    private final double valorDeclarado;

    public EnvioRefrigerado(
            Cliente cliente,
            double pesoKg,
            Dimensiones dimensiones,
            String origen,
            String destino,
            double temperaturaObjetivo,
            double valorDeclarado) {
        super(cliente, pesoKg, dimensiones, origen, destino, PESO_MAXIMO_KG, "REFRIGERADO");
        this.temperaturaObjetivo = Validador.validarRango(
                temperaturaObjetivo, TEMP_MIN_C, TEMP_MAX_C, "temperatura objetivo (C)");
        this.valorDeclarado = Validador.validarDoublePositivo(valorDeclarado, "valor declarado");
    }

    @Override
    public double getTemperaturaObjetivo() {
        return temperaturaObjetivo;
    }

    @Override
    public boolean requiereVehiculoRefrigerado() {
        return true;
    }

    @Override
    public double getValorDeclarado() {
        return valorDeclarado;
    }

    @Override
    public double calcularPrimaSeguro() {
        return redondear(Math.max(PRIMA_MINIMA, valorDeclarado * PORCENTAJE_SEGURO));
    }

    @Override
    public int getPlazoBaseDias() {
        return PLAZO_BASE_DIAS;
    }

    @Override
    protected double calcularCosteEspecifico() {
        double suplementoFrio = temperaturaObjetivo < 0 ? SUPLEMENTO_CONGELADO : SUPLEMENTO_REFRIGERADO;
        return redondear(suplementoFrio + calcularPrimaSeguro());
    }
}
