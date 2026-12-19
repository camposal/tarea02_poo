package envios;

import clientes.Cliente;

public class EnvioEstandar extends Envio {

    private static final double PESO_MAXIMO_KG = 30.0;
    private static final int PLAZO_BASE_DIAS = 3;
    private static final double TARIFA_FIJA_GESTION = 2.00;

    public EnvioEstandar(
            Cliente cliente,
            double pesoKg,
            Dimensiones dimensiones,
            String origen,
            String destino) {
        super(cliente, pesoKg, dimensiones, origen, destino, PESO_MAXIMO_KG, "ESTANDAR");
    }

    @Override
    public int getPlazoBaseDias() {
        return PLAZO_BASE_DIAS;
    }

    @Override
    protected double calcularCosteEspecifico() {
        return TARIFA_FIJA_GESTION;
    }
}
