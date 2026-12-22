package envios;

public enum TipoIncidencia {
    // Constantes (instancias static final) creadas usando constructor privado

    DESTINATARIO_AUSENTE("Destinatario ausente"),
    DIRECCION_ERRONEA("Direccion erronea"),
    PAQUETE_DANADO("Paquete danado"),
    RETRASADO("Retrasado");

    private final String descripcion;

    TipoIncidencia(String descripcion) {
        // Constructor que asocia la descripcion con cada constante del enum
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
