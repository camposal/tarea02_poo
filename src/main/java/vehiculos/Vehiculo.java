package vehiculos;

import envios.Envio;
import envios.Refrigerable;
import excepciones.CapacidadExcedidaException;
import excepciones.ExcepcionCorreos;
import excepciones.VehiculoInadecuadoException;
import java.util.Locale;
import utilidades.Validador;

public abstract class Vehiculo {
    // Clase abstracta que define atributos y métodos comunes a todos los vehiculos
    // (subclases)
    // No se puede instanciar directamente (new)
    // En esta clase se centraliza el control de compatibilidad de los vehiculos y
    // envios admitidos

    private static int contadorId = 1;

    private final String id;
    private final String matricula;
    private final String tipoVehiculo;
    private final double capacidadMaximaKg;
    private final double volumenMaximoCm3;
    private boolean disponible;

    protected Vehiculo(
            String matricula,
            String tipoVehiculo,
            double capacidadMaximaKg,
            double volumenMaximoCm3) {
        this.matricula = Validador.validarMatricula(matricula);
        this.tipoVehiculo = Validador.validarTextoNoVacio(tipoVehiculo, "tipo de vehiculo");
        this.capacidadMaximaKg = Validador.validarDouble(capacidadMaximaKg, "capacidad maxima (kg)");
        this.volumenMaximoCm3 = Validador.validarDouble(volumenMaximoCm3, "volumen maximo (cm3)");
        this.id = "VEH" + (contadorId++);
        this.disponible = true;
    }

    public abstract boolean admiteVoluminosos();

    public abstract boolean admiteRefrigerados();

    public boolean soportaTemperatura(double temperaturaC) {
        return false;
    }

    public String getId() {
        return id;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }

    public double getCapacidadMaximaKg() {
        return capacidadMaximaKg;
    }

    public double getVolumenMaximoCm3() {
        return volumenMaximoCm3;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }

    // Valida si el vehiculo cumple las restricciones tecnicas y de capacidad
    // individual del envio
    public void validarCompatibilidad(Envio envio) {
        if (envio == null) {
            throw new IllegalArgumentException("El envio no puede ser nulo.");
        }

        if (envio instanceof Refrigerable refrigerable && refrigerable.requiereVehiculoRefrigerado()) {
            if (!admiteRefrigerados()) {
                throw new VehiculoInadecuadoException(
                        "El vehiculo " + id + " (" + tipoVehiculo
                                + ") no dispone de sistema de refrigeracion para el envio "
                                + envio.getId() + ".");
            }
            if (!soportaTemperatura(refrigerable.getTemperaturaObjetivo())) {
                throw new VehiculoInadecuadoException(
                        String.format(
                                Locale.US,
                                "El vehiculo %s (%s) no soporta la temperatura objetivo de %.1f C requerida por el envio %s.",
                                id,
                                tipoVehiculo,
                                refrigerable.getTemperaturaObjetivo(),
                                envio.getId()));
            }
        }

        if (envio.esVoluminoso() && !admiteVoluminosos()) {
            throw new VehiculoInadecuadoException(
                    "El vehiculo " + id + " (" + tipoVehiculo + ") no admite mercancia voluminosa ("
                            + envio.getId() + ").");
        }

        if (envio.getPesoKg() > capacidadMaximaKg) {
            throw new CapacidadExcedidaException(
                    String.format(
                            Locale.US,
                            "El envio %s (%.2f kg) supera la capacidad maxima de %.2f kg del vehiculo %s.",
                            envio.getId(),
                            envio.getPesoKg(),
                            capacidadMaximaKg,
                            id));
        }

        double volumenEnvio = envio.getDimensiones().calcularVolumenCm3();
        if (volumenEnvio > volumenMaximoCm3) {
            throw new CapacidadExcedidaException(
                    String.format(
                            Locale.US,
                            "El envio %s (%.0f cm3) supera el volumen maximo de %.0f cm3 del vehiculo %s.",
                            envio.getId(),
                            volumenEnvio,
                            volumenMaximoCm3,
                            id));
        }
    }

    // Comprueba compatibilidad y si el vehiculo soporta el nuevo envio sumado a su
    // carga acumulada
    public void validarCapacidadConCarga(double pesoActualKg, double volumenActualCm3, Envio nuevoEnvio) {
        if (Double.isNaN(pesoActualKg) || Double.isInfinite(pesoActualKg) || pesoActualKg < 0) {
            throw new IllegalArgumentException("El peso actual acumulado no puede ser negativo.");
        }
        if (Double.isNaN(volumenActualCm3) || Double.isInfinite(volumenActualCm3) || volumenActualCm3 < 0) {
            throw new IllegalArgumentException("El volumen actual acumulado no puede ser negativo.");
        }

        validarCompatibilidad(nuevoEnvio);

        double pesoTotal = pesoActualKg + nuevoEnvio.getPesoKg();
        if (pesoTotal > capacidadMaximaKg) {
            throw new CapacidadExcedidaException(
                    String.format(
                            Locale.US,
                            "Agregar el envio %s excede el peso maximo del vehiculo %s (%.2f / %.2f kg).",
                            nuevoEnvio.getId(),
                            id,
                            pesoTotal,
                            capacidadMaximaKg));
        }

        double volumenTotal = volumenActualCm3 + nuevoEnvio.getDimensiones().calcularVolumenCm3();
        if (volumenTotal > volumenMaximoCm3) {
            throw new CapacidadExcedidaException(
                    String.format(
                            Locale.US,
                            "Agregar el envio %s excede el volumen maximo del vehiculo %s (%.0f / %.0f cm3).",
                            nuevoEnvio.getId(),
                            id,
                            volumenTotal,
                            volumenMaximoCm3));
        }
    }

    public boolean esCompatibleCon(Envio envio) {
        if (envio == null) {
            return false;
        }
        try {
            validarCompatibilidad(envio);
            return true;
        } catch (ExcepcionCorreos e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "%s | %s | Matricula: %s | Max: %.1f kg / %.0f cm3 | %s",
                id,
                tipoVehiculo,
                matricula,
                capacidadMaximaKg,
                volumenMaximoCm3,
                disponible ? "DISPONIBLE" : "NO DISPONIBLE");
    }
}
