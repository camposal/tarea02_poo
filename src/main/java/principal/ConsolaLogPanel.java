package principal;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

class ConsolaLogPanel extends JPanel {
    // Esta clase se encarga de mostrar los logs y pruebas de la app

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JTextArea areaLog;
    private final JScrollPane scrollPane;
    private final JButton btnAlternar;
    private boolean expandida;

    ConsolaLogPanel() {
        super(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, java.awt.Color.GRAY));

        this.expandida = true;
        this.areaLog = new JTextArea();
        this.areaLog.setEditable(false);
        this.areaLog.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        this.areaLog.setLineWrap(true);
        this.areaLog.setWrapStyleWord(true);

        this.scrollPane = new JScrollPane(areaLog);
        this.scrollPane.setPreferredSize(new Dimension(0, 175));

        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JLabel titulo = new JLabel("Consola de logs y pruebas");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD));
        barraSuperior.add(titulo, BorderLayout.WEST);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.addActionListener(e -> areaLog.setText(""));

        this.btnAlternar = new JButton("Minimizar consola");
        this.btnAlternar.addActionListener(e -> alternarVisibilidad());

        botones.add(btnLimpiar);
        botones.add(btnAlternar);
        barraSuperior.add(botones, BorderLayout.EAST);

        add(barraSuperior, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void alternarVisibilidad() {
        // Colapsa/expande el area de texto conservando mensajes previos
        expandida = !expandida;
        scrollPane.setVisible(expandida);
        btnAlternar.setText(expandida ? "Minimizar consola" : "Mostrar consola");
        revalidate();
        repaint();
    }

    void log(String mensaje) {
        String hora = LocalTime.now().format(FORMATO_HORA);
        areaLog.append("[" + hora + "] " + mensaje + "\n");
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    void logError(String contexto, Throwable error) {
        String tipo = error.getClass().getSimpleName();
        log("[ERROR - " + contexto + "] (" + tipo + ") " + error.getMessage());
    }
}
