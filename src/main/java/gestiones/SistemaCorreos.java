package gestiones;

import memoria.BaseDatosDemo;

public class SistemaCorreos {

    private final BaseDatosDemo baseDatos;
    private final GestionClientes gestionClientes;
    private final GestionEnvios gestionEnvios;
    private final GestionReparto gestionReparto;

    public SistemaCorreos() {
        this(true);
    }

    public SistemaCorreos(boolean cargarDemo) {
        this.baseDatos = new BaseDatosDemo(cargarDemo);
        this.gestionClientes = new GestionClientes(baseDatos.getClientes(), baseDatos.getEnvios());
        this.gestionEnvios = new GestionEnvios(baseDatos.getEnvios(), baseDatos.getClientes());
        this.gestionReparto = new GestionReparto(
                baseDatos.getVehiculos(),
                baseDatos.getRepartidores(),
                baseDatos.getEnvios(),
                baseDatos.getRutas());
    }

    public BaseDatosDemo getBaseDatos() {
        return baseDatos;
    }

    public GestionClientes getGestionClientes() {
        return gestionClientes;
    }

    public GestionEnvios getGestionEnvios() {
        return gestionEnvios;
    }

    public GestionReparto getGestionReparto() {
        return gestionReparto;
    }

    public String obtenerResumenInicial() {
        return baseDatos.generarResumen() + "\n" + gestionEnvios.consultarTarifasActuales();
    }
}
