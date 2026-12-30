package gestiones;

import clientes.Cliente;
import envios.Envio;
import envios.EstadoEnvio;
import envios.Incidencia;
import envios.RegistroHistorial;
import envios.TipoIncidencia;
import excepciones.ExcepcionCorreos;
import java.util.List;
import java.util.Locale;
import memoria.Repositorio;
import utilidades.Tarifas;

public class GestionEnvios {
    // Esta clase coordina envios (presupuestos, contratacion, seguimiento y
    // tarifas)

    private final Repositorio<Envio> envios;
    private final Repositorio<Cliente> clientes;

    public GestionEnvios(Repositorio<Envio> envios, Repositorio<Cliente> clientes) {
        if (envios == null || clientes == null) {
            throw new IllegalArgumentException("Los repositorios no pueden ser nulos.");
        }
        this.envios = envios;
        this.clientes = clientes;
    }

    public String calcularPresupuesto(Envio envioBorrador) {
        // Genera el presupuesto previo sin persistir el envio para permitir
        // confirmacion del cliente
        if (envioBorrador == null) {
            throw new IllegalArgumentException("El envio a presupuestar no puede ser nulo.");
        }
        return envioBorrador.generarPresupuesto();
    }

    public Envio contratarEnvio(Envio envio) {
        if (envio == null) {
            throw new IllegalArgumentException("El envio a contratar no puede ser nulo.");
        }
        if (!clientes.existe(envio.getCliente().getId())) {
            throw new ExcepcionCorreos(
                    "El cliente " + envio.getCliente().getId() + " no esta registrado en el sistema.");
        }
        envios.guardar(envio);
        return envio;
    }

    public Envio obtenerPorId(String envioId) {
        return envios.obtenerPorId(envioId);
    }

    public List<Envio> listarTodos() {
        return envios.listarTodos();
    }

    public List<Envio> listarPorEstado(EstadoEnvio estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo.");
        }
        return envios.filtrar(e -> e.getEstado() == estado);
    }

    public List<Envio> listarPorCliente(String clienteId) {
        Cliente cliente = clientes.obtenerPorId(clienteId);
        return envios.filtrar(e -> e.getCliente().getId().equals(cliente.getId()));
    }

    public List<Envio> listarElegiblesParaReparto() {
        // Incluye registrados e incidencias listas para reintento (sin direccion
        // erronea pendiente)
        return envios.filtrar(e -> e.getEstado() == EstadoEnvio.REGISTRADO
                || (e.getEstado() == EstadoEnvio.INCIDENCIA && !e.isPendienteCorregirDireccion()));
    }

    public void registrarEntrega(String envioId) {
        Envio envio = envios.obtenerPorId(envioId);
        envio.marcarEntregado();
    }

    public Incidencia registrarIncidencia(String envioId, TipoIncidencia tipo, String descripcion) {
        Envio envio = envios.obtenerPorId(envioId);
        return envio.registrarIncidencia(tipo, descripcion);
    }

    public void corregirDestino(String envioId, String nuevoDestino) {
        Envio envio = envios.obtenerPorId(envioId);
        envio.corregirDestino(nuevoDestino);
    }

    public void cancelarEnvio(String envioId, String motivo) {
        Envio envio = envios.obtenerPorId(envioId);
        envio.cancelar(motivo);
    }

    public String consultarSeguimiento(String envioId) {
        Envio envio = envios.obtenerPorId(envioId);
        StringBuilder sb = new StringBuilder();
        sb.append("___ SEGUIMIENTO DE ENVIO ").append(envio.getId()).append(" ___\n");
        sb.append("Servicio: ").append(envio.getTipoServicio())
                .append(" (").append(envio.getCategoriaBulto()).append(")\n");
        sb.append("Cliente: ").append(envio.getCliente().getNombre())
                .append(" [").append(envio.getCliente().getId()).append("]\n");
        sb.append("Origen: ").append(envio.getOrigen()).append("\n");
        sb.append("Destino: ").append(envio.getDestino()).append("\n");
        sb.append("Estado: ").append(envio.getEstado()).append("\n");
        sb.append("Plazo estimado: ").append(envio.getPlazoEstimadoDias()).append(" dia(s)\n");
        sb.append(String.format(Locale.US, "Importe total: %.2f EUR\n", envio.calcularPrecioFinal()));

        if (envio.isPendienteCorregirDireccion()) {
            sb.append("Nota: Corregir direccion destino antes de reintentar reparto.\n");
        }

        List<Incidencia> listaIncidencias = envio.getIncidencias();
        sb.append("\nIncidencias registradas (").append(listaIncidencias.size()).append("):\n");
        if (listaIncidencias.isEmpty()) {
            sb.append("  Ninguna.\n");
        } else {
            for (Incidencia inc : listaIncidencias) {
                sb.append("  * ").append(inc).append("\n");
            }
        }

        List<RegistroHistorial> listaHistorial = envio.getHistorial();
        sb.append("\nHistorial de estados (").append(listaHistorial.size()).append("):\n");
        for (RegistroHistorial registro : listaHistorial) {
            sb.append("  - ").append(registro).append("\n");
        }
        return sb.toString().stripTrailing();
    }

    public void actualizarTarifas(double tarifaBasePorKg, double recargoCombustible, double iva) {
        Tarifas.setTarifaBasePorKg(tarifaBasePorKg);
        Tarifas.setRecargoCombustible(recargoCombustible);
        Tarifas.setIva(iva);
    }

    public String consultarTarifasActuales() {
        return String.format(
                Locale.US,
                "Tarifa base/kg: %.2f EUR | Combustible: %.0f%% | IVA: %.0f%%",
                Tarifas.getTarifaBasePorKg(),
                Tarifas.getRecargoCombustible() * 100.0,
                Tarifas.getIva() * 100.0);
    }
}
