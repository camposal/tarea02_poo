package envios;

import java.util.Locale;
import utilidades.Validador;

public final class Dimensiones {
    // Esta clase final no permite herencia 'extends'
    // Modela y gestiona las medidas físicas de un envío
    // Realiza cálculos logísticos: volumen, peso volumétrico y clasificación
    // Una vez creado un objeto, sus Dimensiones no pueden modificarse

    // Se definen límites que clasifican un envío
    private static final double DIVISOR_PESO_VOLUMETRICO = 5000.0; // Estándar habitual en paquetería
    private static final double ALTO_MAX_SOBRE_CM = 3.0;
    private static final double VOLUMEN_MAX_SOBRE_CM3 = 2000.0;
    private static final double VOLUMEN_VOLUMINOSO_CM3 = 100_000.0;
    private static final double LADO_VOLUMINOSO_CM = 100.0;

    private final double largoCm;
    private final double anchoCm;
    private final double altoCm;

    public Dimensiones(double largoCm, double anchoCm, double altoCm) {
        this.largoCm = Validador.validarDoublePositivo(largoCm, "largo (cm)");
        this.anchoCm = Validador.validarDoublePositivo(anchoCm, "ancho (cm)");
        this.altoCm = Validador.validarDoublePositivo(altoCm, "alto (cm)");
    }

    public double getLargoCm() {
        return largoCm;
    }

    public double getAnchoCm() {
        return anchoCm;
    }

    public double getAltoCm() {
        return altoCm;
    }

    public double calcularVolumenCm3() {
        return largoCm * anchoCm * altoCm;
    }

    public double calcularPesoVolumetricoKg() {
        // Se calcula para cobrar por el espacio que ocupa un paquete ligero pero grande
        return calcularVolumenCm3() / DIVISOR_PESO_VOLUMETRICO;
    }

    public boolean esSobre() {
        return altoCm <= ALTO_MAX_SOBRE_CM && calcularVolumenCm3() <= VOLUMEN_MAX_SOBRE_CM3;
    }

    public boolean esVoluminoso() {
        return calcularVolumenCm3() >= VOLUMEN_VOLUMINOSO_CM3
                || largoCm >= LADO_VOLUMINOSO_CM
                || anchoCm >= LADO_VOLUMINOSO_CM
                || altoCm >= LADO_VOLUMINOSO_CM;
    }

    @Override
    public String toString() {
        // Formatea las medidas con un decimal y punto como separador decimal
        return String.format(Locale.US, "%.1f x %.1f x %.1f cm", largoCm, anchoCm, altoCm);
    }
}
