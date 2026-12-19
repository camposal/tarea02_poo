package envios;

public enum TipoIncidencia {
    DESTINATARIO_AUSENTE("Destinatario ausente"),
    DIRECCION_ERRONEA("Direccion erronea"),
    PAQUETE_DANADO("Paquete danado"),
    RETRASADO("Retrasado");

    private final String descripcion;

    TipoIncidencia(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
