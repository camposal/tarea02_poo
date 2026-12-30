package gestiones;

import clientes.Cliente;
import clientes.ClienteEmpresa;
import clientes.ClienteParticular;
import clientes.TipoCliente;
import envios.Envio;
import excepciones.ExcepcionCorreos;
import java.util.List;
import java.util.Locale;
import memoria.Repositorio;
import utilidades.Validador;

public class GestionClientes {
    // Esta clase se encarga de la gestion de clientes
    // Funcionalidades:
    // - Registrar, obtener, listar y actualizar clientes y el descuento global de
    // empresas
    // - Generar resumen de facturacion (contado o mensual) a partir de sus envios

    private final Repositorio<Cliente> clientes;
    private final Repositorio<Envio> envios;

    public GestionClientes(Repositorio<Cliente> clientes, Repositorio<Envio> envios) {
        if (clientes == null || envios == null) {
            throw new IllegalArgumentException("Los repositorios no pueden ser nulos.");
        }
        this.clientes = clientes;
        this.envios = envios;
    }

    public ClienteParticular registrarParticular(String dni, String nombre, String correo) {
        String dniNormalizado = Validador.validarNif(dni, false);
        verificarNifDisponible(dniNormalizado);
        ClienteParticular cliente = new ClienteParticular(dniNormalizado, nombre, correo);
        clientes.guardar(cliente);
        return cliente;
    }

    public ClienteEmpresa registrarEmpresa(String nif, String nombre, String correo) {
        String nifNormalizado = Validador.validarNif(nif, true);
        verificarNifDisponible(nifNormalizado);
        ClienteEmpresa cliente = new ClienteEmpresa(nifNormalizado, nombre, correo);
        clientes.guardar(cliente);
        return cliente;
    }

    public Cliente obtenerPorId(String clienteId) {
        return clientes.obtenerPorId(clienteId);
    }

    public List<Cliente> listarTodos() {
        return clientes.listarTodos();
    }

    public List<Cliente> listarPorTipo(TipoCliente tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de cliente no puede ser nulo.");
        }
        return clientes.filtrar(c -> c.getTipoCliente() == tipo);
    }

    public void actualizarNombre(String clienteId, String nuevoNombre) {
        Cliente cliente = clientes.obtenerPorId(clienteId);
        cliente.setNombre(nuevoNombre);
    }

    public void actualizarCorreo(String clienteId, String nuevoCorreo) {
        Cliente cliente = clientes.obtenerPorId(clienteId);
        cliente.setCorreo(nuevoCorreo);
    }

    public void actualizarDescuentoEmpresas(double nuevoDescuento) {
        ClienteEmpresa.setDescuentoVolumen(nuevoDescuento);
    }

    public double getDescuentoEmpresas() {
        return ClienteEmpresa.getDescuentoVolumen();
    }

    public String generarResumenFacturacion(String clienteId) {
        Cliente cliente = clientes.obtenerPorId(clienteId);
        List<Envio> enviosCliente = envios.filtrar(e -> e.getCliente().getId().equals(cliente.getId()));

        double totalFacturado = 0.0;
        double totalDescuentos = 0.0;

        StringBuilder sb = new StringBuilder();
        sb.append("___ FACTURACION CLIENTE ").append(cliente.getId()).append(" ___\n");
        sb.append("Nombre: ").append(cliente.getNombre())
                .append(" | NIF: ").append(cliente.getNif()).append("\n");
        sb.append("Tipo: ").append(cliente.getTipoCliente())
                .append(" | Modalidad: ").append(cliente.getFacturacion()).append("\n");

        if (enviosCliente.isEmpty()) {
            sb.append("Sin envios contratados todavia.");
            return sb.toString();
        }

        sb.append("Detalle de envios (").append(enviosCliente.size()).append("):\n");
        for (Envio envio : enviosCliente) {
            double precio = envio.calcularPrecioFinal();
            double descuento = envio.calcularDescuentoCliente();
            totalFacturado += precio;
            totalDescuentos += descuento;
            sb.append(String.format(
                    Locale.US,
                    "  - %s (%s) [%s] -> %.2f EUR\n",
                    envio.getId(),
                    envio.getTipoServicio(),
                    envio.getEstado(),
                    precio));
        }

        if (cliente instanceof ClienteEmpresa) {
            sb.append(String.format(
                    Locale.US,
                    "Ahorro acumulado por descuento empresa (%.1f%%): %.2f EUR\n",
                    ClienteEmpresa.getDescuentoVolumen(),
                    totalDescuentos));
            sb.append(String.format(Locale.US, "TOTAL FACTURA MENSUAL: %.2f EUR", totalFacturado));
        } else {
            sb.append(String.format(Locale.US, "TOTAL PAGADO AL CONTADO: %.2f EUR", totalFacturado));
        }
        return sb.toString();
    }

    private void verificarNifDisponible(String nifNormalizado) {
        boolean existe = !clientes.filtrar(c -> c.getNif().equalsIgnoreCase(nifNormalizado)).isEmpty();
        if (existe) {
            throw new ExcepcionCorreos("Ya existe un cliente registrado con el NIF '" + nifNormalizado + "'.");
        }
    }
}
