package envios;

import clientes.Cliente;
import clientes.ClienteEmpresa;
import excepciones.CapacidadExcedidaException;
import excepciones.EstadoEnvioInvalidoException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import utilidades.Tarifas;
import utilidades.Validador;

public abstract class Envio {
    // Clase abstracta que define atributos y métodos comunes a todos los envíos
    // (subclases)
    // No se puede instanciar directamente (new)
    // Centraliza lógica de negocio, tarifas y estados

    private static int contadorId = 1;

    private static final int MAX_INTENTOS_ENTREGA = 2;
    private static final double PESO_MAX_SOBRE_KG = 0.5; // Max 500 grs un envio tipo sobre
    private static final double RECARGO_VOLUMINOSO = 12.0; // Tarifa fija por paquete voluminoso

    private final String id;
    private final String tipoServicio; // Indicado al constructor desde subclases
    private final Cliente cliente;
    private final double pesoKg;
    private final Dimensiones dimensiones;
    private final String origen;
    private final LocalDateTime fechaCreacion;
    private final List<RegistroHistorial> historial;
    private final List<Incidencia> incidencias;

    private String destino;
    private EstadoEnvio estado; // Empieza en REGISTRADO
    private int intentosFallidos;
    private int diasRetraso;
    private boolean pendienteCorregirDireccion;

    protected Envio(
            // Protected: solo pueden llamarlo subclases con super()
            Cliente cliente,
            double pesoKg,
            Dimensiones dimensiones,
            String origen,
            String destino,
            double pesoMaximoKg,
            String tipoServicio) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        if (dimensiones == null) {
            throw new IllegalArgumentException("Las dimensiones no pueden ser nulas.");
        }
        String servicioValidado = Validador.validarTextoNoVacio(tipoServicio, "tipo de servicio");
        double pesoValidado = Validador.validarDoublePositivo(pesoKg, "peso (kg)");
        double limiteValidado = Validador.validarDoublePositivo(pesoMaximoKg, "peso maximo (kg)");
        if (pesoValidado > limiteValidado) {
            throw new CapacidadExcedidaException(
                    String.format(
                            Locale.US,
                            "El peso (%.2f kg) supera el maximo permitido de %.2f kg para el servicio %s.",
                            pesoValidado,
                            limiteValidado,
                            servicioValidado));
        }

        this.id = "ENV" + (contadorId++);
        this.tipoServicio = servicioValidado;
        this.cliente = cliente;
        this.pesoKg = pesoValidado;
        this.dimensiones = dimensiones;
        this.origen = Validador.validarTextoNoVacio(origen, "origen");
        this.destino = Validador.validarTextoNoVacio(destino, "destino");
        this.estado = EstadoEnvio.REGISTRADO;
        this.fechaCreacion = LocalDateTime.now();
        this.intentosFallidos = 0;
        this.diasRetraso = 0;
        this.pendienteCorregirDireccion = false;
        this.historial = new ArrayList<>();
        this.incidencias = new ArrayList<>();

        // Registro inicial en el historial con estado de envio y detalle del servicio
        registrarEvento("Envio registrado en el sistema (" + this.tipoServicio + ").");
    }

    public String getTipoServicio() {
        return tipoServicio;
    }

    public abstract int getPlazoBaseDias(); // Plazo base de entrega para cada tipo de envio

    protected abstract double calcularCosteEspecifico(); // Costo adicional por tipo de envio

    protected static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public String getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public Dimensiones getDimensiones() {
        return dimensiones;
    }

    public String getOrigen() {
        return origen;
    }

    public String getDestino() {
        return destino;
    }

    public EstadoEnvio getEstado() {
        return estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }

    public int getDiasRetraso() {
        return diasRetraso;
    }

    public boolean isPendienteCorregirDireccion() {
        return pendienteCorregirDireccion;
    }

    public int getPlazoEstimadoDias() {
        // Actualiza plazo si hay retrasos
        return getPlazoBaseDias() + diasRetraso;
    }

    public boolean esVoluminoso() {
        return dimensiones.esVoluminoso();
    }

    public String getCategoriaBulto() {
        if (dimensiones.esSobre() && pesoKg <= PESO_MAX_SOBRE_KG) {
            return "SOBRE";
        }
        if (dimensiones.esVoluminoso()) {
            return "MERCANCIA VOLUMINOSA";
        }
        return "PAQUETE";
    }

    public List<RegistroHistorial> getHistorial() {
        // Solo lectura
        return Collections.unmodifiableList(historial);
    }

    public List<Incidencia> getIncidencias() {
        // Solo lectura
        return Collections.unmodifiableList(incidencias);
    }

    public double calcularPesoFacturableKg() {
        // Peso físico o volumétrico, el mayor
        return Math.max(pesoKg, dimensiones.calcularPesoVolumetricoKg());
    }

    public double calcularCosteBase() {
        // Multiplica el peso facturable por la tarifa base por kg
        return redondear(calcularPesoFacturableKg() * Tarifas.getTarifaBasePorKg());
    }

    public double calcularRecargoVolumen() {
        // Suma el recargo si es voluminoso, si no suma 0
        return dimensiones.esVoluminoso() ? RECARGO_VOLUMINOSO : 0.0;
    }

    public double calcularSubtotalSinDescuento() {
        // Suma el recargo por servicio y el recargo por combustible
        double importeServicio = calcularCosteBase() + calcularRecargoVolumen() + calcularCosteEspecifico();
        double recargoCombustible = importeServicio * Tarifas.getRecargoCombustible();
        return redondear(importeServicio + recargoCombustible);
    }

    public double calcularDescuentoCliente() {
        // Sólo si el cliente es empresa, se aplica descuento por volumen
        if (cliente instanceof ClienteEmpresa empresa) {
            return redondear(calcularSubtotalSinDescuento() * (empresa.getDescuentoVolumen() / 100.0));
        }
        return 0.0;
    }

    public double calcularBaseImponible() {
        // Para calcular iva
        return redondear(calcularSubtotalSinDescuento() - calcularDescuentoCliente());
    }

    public double calcularIva() {
        return redondear(calcularBaseImponible() * Tarifas.getIva());
    }

    public double calcularPrecioFinal() {
        return redondear(calcularBaseImponible() + calcularIva());
    }

    public String generarPresupuesto() {
        // Construye un presupuesto detallado en texto con StringBuilder
        StringBuilder sb = new StringBuilder();
        sb.append("___ PRESUPUESTO DE ENVIO ").append(id).append(" ___\n");
        sb.append("Servicio: ").append(getTipoServicio()).append(" (").append(getCategoriaBulto()).append(")\n");
        sb.append("Cliente: ").append(cliente.getNombre()).append(" [").append(cliente.getTipoCliente()).append(" - ")
                .append(cliente.getFacturacion()).append("]\n");
        sb.append("Trayecto: ").append(origen).append(" -> ").append(destino).append("\n");
        sb.append(String.format(
                Locale.US,
                "Peso real: %.2f kg | Peso facturable: %.2f kg | Dimensiones: %s\n",
                pesoKg,
                calcularPesoFacturableKg(),
                dimensiones));
        sb.append("Plazo estimado: ").append(getPlazoEstimadoDias()).append(" dia(s)\n");
        sb.append(String.format(Locale.US, "Subtotal (con combustible): %.2f EUR\n", calcularSubtotalSinDescuento()));
        double descuento = calcularDescuentoCliente();
        if (descuento > 0) {
            sb.append(String.format(Locale.US, "Descuento cliente empresa: -%.2f EUR\n", descuento));
        }
        sb.append(String.format(Locale.US, "Base imponible: %.2f EUR\n", calcularBaseImponible()));
        sb.append(String.format(
                Locale.US,
                "IVA (%.0f%%): %.2f EUR\n",
                Tarifas.getIva() * 100.0,
                calcularIva()));
        sb.append(String.format(Locale.US, "TOTAL: %.2f EUR", calcularPrecioFinal()));
        return sb.toString();
    }

    public void marcarEnReparto() {
        // Falla si ya está entregado/devuelto,
        verificarEstadoNoTerminal("poner en reparto");
        // en reparto, o con incidencia por dirección
        if (estado == EstadoEnvio.EN_REPARTO) {
            throw new EstadoEnvioInvalidoException("El envio " + id + " ya se encuentra EN_REPARTO.");
        }
        if (estado == EstadoEnvio.INCIDENCIA && pendienteCorregirDireccion) {
            throw new EstadoEnvioInvalidoException(
                    "No se puede reintentar el reparto del envio " + id
                            + " sin corregir antes la direccion de destino.");
        }
        this.estado = EstadoEnvio.EN_REPARTO;
        registrarEvento("Envio asignado y en reparto.");
    }

    public void marcarEntregado() {
        // Falla si ya está entregado/devuelto,
        verificarEstadoNoTerminal("entregar");
        // o en un estado que no sea EN_REPARTO
        if (estado != EstadoEnvio.EN_REPARTO) {
            throw new EstadoEnvioInvalidoException(
                    "Solo se puede entregar un envio que este EN_REPARTO (estado actual: " + estado + ").");
        }
        this.estado = EstadoEnvio.ENTREGADO;
        registrarEvento("Envio entregado correctamente al destinatario.");
    }

    public void corregirDestino(String nuevoDestino) {
        // Falla si ya está entregado/devuelto
        verificarEstadoNoTerminal("modificar el destino de");
        // Sólo permite modificar en estados indicados en la excepción
        if (estado != EstadoEnvio.REGISTRADO
                && !(estado == EstadoEnvio.INCIDENCIA && pendienteCorregirDireccion)) {
            throw new EstadoEnvioInvalidoException(
                    "Solo se puede modificar el destino en estado REGISTRADO o en INCIDENCIA por direccion erronea.");
        }
        this.destino = Validador.validarTextoNoVacio(nuevoDestino, "destino");
        this.pendienteCorregirDireccion = false;
        registrarEvento("Direccion de destino actualizada a: " + this.destino);
    }

    public void cancelar(String motivo) {
        // Falla si ya está entregado/devuelto
        verificarEstadoNoTerminal("cancelar");
        String motivoValidado = Validador.validarTextoNoVacio(motivo, "motivo de cancelacion");
        this.estado = EstadoEnvio.DEVUELTO;
        this.pendienteCorregirDireccion = false;
        registrarEvento("Envio cancelado y devuelto al remitente: " + motivoValidado);
    }

    public Incidencia registrarIncidencia(TipoIncidencia tipo, String descripcion) {
        // Falla si ya está entregado/devuelto,
        verificarEstadoNoTerminal("registrar una incidencia en");
        // o no en reparto
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de incidencia no puede ser nulo.");
        }
        if (estado != EstadoEnvio.EN_REPARTO) {
            throw new EstadoEnvioInvalidoException(
                    "Solo se pueden registrar incidencias en envios EN_REPARTO (estado actual: " + estado + ").");
        }
        String descripcionValidada = Validador.validarTextoNoVacio(descripcion, "descripcion de incidencia");
        String consecuencia;

        switch (tipo) {
            case DESTINATARIO_AUSENTE -> {
                intentosFallidos++;
                if (intentosFallidos >= MAX_INTENTOS_ENTREGA) {
                    this.estado = EstadoEnvio.DEVUELTO;
                    consecuencia = "Superado el maximo de " + MAX_INTENTOS_ENTREGA
                            + " intentos fallidos. Envio devuelto al remitente.";
                } else {
                    this.estado = EstadoEnvio.INCIDENCIA;
                    consecuencia = "Intento fallido " + intentosFallidos + "/" + MAX_INTENTOS_ENTREGA
                            + ". Queda pendiente de reintento de reparto.";
                }
            }
            case DIRECCION_ERRONEA -> {
                this.estado = EstadoEnvio.INCIDENCIA;
                this.pendienteCorregirDireccion = true;
                consecuencia = "Reparto retenido en INCIDENCIA. Requiere corregir direccion de destino o devolver el envio.";
            }
            case PAQUETE_DANADO -> {
                this.estado = EstadoEnvio.DEVUELTO;
                this.pendienteCorregirDireccion = false;
                if (this instanceof Asegurable asegurable) {
                    consecuencia = String.format(
                            Locale.US,
                            "Entrega cancelada y envio DEVUELTO por danos. Cobertura de seguro activada (valor declarado: %.2f EUR).",
                            asegurable.getValorDeclarado());
                } else {
                    consecuencia = "Entrega cancelada y envio DEVUELTO al remitente por danos.";
                }
            }
            case RETRASADO -> {
                this.diasRetraso++;
                this.estado = EstadoEnvio.INCIDENCIA;
                consecuencia = "Demora registrada (+1 dia). Nuevo plazo estimado: "
                        + getPlazoEstimadoDias() + " dia(s). Listo para retomar reparto.";
            }
            default -> throw new IllegalArgumentException("Tipo de incidencia no soportado: " + tipo);
        }

        Incidencia incidencia = new Incidencia(tipo, descripcionValidada, consecuencia);
        this.incidencias.add(incidencia);
        registrarEvento("Incidencia [" + tipo.getDescripcion() + "] " + descripcionValidada + " | " + consecuencia);
        return incidencia;
    }

    private void verificarEstadoNoTerminal(String accion) {
        // Falla si está entregado o devuelto
        if (estado == EstadoEnvio.ENTREGADO) {
            throw new EstadoEnvioInvalidoException(
                    "No se puede " + accion + " un envio ENTREGADO (" + id + ").");
        }
        if (estado == EstadoEnvio.DEVUELTO) {
            throw new EstadoEnvioInvalidoException(
                    "No se puede " + accion + " un envio DEVUELTO (" + id + ").");
        }
    }

    private void registrarEvento(String detalleIncidencia) {
        // Añade un nuevo registro al historial
        this.historial.add(new RegistroHistorial(this.estado, detalleIncidencia));
    }

    @Override
    public String toString() {
        // Devuelve información básica del envio
        return String.format(
                Locale.US,
                "%s | %s | %s -> %s | %.2f kg | %s | %.2f EUR",
                id,
                getTipoServicio(),
                origen,
                destino,
                pesoKg,
                estado,
                calcularPrecioFinal());
    }
}
