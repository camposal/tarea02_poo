package principal;

import clientes.Cliente;
import clientes.TipoCliente;
import gestiones.SistemaCorreos;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import reparto.Repartidor;
import utilidades.Tarifas;
import vehiculos.Camion;
import vehiculos.Furgoneta;
import vehiculos.FurgonetaRefrigerada;
import vehiculos.Moto;
import vehiculos.Vehiculo;

class PanelClientesFlota extends JPanel {
    // Panel que gestiona clientes, vehiculos, repartidores y tarifas globales

    private final VentanaPrincipal ventana;
    private final SistemaCorreos sistema;

    private final DefaultTableModel modeloClientes;
    private final JTable tablaClientes;
    private final JComboBox<TipoCliente> comboTipoCliente;
    private final JTextField txtNifCliente;
    private final JTextField txtNombreCliente;
    private final JTextField txtCorreoCliente;
    private final JTextField txtDescuentoEmpresa;

    private final DefaultTableModel modeloRepartidores;
    private final JTable tablaRepartidores;
    private final JComboBox<String> comboTipoVehiculo;
    private final JTextField txtMatricula;
    private final JTextField txtDniRepartidor;
    private final JTextField txtNombreRepartidor;
    private final JComboBox<VentanaPrincipal.ItemCombo> comboVehiculosLibres;
    private final JTextField txtMaxDiario;

    private final JTextField txtTarifaKg;
    private final JTextField txtCombustible;
    private final JTextField txtIva;

    PanelClientesFlota(VentanaPrincipal ventana, SistemaCorreos sistema) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        this.ventana = ventana;
        this.sistema = sistema;

        this.modeloClientes = crearModeloSoloLectura("ID", "Tipo", "NIF", "Nombre", "Correo", "Facturacion");
        this.tablaClientes = new JTable(modeloClientes);
        this.tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.comboTipoCliente = new JComboBox<>(TipoCliente.values());
        this.txtNifCliente = new JTextField(10);
        this.txtNombreCliente = new JTextField(14);
        this.txtCorreoCliente = new JTextField(16);
        this.txtDescuentoEmpresa = new JTextField(5);

        this.modeloRepartidores = crearModeloSoloLectura(
                "ID", "Nombre", "DNI", "Carga hoy", "Vehiculo", "Matricula", "Veh. operativo");
        this.tablaRepartidores = new JTable(modeloRepartidores);
        this.tablaRepartidores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.comboTipoVehiculo = new JComboBox<>(
                new String[] { "MOTO", "FURGONETA", "FURGONETA REFRIGERADA", "CAMION" });
        this.txtMatricula = new JTextField(9);
        this.txtDniRepartidor = new JTextField(10);
        this.txtNombreRepartidor = new JTextField(13);
        this.comboVehiculosLibres = new JComboBox<>();
        this.txtMaxDiario = new JTextField("4", 4);

        this.txtTarifaKg = new JTextField(5);
        this.txtCombustible = new JTextField(5);
        this.txtIva = new JTextField(5);

        JPanel centro = new JPanel(new GridLayout(2, 1, 8, 8));
        centro.add(construirSeccionClientes());
        centro.add(construirSeccionFlota());

        add(centro, BorderLayout.CENTER);
        add(construirSeccionTarifas(), BorderLayout.SOUTH);
    }

    private JPanel construirSeccionClientes() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Clientes y facturacion"));

        JPanel alta = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        alta.add(new JLabel("Tipo:"));
        alta.add(comboTipoCliente);
        alta.add(new JLabel("NIF:"));
        alta.add(txtNifCliente);
        alta.add(new JLabel("Nombre:"));
        alta.add(txtNombreCliente);
        alta.add(new JLabel("Correo:"));
        alta.add(txtCorreoCliente);

        JButton btnRegistrarCliente = new JButton("Registrar cliente");
        btnRegistrarCliente.addActionListener(e -> registrarCliente());
        alta.add(btnRegistrarCliente);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnFacturacion = new JButton("Ver facturacion cliente");
        btnFacturacion.addActionListener(e -> mostrarFacturacionSeleccionada());
        acciones.add(btnFacturacion);

        acciones.add(new JLabel(" | Descuento empresas (%):"));
        acciones.add(txtDescuentoEmpresa);
        JButton btnActualizarDesc = new JButton("Actualizar descuento");
        btnActualizarDesc.addActionListener(e -> actualizarDescuento());
        acciones.add(btnActualizarDesc);

        panel.add(alta, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaClientes), BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel construirSeccionFlota() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Vehiculos y repartidores"));

        JPanel formularios = new JPanel(new GridLayout(2, 1, 4, 4));

        JPanel filaVehiculo = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filaVehiculo.add(new JLabel("Nuevo vehiculo:"));
        filaVehiculo.add(comboTipoVehiculo);
        filaVehiculo.add(new JLabel("Matricula:"));
        filaVehiculo.add(txtMatricula);
        JButton btnRegistrarVehiculo = new JButton("Registrar vehiculo");
        btnRegistrarVehiculo.addActionListener(e -> registrarVehiculo());
        filaVehiculo.add(btnRegistrarVehiculo);

        JPanel filaRepartidor = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filaRepartidor.add(new JLabel("Nuevo repartidor DNI:"));
        filaRepartidor.add(txtDniRepartidor);
        filaRepartidor.add(new JLabel("Nombre:"));
        filaRepartidor.add(txtNombreRepartidor);
        filaRepartidor.add(new JLabel("Vehiculo libre:"));
        filaRepartidor.add(comboVehiculosLibres);
        filaRepartidor.add(new JLabel("Max/dia:"));
        filaRepartidor.add(txtMaxDiario);
        JButton btnRegistrarRep = new JButton("Registrar repartidor");
        btnRegistrarRep.addActionListener(e -> registrarRepartidor());
        filaRepartidor.add(btnRegistrarRep);

        formularios.add(filaVehiculo);
        formularios.add(filaRepartidor);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnCambiarMax = new JButton("Cambiar maximo diario");
        btnCambiarMax.addActionListener(e -> cambiarMaximoDiario());
        JButton btnAlternarVehiculo = new JButton("Alternar disponibilidad vehiculo");
        btnAlternarVehiculo.addActionListener(e -> alternarDisponibilidadVehiculo());
        acciones.add(btnCambiarMax);
        acciones.add(btnAlternarVehiculo);

        panel.add(formularios, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaRepartidores), BorderLayout.CENTER);
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel construirSeccionTarifas() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Tarifas globales (centralizadas)"));
        panel.add(new JLabel("Base EUR/kg:"));
        panel.add(txtTarifaKg);
        panel.add(new JLabel("Recargo combustible (ej. 0.12):"));
        panel.add(txtCombustible);
        panel.add(new JLabel("IVA (ej. 0.21):"));
        panel.add(txtIva);
        JButton btnGuardarTarifas = new JButton("Actualizar tarifas");
        btnGuardarTarifas.addActionListener(e -> actualizarTarifas());
        panel.add(btnGuardarTarifas);
        return panel;
    }

    private void registrarCliente() {
        ventana.ejecutarAccion("Registrar cliente", () -> {
            TipoCliente tipo = (TipoCliente) comboTipoCliente.getSelectedItem();
            String nif = txtNifCliente.getText();
            String nombre = txtNombreCliente.getText();
            String correo = txtCorreoCliente.getText();

            Cliente creado = (tipo == TipoCliente.EMPRESA)
                    ? sistema.getGestionClientes().registrarEmpresa(nif, nombre, correo)
                    : sistema.getGestionClientes().registrarParticular(nif, nombre, correo);

            txtNifCliente.setText("");
            txtNombreCliente.setText("");
            txtCorreoCliente.setText("");
            ventana.log("Cliente registrado: " + creado.getId() + " - " + creado.getNombre()
                    + " [" + creado.getTipoCliente() + "]");
            ventana.refrescarTodo();
        });
    }

    private void mostrarFacturacionSeleccionada() {
        ventana.ejecutarAccion("Consultar facturacion", () -> {
            int fila = tablaClientes.getSelectedRow();
            if (fila < 0) {
                throw new IllegalArgumentException("Selecciona primero un cliente en la tabla.");
            }
            String clienteId = (String) modeloClientes.getValueAt(fila, 0);
            String resumen = sistema.getGestionClientes().generarResumenFacturacion(clienteId);
            ventana.log("\n" + resumen);
            JOptionPane.showMessageDialog(this, resumen, "Facturacion " + clienteId, JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void actualizarDescuento() {
        ventana.ejecutarAccion("Actualizar descuento empresas", () -> {
            double nuevo = VentanaPrincipal.parsearDouble(txtDescuentoEmpresa.getText(), "descuento empresas");
            sistema.getGestionClientes().actualizarDescuentoEmpresas(nuevo);
            ventana.log(String.format(Locale.US, "Descuento global de empresas actualizado a %.2f%%.", nuevo));
            ventana.refrescarTodo();
        });
    }

    private void registrarVehiculo() {
        ventana.ejecutarAccion("Registrar vehiculo", () -> {
            String tipo = (String) comboTipoVehiculo.getSelectedItem();
            String matricula = txtMatricula.getText();
            Vehiculo vehiculo = switch (tipo) {
                case "MOTO" -> new Moto(matricula);
                case "FURGONETA" -> new Furgoneta(matricula);
                case "FURGONETA REFRIGERADA" -> new FurgonetaRefrigerada(matricula);
                case "CAMION" -> new Camion(matricula);
                default -> throw new IllegalArgumentException("Tipo de vehiculo no reconocido: " + tipo);
            };
            sistema.getGestionReparto().registrarVehiculo(vehiculo);
            txtMatricula.setText("");
            ventana.log("Vehiculo registrado: " + vehiculo);
            ventana.refrescarTodo();
        });
    }

    private void registrarRepartidor() {
        ventana.ejecutarAccion("Registrar repartidor", () -> {
            VentanaPrincipal.ItemCombo seleccionado = (VentanaPrincipal.ItemCombo) comboVehiculosLibres
                    .getSelectedItem();
            if (seleccionado == null) {
                throw new IllegalArgumentException(
                        "No hay vehiculos libres disponibles. Registra uno primero.");
            }
            int maxDiario = VentanaPrincipal.parsearEntero(txtMaxDiario.getText(), "maximo diario");
            Repartidor creado = sistema.getGestionReparto().registrarRepartidor(
                    txtDniRepartidor.getText(),
                    txtNombreRepartidor.getText(),
                    seleccionado.id(),
                    maxDiario);
            txtDniRepartidor.setText("");
            txtNombreRepartidor.setText("");
            ventana.log("Repartidor registrado: " + creado);
            ventana.refrescarTodo();
        });
    }

    private void cambiarMaximoDiario() {
        ventana.ejecutarAccion("Actualizar maximo diario", () -> {
            int fila = tablaRepartidores.getSelectedRow();
            if (fila < 0) {
                throw new IllegalArgumentException("Selecciona primero un repartidor en la tabla.");
            }
            String repId = (String) modeloRepartidores.getValueAt(fila, 0);
            String entrada = JOptionPane.showInputDialog(this, "Nuevo maximo diario para " + repId + ":");
            if (entrada == null) {
                return;
            }
            int nuevoMax = VentanaPrincipal.parsearEntero(entrada, "maximo diario");
            sistema.getGestionReparto().actualizarMaximoReparto(repId, nuevoMax);
            ventana.log("Maximo diario de " + repId + " actualizado a " + nuevoMax + ".");
            ventana.refrescarTodo();
        });
    }

    private void alternarDisponibilidadVehiculo() {
        ventana.ejecutarAccion("Cambiar disponibilidad vehiculo", () -> {
            int fila = tablaRepartidores.getSelectedRow();
            if (fila < 0) {
                throw new IllegalArgumentException("Selecciona primero un repartidor en la tabla.");
            }
            String repId = (String) modeloRepartidores.getValueAt(fila, 0);
            Repartidor rep = sistema.getGestionReparto().obtenerRepartidorPorId(repId);
            Vehiculo vehiculo = rep.getVehiculo();
            boolean nuevoEstado = !vehiculo.isDisponible();
            sistema.getGestionReparto().cambiarDisponibilidadVehiculo(vehiculo.getId(), nuevoEstado);
            ventana.log("Vehiculo " + vehiculo.getId() + " marcado como "
                    + (nuevoEstado ? "DISPONIBLE" : "NO DISPONIBLE") + ".");
            ventana.refrescarTodo();
        });
    }

    private void actualizarTarifas() {
        ventana.ejecutarAccion("Actualizar tarifas globales", () -> {
            double base = VentanaPrincipal.parsearDouble(txtTarifaKg.getText(), "tarifa base por kg");
            double comb = VentanaPrincipal.parsearDouble(txtCombustible.getText(), "recargo combustible");
            double iva = VentanaPrincipal.parsearDouble(txtIva.getText(), "IVA");
            sistema.getGestionEnvios().actualizarTarifas(base, comb, iva);
            ventana.log("Tarifas actualizadas -> " + sistema.getGestionEnvios().consultarTarifasActuales());
            ventana.refrescarTodo();
        });
    }

    void refrescar() {
        modeloClientes.setRowCount(0);
        for (Cliente c : sistema.getGestionClientes().listarTodos()) {
            modeloClientes.addRow(new Object[] {
                    c.getId(), c.getTipoCliente(), c.getNif(), c.getNombre(), c.getCorreo(), c.getFacturacion()
            });
        }
        txtDescuentoEmpresa
                .setText(String.format(Locale.US, "%.2f", sistema.getGestionClientes().getDescuentoEmpresas()));

        modeloRepartidores.setRowCount(0);
        for (Repartidor r : sistema.getGestionReparto().listarRepartidores()) {
            Vehiculo v = r.getVehiculo();
            modeloRepartidores.addRow(new Object[] {
                    r.getId(),
                    r.getNombre(),
                    r.getDni(),
                    r.getEnviosAsignadosHoy() + "/" + r.getMaxEnviosDiarios(),
                    v.getId() + " (" + v.getTipoVehiculo() + ")",
                    v.getMatricula(),
                    v.isDisponible() ? "SI" : "NO"
            });
        }

        comboVehiculosLibres.removeAllItems();
        List<Vehiculo> libres = sistema.getGestionReparto().listarVehiculosSinAsignar();
        for (Vehiculo v : libres) {
            comboVehiculosLibres.addItem(new VentanaPrincipal.ItemCombo(
                    v.getId(), v.getId() + " - " + v.getTipoVehiculo() + " (" + v.getMatricula() + ")"));
        }

        txtTarifaKg.setText(String.format(Locale.US, "%.2f", Tarifas.getTarifaBasePorKg()));
        txtCombustible.setText(String.format(Locale.US, "%.2f", Tarifas.getRecargoCombustible()));
        txtIva.setText(String.format(Locale.US, "%.2f", Tarifas.getIva()));
    }

    private DefaultTableModel crearModeloSoloLectura(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
