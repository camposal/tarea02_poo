package reparto;

import envios.Envio;
import envios.EstadoEnvio;
import envios.Prioritario;
import excepciones.EstadoEnvioInvalidoException;
import excepciones.VehiculoInadecuadoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import vehiculos.Vehiculo;

public class Ruta {

    private static int contadorId = 1;

    private final String id;
    private final LocalDate fecha;
    private final Repartidor repartidor;
    private EstadoRuta estado;
    private final List<Envio> envios;
    private double pesoActualKg;
    private double volumenActualCm3;

    public Ruta(Repartidor repartidor) {
        this(LocalDate.now(), repartidor);
    }

    public Ruta(LocalDate fecha, Repartidor repartidor) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la ruta no puede ser nula.");
        }
        if (repartidor == null) {
            throw new IllegalArgumentException("El repartidor de la ruta no puede ser nulo.");
        }
        if (!repartidor.getVehiculo().isDisponible()) {
            throw new VehiculoInadecuadoException(
                    "No se puede crear la ruta porque el vehiculo "
                            + repartidor.getVehiculo().getId() + " no esta disponible.");
        }

        this.id = "RUT" + (contadorId++);
        this.fecha = fecha;
        this.repartidor = repartidor;
        this.estado = EstadoRuta.PLANIFICADA;
        this.envios = new ArrayList<>();
        this.pesoActualKg = 0.0;
        this.volumenActualCm3 = 0.0;
    }

    public String getId() {
        return id;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public Repartidor getRepartidor() {
        return repartidor;
    }

    public EstadoRuta getEstado() {
        return estado;
    }

    public List<Envio> getEnvios() {
        return Collections.unmodifiableList(envios);
    }

    public int getTotalEnvios() {
        return envios.size();
    }

    public double getPesoActualKg() {
        return pesoActualKg;
    }

    public double getVolumenActualCm3() {
        return volumenActualCm3;
    }

    public boolean contieneEnvio(Envio envio) {
        return envio != null && envios.contains(envio);
    }

    public List<Envio> getEnviosEnReparto() {
        List<Envio> pendientes = new ArrayList<>();
        for (Envio envio : envios) {
            if (envio.getEstado() == EstadoEnvio.EN_REPARTO) {
                pendientes.add(envio);
            }
        }
        return Collections.unmodifiableList(pendientes);
    }

    public void asignarEnvio(Envio envio) {
        if (estado != EstadoRuta.PLANIFICADA) {
            throw new EstadoEnvioInvalidoException(
                    "No se pueden asignar envios a la ruta " + id + " porque esta en estado " + estado + ".");
        }
        if (envio == null) {
            throw new IllegalArgumentException("El envio a asignar no puede ser nulo.");
        }
        if (envios.contains(envio)) {
            throw new EstadoEnvioInvalidoException(
                    "El envio " + envio.getId() + " ya esta asignado a la ruta " + id + ".");
        }

        validarEstadoEnvioParaReparto(envio);

        Vehiculo vehiculo = repartidor.getVehiculo();
        if (!vehiculo.isDisponible()) {
            throw new VehiculoInadecuadoException(
                    "El vehiculo " + vehiculo.getId() + " no esta disponible para asignar envios.");
        }

        repartidor.validarPuedeAsumirCarga(1);
        vehiculo.validarCapacidadConCarga(pesoActualKg, volumenActualCm3, envio);

        repartidor.registrarCargaDiaria(1);
        envios.add(envio);
        pesoActualKg += envio.getPesoKg();
        volumenActualCm3 += envio.getDimensiones().calcularVolumenCm3();
    }

    public void iniciarReparto() {
        if (estado != EstadoRuta.PLANIFICADA) {
            throw new EstadoEnvioInvalidoException(
                    "Solo se puede iniciar una ruta en estado PLANIFICADA (estado actual: " + estado + ").");
        }
        if (envios.isEmpty()) {
            throw new EstadoEnvioInvalidoException(
                    "No se puede iniciar la ruta " + id + " sin envios asignados.");
        }
        if (!repartidor.getVehiculo().isDisponible()) {
            throw new VehiculoInadecuadoException(
                    "No se puede iniciar la ruta " + id + " porque el vehiculo "
                            + repartidor.getVehiculo().getId() + " no esta disponible.");
        }

        // Verifica todos los envios antes de iniciar para evitar dejar la ruta a medio transicionar
        for (Envio envio : envios) {
            validarEstadoEnvioParaReparto(envio);
        }

        // Ordena los envios colocando primero los prioritarios segun su nivel de prioridad
        envios.sort(Comparator.comparingInt(
                e -> (e instanceof Prioritario prioritario) ? prioritario.getNivelPrioridad() : Integer.MAX_VALUE));

        for (Envio envio : envios) {
            envio.marcarEnReparto();
        }
        this.estado = EstadoRuta.EN_CURSO;
    }

    public void finalizarRuta() {
        if (estado != EstadoRuta.EN_CURSO) {
            throw new EstadoEnvioInvalidoException(
                    "Solo se puede finalizar una ruta EN_CURSO (estado actual: " + estado + ").");
        }
        if (!getEnviosEnReparto().isEmpty()) {
            throw new EstadoEnvioInvalidoException(
                    "No se puede finalizar la ruta " + id + " mientras queden envios EN_REPARTO.");
        }
        this.estado = EstadoRuta.FINALIZADA;
    }

    private void validarEstadoEnvioParaReparto(Envio envio) {
        EstadoEnvio estadoActual = envio.getEstado();
        if (estadoActual == EstadoEnvio.REGISTRADO) {
            return;
        }
        if (estadoActual == EstadoEnvio.INCIDENCIA && !envio.isPendienteCorregirDireccion()) {
            return;
        }
        if (estadoActual == EstadoEnvio.INCIDENCIA && envio.isPendienteCorregirDireccion()) {
            throw new EstadoEnvioInvalidoException(
                    "El envio " + envio.getId()
                            + " tiene direccion erronea pendiente de corregir y no puede asignarse a ruta.");
        }
        throw new EstadoEnvioInvalidoException(
                "El envio " + envio.getId() + " no puede salir a reparto desde el estado " + estadoActual + ".");
    }

    public String generarResumen() {
        Vehiculo vehiculo = repartidor.getVehiculo();
        StringBuilder sb = new StringBuilder();
        sb.append("=== RUTA ").append(id).append(" (").append(fecha).append(") ===\n");
        sb.append("Estado: ").append(estado).append("\n");
        sb.append("Repartidor: ").append(repartidor.getNombre())
                .append(" [").append(repartidor.getId()).append("]")
                .append(" | Carga diaria: ").append(repartidor.getEnviosAsignadosHoy())
                .append("/").append(repartidor.getMaxEnviosDiarios()).append("\n");
        sb.append("Vehiculo: ").append(vehiculo.getTipoVehiculo())
                .append(" [").append(vehiculo.getId()).append(" - ").append(vehiculo.getMatricula()).append("]\n");
        sb.append(String.format(
                Locale.US,
                "Ocupacion: %.2f / %.2f kg | %.0f / %.0f cm3 | Envios: %d\n",
                pesoActualKg,
                vehiculo.getCapacidadMaximaKg(),
                volumenActualCm3,
                vehiculo.getVolumenMaximoCm3(),
                envios.size()));
        for (Envio envio : envios) {
            String marcaPrioridad = (envio instanceof Prioritario) ? " [PRIORITARIO]" : "";
            sb.append("  - ").append(envio.getId())
                    .append(" (").append(envio.getTipoServicio()).append(marcaPrioridad).append(")")
                    .append(" -> ").append(envio.getDestino())
                    .append(" | Estado: ").append(envio.getEstado()).append("\n");
        }
        return sb.toString().stripTrailing();
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "%s | %s | %s | Repartidor: %s | Envios: %d | %.2f kg",
                id,
                fecha,
                estado,
                repartidor.getNombre(),
                envios.size(),
                pesoActualKg);
    }
}
