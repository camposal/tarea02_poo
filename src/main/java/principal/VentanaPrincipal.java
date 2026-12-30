package principal;

import excepciones.ExcepcionCorreos;
import gestiones.SistemaCorreos;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class VentanaPrincipal extends JFrame {

    private static final Color COLOR_FONDO_CORREOS = new Color(255, 224, 102);

    // Envoltorio ligero para mostrar etiquetas legibles en JComboBox conservando el
    // ID
    record ItemCombo(String id, String etiqueta) {
        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private final SistemaCorreos sistema;
    private final ConsolaLogPanel consola;
    private final PanelClientesFlota panelClientesFlota;
    private final PanelEnviosSeguimiento panelEnviosSeguimiento;
    private final PanelRepartoJornada panelRepartoJornada;

    public VentanaPrincipal() {
        super("Correos - Sistema de Gestion de Mensajeria");
        this.sistema = new SistemaCorreos();
        this.consola = new ConsolaLogPanel();
        this.panelClientesFlota = new PanelClientesFlota(this, sistema);
        this.panelEnviosSeguimiento = new PanelEnviosSeguimiento(this, sistema);
        this.panelRepartoJornada = new PanelRepartoJornada(this, sistema);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Clientes, Flota y Tarifas", panelClientesFlota);
        pestanas.addTab("Envios y Seguimiento", panelEnviosSeguimiento);
        pestanas.addTab("Reparto y Simulacion", panelRepartoJornada);
        pestanas.addChangeListener(e -> refrescarTodo());

        add(pestanas, BorderLayout.CENTER);
        add(consola, BorderLayout.SOUTH);

        aplicarFondoAmarillo(getContentPane());
        refrescarTodo();
        consola.log(sistema.obtenerResumenInicial());
    }

    // Aplica fondo amarillo (estilo Correos) a paneles y pestañas
    private void aplicarFondoAmarillo(Container contenedor) {
        if (contenedor instanceof JPanel || contenedor instanceof JTabbedPane || contenedor == getContentPane()) {
            contenedor.setBackground(COLOR_FONDO_CORREOS);
        }
        for (Component comp : contenedor.getComponents()) {
            if (comp instanceof JCheckBox checkBox) {
                checkBox.setOpaque(false);
            } else if (comp instanceof Container hijo) {
                aplicarFondoAmarillo(hijo);
            }
        }
    }

    void log(String mensaje) {
        consola.log(mensaje);
    }

    void refrescarTodo() {
        panelClientesFlota.refrescar();
        panelEnviosSeguimiento.refrescar();
        panelRepartoJornada.refrescar();
    }

    void ejecutarAccion(String accion, Runnable tarea) {
        // Ejecuta acciones de interfaz capturando errores sin tumbar la app

        try {
            tarea.run();
        } catch (ExcepcionCorreos | IllegalArgumentException ex) {
            consola.logError(accion, ex);
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    accion + " - Aviso",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            consola.logError(accion, ex);
            JOptionPane.showMessageDialog(
                    this,
                    "Error inesperado: " + ex.getMessage(),
                    accion + " - Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    static double parsearDouble(String texto, String campo) {
        if (texto == null || texto.strip().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede estar vacio.");
        }
        try {
            return Double.parseDouble(texto.strip().replace(",", "."));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un numero valido.");
        }
    }

    static int parsearEntero(String texto, String campo) {
        if (texto == null || texto.strip().isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " no puede estar vacio.");
        }
        try {
            return Integer.parseInt(texto.strip());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + campo + " debe ser un numero entero valido.");
        }
    }
}
