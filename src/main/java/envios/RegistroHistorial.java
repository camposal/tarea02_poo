package envios;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import utilidades.Validador;

public final class RegistroHistorial {
    // Clase inmutable que registra estado y detalle de un envio

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final LocalDateTime fechaHora;
    private final EstadoEnvio estado;
    private final String detalle;

    public RegistroHistorial(EstadoEnvio estado, String detalle) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del historial no puede ser nulo.");
        }
        this.fechaHora = LocalDateTime.now();
        this.estado = estado;
        this.detalle = Validador.validarTextoNoVacio(detalle, "detalle del historial");
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoEnvio getEstado() {
        return estado;
    }

    public String getDetalle() {
        return detalle;
    }

    @Override
    public String toString() {
        return "[" + fechaHora.format(FORMATO_FECHA) + "] (" + estado + ") " + detalle;
    }
}
