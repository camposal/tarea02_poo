package envios;

import clientes.Cliente;

public class EnvioUrgente extends Envio implements Prioritario {

    private static final double PESO_MAXIMO_KG = 20.0;
    private static final int PLAZO_BASE_DIAS = 1;
    private static final int NIVEL_PRIORIDAD = 1;
    private static final double SUPLEMENTO_URGENCIA = 8.50;
    private static final double FACTOR_URGENCIA = 0.25;

    public EnvioUrgente(
            Cliente cliente,
            double pesoKg,
            Dimensiones dimensiones,
            String origen,
            String destino) {
        super(cliente, pesoKg, dimensiones, origen, destino, PESO_MAXIMO_KG, "URGENTE");
    }

    @Override
    public int getPlazoBaseDias() {
        return PLAZO_BASE_DIAS;
    }

    @Override
    protected double calcularCosteEspecifico() {
        return redondear(SUPLEMENTO_URGENCIA + (calcularCosteBase() * FACTOR_URGENCIA));
    }

    @Override
    public int getNivelPrioridad() {
        return NIVEL_PRIORIDAD;
    }

    @Override
    public boolean tieneEntregaGarantizada() {
        return true;
    }
}
