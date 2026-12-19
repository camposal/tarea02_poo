package envios;

import clientes.Cliente;
import utilidades.Validador;

public class EnvioFragil extends Envio implements Asegurable {

    private static final double PESO_MAXIMO_KG = 25.0;
    private static final int PLAZO_BASE_DIAS = 2;
    private static final double SUPLEMENTO_MANIPULACION = 6.00;
    private static final double COSTE_EMBALAJE_REFORZADO = 4.50;
    private static final double PORCENTAJE_SEGURO = 0.03;
    private static final double PRIMA_MINIMA = 2.50;

    private final double valorDeclarado;
    private final boolean embalajeReforzado;

    public EnvioFragil(
            Cliente cliente,
            double pesoKg,
            Dimensiones dimensiones,
            String origen,
            String destino,
            double valorDeclarado,
            boolean embalajeReforzado) {
        super(cliente, pesoKg, dimensiones, origen, destino, PESO_MAXIMO_KG, "FRAGIL");
        this.valorDeclarado = Validador.validarDoublePositivo(valorDeclarado, "valor declarado");
        this.embalajeReforzado = embalajeReforzado;
    }

    public boolean isEmbalajeReforzado() {
        return embalajeReforzado;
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
        double costeEmbalaje = embalajeReforzado ? COSTE_EMBALAJE_REFORZADO : 0.0;
        return redondear(SUPLEMENTO_MANIPULACION + costeEmbalaje + calcularPrimaSeguro());
    }
}
