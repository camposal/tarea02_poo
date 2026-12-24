package vehiculos;

public class Moto extends Vehiculo {

    private static final double CAPACIDAD_DEFECTO_KG = 25.0;
    private static final double VOLUMEN_DEFECTO_CM3 = 60_000.0;

    public Moto(String matricula) {
        this(matricula, CAPACIDAD_DEFECTO_KG, VOLUMEN_DEFECTO_CM3);
    }

    public Moto(String matricula, double capacidadMaximaKg, double volumenMaximoCm3) {
        super(matricula, "MOTO", capacidadMaximaKg, volumenMaximoCm3);
    }

    @Override
    public boolean admiteVoluminosos() {
        return false;
    }

    @Override
    public boolean admiteRefrigerados() {
        return false;
    }
}
