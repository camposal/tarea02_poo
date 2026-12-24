package vehiculos;

public class Furgoneta extends Vehiculo {

    private static final double CAPACIDAD_DEFECTO_KG = 500.0;
    private static final double VOLUMEN_DEFECTO_CM3 = 3_000_000.0;

    public Furgoneta(String matricula) {
        this(matricula, CAPACIDAD_DEFECTO_KG, VOLUMEN_DEFECTO_CM3);
    }

    public Furgoneta(String matricula, double capacidadMaximaKg, double volumenMaximoCm3) {
        super(matricula, "FURGONETA", capacidadMaximaKg, volumenMaximoCm3);
    }

    @Override
    public boolean admiteVoluminosos() {
        return true;
    }

    @Override
    public boolean admiteRefrigerados() {
        return false;
    }
}
