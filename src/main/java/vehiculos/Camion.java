package vehiculos;

public class Camion extends Vehiculo {

    private static final double CAPACIDAD_DEFECTO_KG = 3_500.0;
    private static final double VOLUMEN_DEFECTO_CM3 = 15_000_000.0;

    public Camion(String matricula) {
        this(matricula, CAPACIDAD_DEFECTO_KG, VOLUMEN_DEFECTO_CM3);
    }

    public Camion(String matricula, double capacidadMaximaKg, double volumenMaximoCm3) {
        super(matricula, "CAMION", capacidadMaximaKg, volumenMaximoCm3);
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
