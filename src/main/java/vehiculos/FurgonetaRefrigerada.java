package vehiculos;

import java.util.Locale;
import utilidades.Validador;

public class FurgonetaRefrigerada extends Vehiculo {

    private static final double CAPACIDAD_DEFECTO_KG = 400.0;
    private static final double VOLUMEN_DEFECTO_CM3 = 2_500_000.0;
    private static final double TEMP_MIN_C = -20.0;
    private static final double TEMP_MAX_C = 7.0;

    private final double temperaturaMinC;
    private final double temperaturaMaxC;

    public FurgonetaRefrigerada(String matricula) {
        // Constructor por defecto llama al constructor completo con valores default
        this(matricula, CAPACIDAD_DEFECTO_KG, VOLUMEN_DEFECTO_CM3, TEMP_MIN_C, TEMP_MAX_C);
    }

    public FurgonetaRefrigerada(
            // Constructor completo con parametros opcionales
            String matricula,
            double capacidadMaximaKg,
            double volumenMaximoCm3,
            double temperaturaMinC,
            double temperaturaMaxC) {
        super(matricula, "FURGONETA REFRIGERADA", capacidadMaximaKg, volumenMaximoCm3);
        double minValidada = Validador.validarRango(
                temperaturaMinC, TEMP_MIN_C, TEMP_MAX_C, "temperatura minima (C)");
        double maxValidada = Validador.validarRango(
                temperaturaMaxC, TEMP_MIN_C, TEMP_MAX_C, "temperatura maxima (C)");
        if (minValidada > maxValidada) {
            throw new IllegalArgumentException(
                    "La temperatura minima no puede ser mayor que la temperatura maxima.");
        }
        this.temperaturaMinC = minValidada;
        this.temperaturaMaxC = maxValidada;
    }

    public double getTemperaturaMinC() {
        return temperaturaMinC;
    }

    public double getTemperaturaMaxC() {
        return temperaturaMaxC;
    }

    @Override
    public boolean admiteVoluminosos() {
        return true;
    }

    @Override
    public boolean admiteRefrigerados() {
        return true;
    }

    @Override
    public boolean soportaTemperatura(double temperaturaC) {
        return temperaturaC >= temperaturaMinC && temperaturaC <= temperaturaMaxC;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(
                Locale.US, " | Rango termico: [%.1f C, %.1f C]", temperaturaMinC, temperaturaMaxC);
    }
}
