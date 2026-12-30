package principal;

import clientes.Cliente;
import envios.Dimensiones;
import envios.Envio;
import envios.EnvioEstandar;
import envios.EnvioFragil;
import envios.EnvioInternacional;
import envios.EnvioRefrigerado;
import envios.EnvioUrgente;
import gestiones.SistemaCorreos;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

class PanelEnviosSeguimiento extends JPanel {
    // Panel que gestiona envios y seguimiento

    private final VentanaPrincipal ventana;
    private final SistemaCorreos sistema;

    private final JComboBox<VentanaPrincipal.ItemCombo> comboClientes;
    private final JComboBox<String> comboTipoEnvio;
    private final JTextField txtPeso;
    private final JTextField txtLargo;
    private final JTextField txtAncho;
    private final JTextField txtAlto;
    private final JTextField txtOrigen;
    private final JTextField txtDestino;
    private final JTextField txtPaisDestino;
    private final JTextField txtValorDeclarado;
    private final JTextField txtTemperatura;
    private final JCheckBox chkEmbalajeReforzado;

    private final DefaultTableModel modeloEnvios;
    private final JTable tablaEnvios;

    PanelEnviosSeguimiento(VentanaPrincipal ventana, SistemaCorreos sistema) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        this.ventana = ventana;
        this.sistema = sistema;

        this.comboClientes = new JComboBox<>();
        this.comboTipoEnvio = new JComboBox<>(
                new String[] { "ESTANDAR", "URGENTE", "INTERNACIONAL", "FRAGIL", "REFRIGERADO" });
        this.txtPeso = new JTextField("5.0", 5);
        this.txtLargo = new JTextField("40", 4);
        this.txtAncho = new JTextField("30", 4);
        this.txtAlto = new JTextField("20", 4);
        this.txtOrigen = new JTextField("A Coruna", 13);
        this.txtDestino = new JTextField("Calle Real 22, A Coruna", 18);
        this.txtPaisDestino = new JTextField("Portugal", 10);
        this.txtValorDeclarado = new JTextField("250.0", 6);
        this.txtTemperatura = new JTextField("4.0", 5);
        this.chkEmbalajeReforzado = new JCheckBox("Embalaje reforzado", true);

        this.modeloEnvios = new DefaultTableModel(
                new Object[] { "ID", "Servicio", "Bulto", "Cliente", "Peso (kg)", "Destino", "Estado", "Plazo (d)",
                        "Total (EUR)" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tablaEnvios = new JTable(modeloEnvios);
        this.tablaEnvios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        comboTipoEnvio.addActionListener(e -> actualizarCamposEspecificos());

        add(construirFormularioContratacion(), BorderLayout.NORTH);
        add(construirListadoEnvios(), BorderLayout.CENTER);
        actualizarCamposEspecificos();
    }

    private JPanel construirFormularioContratacion() {
        JPanel panel = new JPanel(new GridLayout(4, 1, 4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Contratar envio (presupuesto previo antes de confirmar)"));

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        fila1.add(new JLabel("Cliente:"));
        fila1.add(comboClientes);
        fila1.add(new JLabel("Servicio:"));
        fila1.add(comboTipoEnvio);
        fila1.add(new JLabel("Peso (kg):"));
        fila1.add(txtPeso);
        fila1.add(new JLabel("Dim cm (L x An x Al):"));
        fila1.add(txtLargo);
        fila1.add(txtAncho);
        fila1.add(txtAlto);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        fila2.add(new JLabel("Origen:"));
        fila2.add(txtOrigen);
        fila2.add(new JLabel("Destino:"));
        fila2.add(txtDestino);

        JPanel fila3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        fila3.add(new JLabel("Pais (Int.):"));
        fila3.add(txtPaisDestino);
        fila3.add(new JLabel("Valor declarado (EUR):"));
        fila3.add(txtValorDeclarado);
        fila3.add(new JLabel("Temp. objetivo (C):"));
        fila3.add(txtTemperatura);
        fila3.add(chkEmbalajeReforzado);

        JPanel fila4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        JButton btnSoloPresupuesto = new JButton("Solo presupuestar");
        btnSoloPresupuesto.addActionListener(e -> calcularSoloPresupuesto());
        JButton btnContratar = new JButton("Presupuestar y contratar");
        btnContratar.addActionListener(e -> presupuestarYContratar());
        fila4.add(btnSoloPresupuesto);
        fila4.add(btnContratar);

        panel.add(fila1);
        panel.add(fila2);
        panel.add(fila3);
        panel.add(fila4);
        return panel;
    }

    private JPanel construirListadoEnvios() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Envios registrados y seguimiento"));

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnSeguimiento = new JButton("Ver estado e historial");
        btnSeguimiento.addActionListener(e -> consultarSeguimientoSeleccionado());
        JButton btnCorregirDestino = new JButton("Corregir destino");
        btnCorregirDestino.addActionListener(e -> corregirDestinoSeleccionado());
        JButton btnCancelar = new JButton("Cancelar / Devolver");
        btnCancelar.addActionListener(e -> cancelarEnvioSeleccionado());

        acciones.add(btnSeguimiento);
        acciones.add(btnCorregirDestino);
        acciones.add(btnCancelar);

        panel.add(new JScrollPane(tablaEnvios), BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private void actualizarCamposEspecificos() {
        String tipo = (String) comboTipoEnvio.getSelectedItem();
        boolean esInternacional = "INTERNACIONAL".equals(tipo);
        boolean esFragil = "FRAGIL".equals(tipo);
        boolean esRefrigerado = "REFRIGERADO".equals(tipo);

        txtPaisDestino.setEnabled(esInternacional);
        txtValorDeclarado.setEnabled(esInternacional || esFragil || esRefrigerado);
        chkEmbalajeReforzado.setEnabled(esFragil);
        txtTemperatura.setEnabled(esRefrigerado);
    }

    private Envio construirEnvioBorrador() {
        VentanaPrincipal.ItemCombo clienteItem = (VentanaPrincipal.ItemCombo) comboClientes.getSelectedItem();
        if (clienteItem == null) {
            throw new IllegalArgumentException("No hay clientes registrados.");
        }
        Cliente cliente = sistema.getGestionClientes().obtenerPorId(clienteItem.id());
        double peso = VentanaPrincipal.parsearDouble(txtPeso.getText(), "peso (kg)");
        double largo = VentanaPrincipal.parsearDouble(txtLargo.getText(), "largo (cm)");
        double ancho = VentanaPrincipal.parsearDouble(txtAncho.getText(), "ancho (cm)");
        double alto = VentanaPrincipal.parsearDouble(txtAlto.getText(), "alto (cm)");
        Dimensiones dims = new Dimensiones(largo, ancho, alto);
        String origen = txtOrigen.getText();
        String destino = txtDestino.getText();
        String tipo = (String) comboTipoEnvio.getSelectedItem();

        return switch (tipo) {
            case "ESTANDAR" -> new EnvioEstandar(cliente, peso, dims, origen, destino);
            case "URGENTE" -> new EnvioUrgente(cliente, peso, dims, origen, destino);
            case "INTERNACIONAL" -> {
                double valor = VentanaPrincipal.parsearDouble(txtValorDeclarado.getText(), "valor declarado");
                yield new EnvioInternacional(cliente, peso, dims, origen, destino, txtPaisDestino.getText(), valor);
            }
            case "FRAGIL" -> {
                double valor = VentanaPrincipal.parsearDouble(txtValorDeclarado.getText(), "valor declarado");
                yield new EnvioFragil(cliente, peso, dims, origen, destino, valor, chkEmbalajeReforzado.isSelected());
            }
            case "REFRIGERADO" -> {
                double temp = VentanaPrincipal.parsearDouble(txtTemperatura.getText(), "temperatura objetivo (C)");
                double valor = VentanaPrincipal.parsearDouble(txtValorDeclarado.getText(), "valor declarado");
                yield new EnvioRefrigerado(cliente, peso, dims, origen, destino, temp, valor);
            }
            default -> throw new IllegalArgumentException("Tipo de envio no soportado: " + tipo);
        };
    }

    private void calcularSoloPresupuesto() {
        ventana.ejecutarAccion("Calcular presupuesto", () -> {
            Envio borrador = construirEnvioBorrador();
            String presupuesto = sistema.getGestionEnvios().calcularPresupuesto(borrador);
            ventana.log("\n" + presupuesto);
            JOptionPane.showMessageDialog(this, presupuesto, "Presupuesto previo", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void presupuestarYContratar() {
        ventana.ejecutarAccion("Contratar envio", () -> {
            Envio borrador = construirEnvioBorrador();
            String presupuesto = sistema.getGestionEnvios().calcularPresupuesto(borrador);
            ventana.log("\n" + presupuesto);

            int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    presupuesto + "\n\n¿Confirmar la contratacion de este envio?",
                    "Confirmar contratacion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE);

            if (respuesta == JOptionPane.YES_OPTION) {
                sistema.getGestionEnvios().contratarEnvio(borrador);
                ventana.log("Envio contratado y guardado: " + borrador);
                ventana.refrescarTodo();
            } else {
                ventana.log("Contratacion cancelada por el usuario.");
            }
        });
    }

    private void consultarSeguimientoSeleccionado() {
        ventana.ejecutarAccion("Consultar seguimiento", () -> {
            String envioId = obtenerEnvioSeleccionadoId();
            String seguimiento = sistema.getGestionEnvios().consultarSeguimiento(envioId);
            ventana.log("\n" + seguimiento);
            JOptionPane.showMessageDialog(this, seguimiento, "Seguimiento " + envioId, JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void corregirDestinoSeleccionado() {
        ventana.ejecutarAccion("Corregir destino", () -> {
            String envioId = obtenerEnvioSeleccionadoId();
            String nuevoDestino = JOptionPane.showInputDialog(this, "Nueva direccion de destino para " + envioId + ":");
            if (nuevoDestino == null) {
                return;
            }
            sistema.getGestionEnvios().corregirDestino(envioId, nuevoDestino);
            ventana.log("Destino de " + envioId + " actualizado a: " + nuevoDestino);
            ventana.refrescarTodo();
        });
    }

    private void cancelarEnvioSeleccionado() {
        ventana.ejecutarAccion("Cancelar envio", () -> {
            String envioId = obtenerEnvioSeleccionadoId();
            String motivo = JOptionPane.showInputDialog(this, "Motivo de cancelacion/devolucion para " + envioId + ":");
            if (motivo == null) {
                return;
            }
            sistema.getGestionEnvios().cancelarEnvio(envioId, motivo);
            ventana.log("Envio " + envioId + " cancelado/devuelto. Motivo: " + motivo);
            ventana.refrescarTodo();
        });
    }

    private String obtenerEnvioSeleccionadoId() {
        int fila = tablaEnvios.getSelectedRow();
        if (fila < 0) {
            throw new IllegalArgumentException("Selecciona primero un envio en la tabla.");
        }
        return (String) modeloEnvios.getValueAt(fila, 0);
    }

    void refrescar() {
        Object seleccionadoPrevio = comboClientes.getSelectedItem();
        String idPrevio = (seleccionadoPrevio instanceof VentanaPrincipal.ItemCombo ic) ? ic.id() : null;

        comboClientes.removeAllItems();
        for (Cliente c : sistema.getGestionClientes().listarTodos()) {
            VentanaPrincipal.ItemCombo item = new VentanaPrincipal.ItemCombo(
                    c.getId(), c.getId() + " - " + c.getNombre() + " (" + c.getTipoCliente() + ")");
            comboClientes.addItem(item);
            if (c.getId().equals(idPrevio)) {
                comboClientes.setSelectedItem(item);
            }
        }

        modeloEnvios.setRowCount(0);
        for (Envio e : sistema.getGestionEnvios().listarTodos()) {
            modeloEnvios.addRow(new Object[] {
                    e.getId(),
                    e.getTipoServicio(),
                    e.getCategoriaBulto(),
                    e.getCliente().getId() + " - " + e.getCliente().getNombre(),
                    String.format(Locale.US, "%.2f", e.getPesoKg()),
                    e.getDestino(),
                    e.getEstado(),
                    e.getPlazoEstimadoDias(),
                    String.format(Locale.US, "%.2f", e.calcularPrecioFinal())
            });
        }
    }
}
