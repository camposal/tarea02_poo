package envios;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import utilidades.Validador;

public final class Incidencia {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final TipoIncidencia tipo;
    private final String descripcion;
    private final String consecuencia;
    private final LocalDateTime fechaHora;

    public Incidencia(TipoIncidencia tipo, String descripcion, String consecuencia) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de incidencia no puede ser nulo.");
        }
        this.tipo = tipo;
        this.descripcion = Validador.validarTextoNoVacio(descripcion, "descripcion de incidencia");
        this.consecuencia = Validador.validarTextoNoVacio(consecuencia, "consecuencia de incidencia");
        this.fechaHora = LocalDateTime.now();
    }

    public TipoIncidencia getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getConsecuencia() {
        return consecuencia;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    @Override
    public String toString() {
        return "[" + fechaHora.format(FORMATO_FECHA) + "] "
                + tipo.getDescripcion() + ": " + descripcion
                + " -> " + consecuencia;
    }
}
