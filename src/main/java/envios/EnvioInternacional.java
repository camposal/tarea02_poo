package envios;

import clientes.Cliente;
import utilidades.Validador;

public class EnvioInternacional extends Envio implements Asegurable {

    private static final double PESO_MAXIMO_KG = 50.0;
    private static final int PLAZO_BASE_DIAS = 5;
    private static final double TASA_ADUANAS = 15.00;
    private static final double PORCENTAJE_SEGURO = 0.02;
    private static final double PRIMA_MINIMA = 3.00;

    private final String paisDestino;
    private final double valorDeclarado;

    public EnvioInternacional(
            Cliente cliente,
            double pesoKg,
            Dimensiones dimensiones,
            String origen,
            String destino,
            String paisDestino,
            double valorDeclarado) {
        super(cliente, pesoKg, dimensiones, origen, destino, PESO_MAXIMO_KG, "INTERNACIONAL");
        String paisValidado = Validador.validarTextoNoVacio(paisDestino, "pais de destino").toUpperCase();
        if (paisValidado.equals("ESPANA") || paisValidado.equals("ESPAÑA")) {
            throw new IllegalArgumentException(
                    "Un envio internacional debe tener un pais de destino distinto de Espana.");
        }
        this.paisDestino = paisValidado;
        this.valorDeclarado = Validador.validarDoublePositivo(valorDeclarado, "valor declarado");
    }

    public String getPaisDestino() {
        return paisDestino;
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
        return redondear(TASA_ADUANAS + calcularPrimaSeguro());
    }
}
