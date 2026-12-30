package gestiones;

import envios.Envio;
import envios.EstadoEnvio;
import envios.Incidencia;
import envios.Prioritario;
import envios.Refrigerable;
import envios.TipoIncidencia;
import excepciones.EstadoEnvioInvalidoException;
import excepciones.ExcepcionCorreos;
import excepciones.VehiculoInadecuadoException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import memoria.Repositorio;
import reparto.EstadoRuta;
import reparto.Repartidor;
import reparto.Ruta;
import utilidades.Validador;
import vehiculos.Vehiculo;

public class GestionReparto {
    // Esta clase coordina altas de vehiculos y repartidores, planificacion de rutas
    // diarias y simulacion de reparto

    // Probabilidad 70% de entrega frente a incidencia aleatoria durante
    // simularJornada()
    private static final double PROBABILIDAD_ENTREGA = 0.70;

    private final Repositorio<Vehiculo> vehiculos;
    private final Repositorio<Repartidor> repartidores;
    private final Repositorio<Envio> envios;
    private final Repositorio<Ruta> rutas;
    private final Random random;

    public GestionReparto(
            Repositorio<Vehiculo> vehiculos,
            Repositorio<Repartidor> repartidores,
            Repositorio<Envio> envios,
            Repositorio<Ruta> rutas) {
        this(vehiculos, repartidores, envios, rutas, new Random());
    }

    public GestionReparto(
            Repositorio<Vehiculo> vehiculos,
            Repositorio<Repartidor> repartidores,
            Repositorio<Envio> envios,
            Repositorio<Ruta> rutas,
            Random random) {
        if (vehiculos == null || repartidores == null || envios == null || rutas == null || random == null) {
            throw new IllegalArgumentException("Las dependencias de GestionReparto no pueden ser nulas.");
        }
        this.vehiculos = vehiculos;
        this.repartidores = repartidores;
        this.envios = envios;
        this.rutas = rutas;
        this.random = random;
    }

    public Vehiculo registrarVehiculo(Vehiculo vehiculo) {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehiculo no puede ser nulo.");
        }
        boolean matriculaRepetida = !vehiculos.filtrar(
                v -> v.getMatricula().equalsIgnoreCase(vehiculo.getMatricula())).isEmpty();
        if (matriculaRepetida) {
            throw new ExcepcionCorreos(
                    "Ya existe un vehiculo registrado de matricula '" + vehiculo.getMatricula() + "'.");
        }
        vehiculos.guardar(vehiculo);
        return vehiculo;
    }

    public Repartidor registrarRepartidor(String dni, String nombre, String vehiculoId, int maxEnviosDiarios) {
        String dniNormalizado = Validador.validarNif(dni, false);
        boolean dniRepetido = !repartidores.filtrar(r -> r.getDni().equalsIgnoreCase(dniNormalizado)).isEmpty();
        if (dniRepetido) {
            throw new ExcepcionCorreos("Ya existe un repartidor registrado con DNI '" + dniNormalizado + "'.");
        }
        Vehiculo vehiculo = vehiculos.obtenerPorId(vehiculoId);
        verificarVehiculoLibre(vehiculo, null);

        Repartidor repartidor = new Repartidor(dniNormalizado, nombre, vehiculo, maxEnviosDiarios);
        repartidores.guardar(repartidor);
        return repartidor;
    }

    public void cambiarVehiculoRepartidor(String repartidorId, String nuevoVehiculoId) {
        Repartidor repartidor = repartidores.obtenerPorId(repartidorId);
        Vehiculo nuevoVehiculo = vehiculos.obtenerPorId(nuevoVehiculoId);
        verificarVehiculoLibre(nuevoVehiculo, repartidor.getId());
        repartidor.cambiarVehiculo(nuevoVehiculo);
    }

    public void actualizarMaximoReparto(String repartidorId, int nuevoMaximo) {
        Repartidor repartidor = repartidores.obtenerPorId(repartidorId);
        repartidor.setMaxEnviosDiarios(nuevoMaximo);
    }

    public void cambiarDisponibilidadVehiculo(String vehiculoId, boolean disponible) {
        Vehiculo vehiculo = vehiculos.obtenerPorId(vehiculoId);
        vehiculo.setDisponible(disponible);
    }

    public Vehiculo obtenerVehiculoPorId(String vehiculoId) {
        return vehiculos.obtenerPorId(vehiculoId);
    }

    public List<Vehiculo> listarVehiculos() {
        return vehiculos.listarTodos();
    }

    public List<Vehiculo> listarVehiculosSinAsignar() {
        return vehiculos.filtrar(v -> v.isDisponible() && !estaAsignadoARepartidor(v, null));
    }

    public Repartidor obtenerRepartidorPorId(String repartidorId) {
        return repartidores.obtenerPorId(repartidorId);
    }

    public List<Repartidor> listarRepartidores() {
        return repartidores.listarTodos();
    }

    public Ruta obtenerRutaPorId(String rutaId) {
        return rutas.obtenerPorId(rutaId);
    }

    public List<Ruta> listarRutas() {
        return rutas.listarTodos();
    }

    public List<Ruta> listarRutasPorFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }
        return rutas.filtrar(r -> r.getFecha().equals(fecha));
    }

    public Ruta crearRuta(String repartidorId, LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la ruta no puede ser nula.");
        }
        Repartidor repartidor = repartidores.obtenerPorId(repartidorId);
        Ruta ruta = new Ruta(fecha, repartidor);
        rutas.guardar(ruta);
        return ruta;
    }

    public void asignarEnvioARuta(String rutaId, String envioId) {
        Ruta ruta = rutas.obtenerPorId(rutaId);
        Envio envio = envios.obtenerPorId(envioId);
        if (estaEnRutaActiva(envio)) {
            throw new EstadoEnvioInvalidoException(
                    "El envio " + envio.getId() + " ya esta asignado a una ruta.");
        }
        ruta.asignarEnvio(envio);
    }

    public String planificarRepartoDelDia(LocalDate fecha) {
        // Distribuye automaticamente los envios pendientes respetando prioridad,
        // compatibilidad y limites
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de planificacion no puede ser nula.");
        }

        List<Envio> pendientes = new ArrayList<>(envios.filtrar(
                e -> (e.getEstado() == EstadoEnvio.REGISTRADO
                        || (e.getEstado() == EstadoEnvio.INCIDENCIA && !e.isPendienteCorregirDireccion()))
                        && !estaEnRutaActiva(e)));

        StringBuilder informe = new StringBuilder();
        informe.append("___ PLANIFICACION DEL REPARTO (").append(fecha).append(") ___\n");

        if (pendientes.isEmpty()) {
            informe.append("No hay envios elegibles para planificar.");
            return informe.toString();
        }

        // Prioriza envios prioritarios y despues refrigerados para reservar vehiculos
        // con frio
        pendientes.sort(Comparator
                .comparingInt((Envio e) -> (e instanceof Prioritario p) ? p.getNivelPrioridad() : Integer.MAX_VALUE)
                .thenComparingInt(e -> (e instanceof Refrigerable) ? 0 : 1));

        List<Repartidor> listaRepartidores = repartidores.listarTodos();
        int asignados = 0;
        int noAsignados = 0;

        for (Envio envio : pendientes) {
            boolean colocado = false;
            String ultimoMotivo = "No hay repartidores disponibles compatibles.";

            List<Repartidor> candidatos = ordenarCandidatosParaEnvio(listaRepartidores, envio);
            for (Repartidor repartidor : candidatos) {
                if (!repartidor.puedeTransportar(envio)) {
                    continue;
                }
                try {
                    Ruta ruta = obtenerOCrearRutaPlanificada(repartidor, fecha);
                    ruta.asignarEnvio(envio);
                    informe.append("  [ASIGNADO] ").append(envio.getId())
                            .append(" (").append(envio.getTipoServicio()).append(") -> ")
                            .append(ruta.getId()).append(" / ").append(repartidor.getNombre())
                            .append(" (").append(repartidor.getVehiculo().getTipoVehiculo()).append(")\n");
                    asignados++;
                    colocado = true;
                    break;
                } catch (ExcepcionCorreos ex) {
                    ultimoMotivo = ex.getMessage();
                }
            }

            if (!colocado) {
                informe.append("  [SIN ASIGNAR] ").append(envio.getId())
                        .append(" (").append(envio.getTipoServicio()).append(") -> ")
                        .append(ultimoMotivo).append("\n");
                noAsignados++;
            }
        }

        informe.append("Resumen: ").append(asignados).append(" asignado(s), ")
                .append(noAsignados).append(" sin asignar.");
        return informe.toString();
    }

    public void iniciarRuta(String rutaId) {
        Ruta ruta = rutas.obtenerPorId(rutaId);
        ruta.iniciarReparto();
    }

    public void finalizarRuta(String rutaId) {
        Ruta ruta = rutas.obtenerPorId(rutaId);
        ruta.finalizarRuta();
    }

    public String iniciarNuevaJornada() {
        List<Repartidor> todos = repartidores.listarTodos();
        for (Repartidor repartidor : todos) {
            repartidor.reiniciarCargaDiaria();
        }
        return "Inicio de jornada: carga diaria reestablecida para " + todos.size() + " repartidor/es.";
    }

    public String simularJornada(LocalDate fecha) {
        // Ejecuta las rutas planificadas o en curso de una fecha, generando entregas e
        // incidencias
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de simulacion no puede ser nula.");
        }

        List<Ruta> rutasDia = rutas.filtrar(r -> r.getFecha().equals(fecha)
                && (r.getEstado() == EstadoRuta.PLANIFICADA || r.getEstado() == EstadoRuta.EN_CURSO));

        if (rutasDia.isEmpty()) {
            throw new EstadoEnvioInvalidoException(
                    "No hay rutas planificadas ni en curso para simular en la fecha " + fecha + ".");
        }

        StringBuilder log = new StringBuilder();
        log.append("___ SIMULACION DE JORNADA (").append(fecha).append(") ___\n");

        int entregados = 0;
        int conIncidencia = 0;
        int devueltos = 0;

        for (Ruta ruta : rutasDia) {
            log.append("\n> ").append(ruta.getId()).append(" - Repartidor: ")
                    .append(ruta.getRepartidor().getNombre())
                    .append(" (").append(ruta.getRepartidor().getVehiculo().getTipoVehiculo()).append(")\n");

            if (ruta.getEstado() == EstadoRuta.PLANIFICADA) {
                try {
                    ruta.iniciarReparto();
                    log.append("  Ruta iniciada: ").append(ruta.getTotalEnvios())
                            .append(" envio/s pasados a reparto.\n");
                } catch (ExcepcionCorreos ex) {
                    log.append("  [OMITIDA] No se pudo iniciar la ruta: ").append(ex.getMessage()).append("\n");
                    continue;
                }
            }

            List<Envio> enReparto = ruta.getEnviosEnReparto();
            for (Envio envio : enReparto) {
                if (random.nextDouble() < PROBABILIDAD_ENTREGA) {
                    envio.marcarEntregado();
                    entregados++;
                    log.append("  [ENTREGADO] ").append(envio.getId())
                            .append(" (").append(envio.getTipoServicio()).append(") -> ")
                            .append(envio.getDestino()).append("\n");
                } else {
                    TipoIncidencia tipo = elegirIncidenciaAleatoria();
                    String descripcion = descripcionSimulada(tipo);
                    Incidencia incidencia = envio.registrarIncidencia(tipo, descripcion);
                    if (envio.getEstado() == EstadoEnvio.DEVUELTO) {
                        devueltos++;
                    } else {
                        conIncidencia++;
                    }
                    log.append("  [").append(envio.getEstado()).append("] ").append(envio.getId())
                            .append(" -> ").append(incidencia.getTipo().getDescripcion())
                            .append(": ").append(incidencia.getConsecuencia()).append("\n");
                }
            }

            if (ruta.getEstado() == EstadoRuta.EN_CURSO && ruta.getEnviosEnReparto().isEmpty()) {
                ruta.finalizarRuta();
                log.append("  Ruta finalizada correctamente.\n");
            }
        }

        log.append("\nRESUMEN DE JORNADA | Entregados: ").append(entregados)
                .append(" | En incidencia: ").append(conIncidencia)
                .append(" | Devueltos: ").append(devueltos);
        return log.toString();
    }

    private List<Repartidor> ordenarCandidatosParaEnvio(List<Repartidor> lista, Envio envio) {
        List<Repartidor> ordenados = new ArrayList<>(lista);
        boolean requiereFrio = (envio instanceof Refrigerable refrigerable)
                && refrigerable.requiereVehiculoRefrigerado();

        // Si el envio no necesita frio, prioriza uso de vehiculos sin
        // refrigeracion
        ordenados.sort(Comparator.comparingInt(r -> {
            boolean vehiculoFrio = r.getVehiculo().admiteRefrigerados();
            if (!requiereFrio && vehiculoFrio) {
                return 1;
            }
            return 0;
        }));
        return ordenados;
    }

    private Ruta obtenerOCrearRutaPlanificada(Repartidor repartidor, LocalDate fecha) {
        List<Ruta> existentes = rutas.filtrar(r -> r.getFecha().equals(fecha)
                && r.getEstado() == EstadoRuta.PLANIFICADA
                && r.getRepartidor().getId().equals(repartidor.getId()));
        if (!existentes.isEmpty()) {
            return existentes.get(0);
        }
        Ruta nueva = new Ruta(fecha, repartidor);
        rutas.guardar(nueva);
        return nueva;
    }

    private boolean estaEnRutaActiva(Envio envio) {
        return !rutas.filtrar(r -> (r.getEstado() == EstadoRuta.PLANIFICADA || r.getEstado() == EstadoRuta.EN_CURSO)
                && r.contieneEnvio(envio)).isEmpty();
    }

    private void verificarVehiculoLibre(Vehiculo vehiculo, String repartidorExcluidoId) {
        if (estaAsignadoARepartidor(vehiculo, repartidorExcluidoId)) {
            throw new VehiculoInadecuadoException(
                    "El vehiculo " + vehiculo.getId() + " (" + vehiculo.getMatricula()
                            + ") ya esta asignado a otro repartidor.");
        }
    }

    private boolean estaAsignadoARepartidor(Vehiculo vehiculo, String repartidorExcluidoId) {
        return !repartidores.filtrar(r -> r.getVehiculo().getId().equals(vehiculo.getId())
                && (repartidorExcluidoId == null || !r.getId().equals(repartidorExcluidoId))).isEmpty();
    }

    private TipoIncidencia elegirIncidenciaAleatoria() {
        TipoIncidencia[] tipos = TipoIncidencia.values();
        return tipos[random.nextInt(tipos.length)];
    }

    private String descripcionSimulada(TipoIncidencia tipo) {
        // Devuelve una descripcion simulada de la incidencia
        return switch (tipo) {
            case DESTINATARIO_AUSENTE -> "Nadie en domicilio tras dos llamadas.";
            case DIRECCION_ERRONEA -> "Portal inexistente en calle indicada.";
            case PAQUETE_DANADO -> "Embalaje golpeado durante reparto.";
            case RETRASADO -> "Trafico en zona de entrega.";
        };
    }
}
