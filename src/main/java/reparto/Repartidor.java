package reparto;

import envios.Envio;
import excepciones.CapacidadExcedidaException;
import excepciones.VehiculoInadecuadoException;
import utilidades.Validador;
import vehiculos.Vehiculo;

public class Repartidor {
    // Gestiona repartidores y sus asignaciones de envios

    private static int contadorId = 1;

    private final String id;
    private final String dni;
    private String nombre;
    private Vehiculo vehiculo;
    private int maxEnviosDiarios;
    private int enviosAsignadosHoy;

    public Repartidor(String dni, String nombre, Vehiculo vehiculo, int maxEnviosDiarios) {
        this.dni = Validador.validarNif(dni, false);
        this.nombre = Validador.validarString(nombre, true);
        this.vehiculo = validarVehiculoOperativo(vehiculo);
        this.maxEnviosDiarios = Validador.validarEntero(maxEnviosDiarios, "maximo de envios diarios");
        this.enviosAsignadosHoy = 0;
        this.id = "REP" + (contadorId++);
    }

    private Vehiculo validarVehiculoOperativo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehiculo del repartidor no puede ser nulo.");
        }
        if (!vehiculo.isDisponible()) {
            throw new VehiculoInadecuadoException(
                    "El vehiculo " + vehiculo.getId() + " no esta disponible para operar.");
        }
        return vehiculo;
    }

    public String getId() {
        return id;
    }

    public String getDni() {
        return dni;
    }

    public String getNombre() {
        return nombre;
    }

    public Vehiculo getVehiculo() {
        return vehiculo;
    }

    public int getMaxEnviosDiarios() {
        return maxEnviosDiarios;
    }

    public int getEnviosAsignadosHoy() {
        return enviosAsignadosHoy;
    }

    public int getCargaDisponibleHoy() {
        return maxEnviosDiarios - enviosAsignadosHoy;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.validarString(nombre, true);
    }

    public void setMaxEnviosDiarios(int maxEnviosDiarios) {
        int nuevoMax = Validador.validarEntero(maxEnviosDiarios, "maximo de envios diarios");
        if (nuevoMax < enviosAsignadosHoy) {
            throw new IllegalArgumentException(
                    "El maximo diario (" + nuevoMax + ") no puede ser inferior a la carga ya asignada hoy ("
                            + enviosAsignadosHoy + ").");
        }
        this.maxEnviosDiarios = nuevoMax;
    }

    public void cambiarVehiculo(Vehiculo nuevoVehiculo) {
        this.vehiculo = validarVehiculoOperativo(nuevoVehiculo);
    }

    public void validarPuedeAsumirCarga(int cantidadAdicional) {
        int cantidadValidada = Validador.validarEntero(cantidadAdicional, "cantidad de envios");
        if (enviosAsignadosHoy + cantidadValidada > maxEnviosDiarios) {
            throw new CapacidadExcedidaException(
                    "El repartidor " + id + " (" + nombre + ") supera su limite diario de reparto ("
                            + (enviosAsignadosHoy + cantidadValidada) + "/" + maxEnviosDiarios + ").");
        }
    }

    void registrarCargaDiaria(int cantidad) {
        // Actualizacion interna reservada al paquete reparto al asignar envios a una
        // ruta
        validarPuedeAsumirCarga(cantidad);
        this.enviosAsignadosHoy += cantidad;
    }

    public void reiniciarCargaDiaria() {
        this.enviosAsignadosHoy = 0;
    }

    public boolean puedeTransportar(Envio envio) {
        if (envio == null || !vehiculo.isDisponible() || getCargaDisponibleHoy() <= 0) {
            return false;
        }
        return vehiculo.esCompatibleCon(envio);
    }

    @Override
    public String toString() {
        return id + " | " + nombre + " (DNI: " + dni + ") | Carga: "
                + enviosAsignadosHoy + "/" + maxEnviosDiarios
                + " | Vehiculo: " + vehiculo.getId() + " (" + vehiculo.getTipoVehiculo() + ")";
    }
}
