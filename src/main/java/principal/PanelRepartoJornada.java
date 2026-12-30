package principal;

import envios.Envio;
import envios.EstadoEnvio;
import envios.Incidencia;
import envios.TipoIncidencia;
import gestiones.SistemaCorreos;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import reparto.EstadoRuta;
import reparto.Repartidor;
import reparto.Ruta;

class PanelRepartoJornada extends JPanel {
    // Panel que gestiona la planificacion de rutas y la simulacion de jornada

    private final VentanaPrincipal ventana;
    private final SistemaCorreos sistema;

    private final JComboBox<VentanaPrincipal.ItemCombo> comboRepartidores;
    private final JComboBox<VentanaPrincipal.ItemCombo> comboRutasPlanificadas;
    private final JComboBox<VentanaPrincipal.ItemCombo> comboEnviosElegibles;

    private final DefaultTableModel modeloRutas;
    private final JTable tablaRutas;

    private final JComboBox<VentanaPrincipal.ItemCombo> comboEnviosEnReparto;
    private final JComboBox<TipoIncidencia> comboTipoIncidencia;

    PanelRepartoJornada(VentanaPrincipal ventana, SistemaCorreos sistema) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        this.ventana = ventana;
        this.sistema = sistema;

        this.comboRepartidores = new JComboBox<>();
        this.comboRutasPlanificadas = new JComboBox<>();
        this.comboEnviosElegibles = new JComboBox<>();

        this.modeloRutas = new DefaultTableModel(
                new Object[] { "ID Ruta", "Fecha", "Estado", "Repartidor", "Vehiculo", "Envios", "Peso (kg)" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tablaRutas = new JTable(modeloRutas);
        this.tablaRutas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        this.comboEnviosEnReparto = new JComboBox<>();
        this.comboTipoIncidencia = new JComboBox<>(TipoIncidencia.values());

        add(construirSeccionPlanificacion(), BorderLayout.NORTH);
        add(construirTablaRutas(), BorderLayout.CENTER);
        add(construirSeccionEjecucion(), BorderLayout.SOUTH);
    }

    private JPanel construirSeccionPlanificacion() {
        JPanel panel = new JPanel(new GridLayout(3, 1, 4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Planificacion del reparto y simulacion automatica"));

        JPanel filaAuto = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnPlanificarAuto = new JButton("Planificar reparto automatico");
        btnPlanificarAuto.addActionListener(e -> planificarAutomatico());
        JButton btnSimular = new JButton("Simular jornada completa");
        btnSimular.addActionListener(e -> simularJornada());
        JButton btnNuevaJornada = new JButton("Iniciar nueva jornada");
        btnNuevaJornada.addActionListener(e -> iniciarNuevaJornada());
        filaAuto.add(btnPlanificarAuto);
        filaAuto.add(btnSimular);
        filaAuto.add(btnNuevaJornada);

        JPanel filaCrearRuta = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filaCrearRuta.add(new JLabel("Planificacion manual -> Repartidor:"));
        filaCrearRuta.add(comboRepartidores);
        JButton btnCrearRuta = new JButton("Crear ruta");
        btnCrearRuta.addActionListener(e -> crearRutaManual());
        filaCrearRuta.add(btnCrearRuta);

        JPanel filaAsignar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filaAsignar.add(new JLabel("Ruta planificada:"));
        filaAsignar.add(comboRutasPlanificadas);
        filaAsignar.add(new JLabel("Envio elegible:"));
        filaAsignar.add(comboEnviosElegibles);
        JButton btnAsignar = new JButton("Asignar envio a ruta");
        btnAsignar.addActionListener(e -> asignarEnvioManual());
        filaAsignar.add(btnAsignar);

        panel.add(filaAuto);
        panel.add(filaCrearRuta);
        panel.add(filaAsignar);
        return panel;
    }

    private JPanel construirTablaRutas() {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Rutas registradas"));
        panel.add(new JScrollPane(tablaRutas), BorderLayout.CENTER);
        return panel;
    }

    private JPanel construirSeccionEjecucion() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Control manual de ruta y envios en reparto"));

        JPanel filaRuta = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnResumen = new JButton("Ver resumen ruta");
        btnResumen.addActionListener(e -> verResumenRuta());
        JButton btnIniciar = new JButton("Iniciar ruta seleccionada");
        btnIniciar.addActionListener(e -> iniciarRutaSeleccionada());
        JButton btnFinalizar = new JButton("Finalizar ruta seleccionada");
        btnFinalizar.addActionListener(e -> finalizarRutaSeleccionada());
        filaRuta.add(btnResumen);
        filaRuta.add(btnIniciar);
        filaRuta.add(btnFinalizar);

        JPanel filaEnvio = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filaEnvio.add(new JLabel("Envio en reparto:"));
        filaEnvio.add(comboEnviosEnReparto);
        JButton btnEntregar = new JButton("Marcar entregado");
        btnEntregar.addActionListener(e -> marcarEntregadoManual());
        filaEnvio.add(btnEntregar);
        filaEnvio.add(new JLabel(" | Incidencia:"));
        filaEnvio.add(comboTipoIncidencia);
        JButton btnIncidencia = new JButton("Registrar incidencia");
        btnIncidencia.addActionListener(e -> registrarIncidenciaManual());
        filaEnvio.add(btnIncidencia);

        panel.add(filaRuta);
        panel.add(filaEnvio);
        return panel;
    }

    private void planificarAutomatico() {
        ventana.ejecutarAccion("Planificar reparto automatico", () -> {
            String informe = sistema.getGestionReparto().planificarRepartoDelDia(LocalDate.now());
            ventana.log("\n" + informe);
            ventana.refrescarTodo();
        });
    }

    private void simularJornada() {
        ventana.ejecutarAccion("Simular jornada", () -> {
            String informe = sistema.getGestionReparto().simularJornada(LocalDate.now());
            ventana.log("\n" + informe);
            ventana.refrescarTodo();
        });
    }

    private void iniciarNuevaJornada() {
        ventana.ejecutarAccion("Iniciar nueva jornada", () -> {
            String msg = sistema.getGestionReparto().iniciarNuevaJornada();
            ventana.log(msg);
            ventana.refrescarTodo();
        });
    }

    private void crearRutaManual() {
        ventana.ejecutarAccion("Crear ruta manual", () -> {
            VentanaPrincipal.ItemCombo rep = (VentanaPrincipal.ItemCombo) comboRepartidores.getSelectedItem();
            if (rep == null) {
                throw new IllegalArgumentException("No hay repartidores disponibles.");
            }
            Ruta ruta = sistema.getGestionReparto().crearRuta(rep.id(), LocalDate.now());
            ventana.log("Ruta creada: " + ruta);
            ventana.refrescarTodo();
        });
    }

    private void asignarEnvioManual() {
        ventana.ejecutarAccion("Asignar envio a ruta", () -> {
            VentanaPrincipal.ItemCombo ruta = (VentanaPrincipal.ItemCombo) comboRutasPlanificadas.getSelectedItem();
            VentanaPrincipal.ItemCombo envio = (VentanaPrincipal.ItemCombo) comboEnviosElegibles.getSelectedItem();
            if (ruta == null) {
                throw new IllegalArgumentException("No hay ninguna ruta planificada. Crea una primero.");
            }
            if (envio == null) {
                throw new IllegalArgumentException("No hay envios elegibles para asignar.");
            }
            sistema.getGestionReparto().asignarEnvioARuta(ruta.id(), envio.id());
            ventana.log("Envio " + envio.id() + " asignado correctamente a " + ruta.id() + ".");
            ventana.refrescarTodo();
        });
    }

    private void verResumenRuta() {
        ventana.ejecutarAccion("Consultar resumen de ruta", () -> {
            String rutaId = obtenerRutaSeleccionadaId();
            String resumen = sistema.getGestionReparto().obtenerRutaPorId(rutaId).generarResumen();
            ventana.log("\n" + resumen);
            JOptionPane.showMessageDialog(this, resumen, "Resumen " + rutaId, JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void iniciarRutaSeleccionada() {
        ventana.ejecutarAccion("Iniciar ruta", () -> {
            String rutaId = obtenerRutaSeleccionadaId();
            sistema.getGestionReparto().iniciarRuta(rutaId);
            ventana.log("Ruta " + rutaId + " iniciada (envios priorizados y puestos en reparto).");
            ventana.refrescarTodo();
        });
    }

    private void finalizarRutaSeleccionada() {
        ventana.ejecutarAccion("Finalizar ruta", () -> {
            String rutaId = obtenerRutaSeleccionadaId();
            sistema.getGestionReparto().finalizarRuta(rutaId);
            ventana.log("Ruta " + rutaId + " finalizada correctamente.");
            ventana.refrescarTodo();
        });
    }

    private void marcarEntregadoManual() {
        ventana.ejecutarAccion("Registrar entrega", () -> {
            VentanaPrincipal.ItemCombo envio = (VentanaPrincipal.ItemCombo) comboEnviosEnReparto.getSelectedItem();
            if (envio == null) {
                throw new IllegalArgumentException("No hay envios en reparto.");
            }
            sistema.getGestionEnvios().registrarEntrega(envio.id());
            ventana.log("Envio " + envio.id() + " marcado como entregado.");
            ventana.refrescarTodo();
        });
    }

    private void registrarIncidenciaManual() {
        ventana.ejecutarAccion("Registrar incidencia", () -> {
            VentanaPrincipal.ItemCombo envio = (VentanaPrincipal.ItemCombo) comboEnviosEnReparto.getSelectedItem();
            if (envio == null) {
                throw new IllegalArgumentException("No hay envios en reparto.");
            }
            TipoIncidencia tipo = (TipoIncidencia) comboTipoIncidencia.getSelectedItem();
            String desc = JOptionPane.showInputDialog(this, "Descripcion de la incidencia (" + tipo + "):");
            if (desc == null) {
                return;
            }
            Incidencia inc = sistema.getGestionEnvios().registrarIncidencia(envio.id(), tipo, desc);
            ventana.log("Incidencia en " + envio.id() + ": " + inc);
            ventana.refrescarTodo();
        });
    }

    private String obtenerRutaSeleccionadaId() {
        int fila = tablaRutas.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Selecciona primero una ruta en la tabla.");
        }
        return (String) modeloRutas.getValueAt(fila, 0);
    }

    void refrescar() {
        comboRepartidores.removeAllItems();
        for (Repartidor r : sistema.getGestionReparto().listarRepartidores()) {
            comboRepartidores.addItem(new VentanaPrincipal.ItemCombo(
                    r.getId(),
                    r.getId() + " - " + r.getNombre() + " [" + r.getVehiculo().getTipoVehiculo()
                            + ", carga " + r.getEnviosAsignadosHoy() + "/" + r.getMaxEnviosDiarios() + "]"));
        }

        comboRutasPlanificadas.removeAllItems();
        modeloRutas.setRowCount(0);
        for (Ruta r : sistema.getGestionReparto().listarRutas()) {
            modeloRutas.addRow(new Object[] {
                    r.getId(),
                    r.getFecha(),
                    r.getEstado(),
                    r.getRepartidor().getNombre(),
                    r.getRepartidor().getVehiculo().getTipoVehiculo(),
                    r.getTotalEnvios(),
                    String.format(Locale.US, "%.2f", r.getPesoActualKg())
            });
            if (r.getEstado() == EstadoRuta.PLANIFICADA) {
                comboRutasPlanificadas.addItem(new VentanaPrincipal.ItemCombo(
                        r.getId(), r.getId() + " - " + r.getRepartidor().getNombre()
                                + " (" + r.getRepartidor().getVehiculo().getTipoVehiculo() + ")"));
            }
        }

        comboEnviosElegibles.removeAllItems();
        for (Envio e : sistema.getGestionEnvios().listarElegiblesParaReparto()) {
            comboEnviosElegibles.addItem(new VentanaPrincipal.ItemCombo(
                    e.getId(), e.getId() + " - " + e.getTipoServicio() + " (" + e.getEstado() + ")"));
        }

        comboEnviosEnReparto.removeAllItems();
        for (Envio e : sistema.getGestionEnvios().listarPorEstado(EstadoEnvio.EN_REPARTO)) {
            comboEnviosEnReparto.addItem(new VentanaPrincipal.ItemCombo(
                    e.getId(), e.getId() + " - " + e.getTipoServicio() + " -> " + e.getDestino()));
        }
    }
}
