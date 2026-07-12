package vista;

import controlador.Controlador;
import modelo.Pagina;
import modelo.Resultado;
import util.LectorArchivo;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * Interfaz gráfica sencilla (Swing) que permite configurar e interactuar con
 * los dos simuladores: traducción de direcciones y reemplazo de páginas.
 */
public class VentanaPrincipal extends JFrame {

    private final Controlador controlador = new Controlador();

    // ---- Componentes: Traducción de direcciones ----
    private JTextField campoTamMemoriaVirtual;
    private JTextField campoTamPagina;
    private JTextField campoNumMarcos;
    private JTextField campoDireccionVirtual;
    private JLabel etiquetaResultadoTraduccion;
    private DefaultTableModel modeloTablaPaginas;
    private DefaultTableModel modeloMemoriaFisica;

    // ---- Componentes: Reemplazo de páginas ----
    private JTextField campoReferencias;
    private JSpinner spinnerMarcos;
    private JComboBox<String> comboAlgoritmo;
    private DefaultTableModel modeloPasosReemplazo;
    private JLabel etiquetaTotales;

    public VentanaPrincipal() {
        super("Simulador de Administracion de Memoria - Sistemas Operativos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        JTabbedPane pestañas = new JTabbedPane();
        pestañas.addTab("1. Traduccion de Direcciones", construirPanelTraduccion());
        pestañas.addTab("2. Reemplazo de Paginas", construirPanelReemplazo());

        add(pestañas);
    }

    // =========================================================
    // Panel 1: Traducción de direcciones virtuales a físicas
    // =========================================================
    private JPanel construirPanelTraduccion() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ---- Panel de configuración ----
        JPanel configPanel = new JPanel();
        configPanel.setLayout(new BoxLayout(configPanel, BoxLayout.Y_AXIS));
        configPanel.setBorder(BorderFactory.createTitledBorder("Configuracion de la memoria (paginacion de un nivel)"));

        campoTamMemoriaVirtual = new JTextField("1024", 6);
        campoTamPagina = new JTextField("64", 4);
        campoNumMarcos = new JTextField("8", 4);
        JButton botonInicializar = new JButton("Inicializar / Reiniciar");

        JPanel filaConfig1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaConfig1.add(new JLabel("Tamano memoria virtual (bytes):"));
        filaConfig1.add(campoTamMemoriaVirtual);
        filaConfig1.add(new JLabel("Tamano de pagina (bytes, potencia de 2):"));
        filaConfig1.add(campoTamPagina);

        JPanel filaConfig2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaConfig2.add(new JLabel("Numero de marcos disponibles:"));
        filaConfig2.add(campoNumMarcos);
        filaConfig2.add(botonInicializar);

        configPanel.add(filaConfig1);
        configPanel.add(filaConfig2);

        // ---- Tablas: tabla de páginas y memoria física ----
        modeloTablaPaginas = new DefaultTableModel(
                new Object[]{"Pagina", "Presente", "Marco", "Ultimo uso"}, 0);
        JTable tablaPaginasView = new JTable(modeloTablaPaginas);
        JScrollPane scrollTablaPaginas = new JScrollPane(tablaPaginasView);
        scrollTablaPaginas.setBorder(BorderFactory.createTitledBorder("Tabla de Paginas"));

        modeloMemoriaFisica = new DefaultTableModel(new Object[]{"Marco", "Estado"}, 0);
        JTable memoriaFisicaView = new JTable(modeloMemoriaFisica);
        JScrollPane scrollMemoriaFisica = new JScrollPane(memoriaFisicaView);
        scrollMemoriaFisica.setBorder(BorderFactory.createTitledBorder("Memoria Fisica (Marcos)"));

        JSplitPane splitTablas = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollTablaPaginas, scrollMemoriaFisica);
        splitTablas.setResizeWeight(0.6);

        // ---- Panel de traducción ----
        JPanel traduccionPanel = new JPanel();
        traduccionPanel.setLayout(new BoxLayout(traduccionPanel, BoxLayout.Y_AXIS));
        traduccionPanel.setBorder(BorderFactory.createTitledBorder("Traducir direccion virtual"));
        campoDireccionVirtual = new JTextField(8);
        JButton botonTraducir = new JButton("Traducir");
        JButton botonCargarArchivo = new JButton("Cargar direcciones desde archivo...");

        JPanel filaTraduccion1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaTraduccion1.add(new JLabel("Direccion virtual:"));
        filaTraduccion1.add(campoDireccionVirtual);
        filaTraduccion1.add(botonTraducir);

        JPanel filaTraduccion2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filaTraduccion2.add(botonCargarArchivo);

        traduccionPanel.add(filaTraduccion1);
        traduccionPanel.add(filaTraduccion2);

        etiquetaResultadoTraduccion = new JLabel("Resultado: (sin traducir aun)");
        etiquetaResultadoTraduccion.setBorder(new EmptyBorder(5, 5, 5, 5));

        JPanel sur = new JPanel(new BorderLayout());
        sur.add(traduccionPanel, BorderLayout.NORTH);
        sur.add(etiquetaResultadoTraduccion, BorderLayout.SOUTH);

        panel.add(configPanel, BorderLayout.NORTH);
        panel.add(splitTablas, BorderLayout.CENTER);
        panel.add(sur, BorderLayout.SOUTH);

        // ---- Eventos ----
        botonInicializar.addActionListener(e -> inicializarTraduccion());
        botonTraducir.addActionListener(e -> traducirDireccionUnica());
        botonCargarArchivo.addActionListener(e -> cargarDireccionesDesdeArchivo());

        inicializarTraduccion(); // estado inicial por defecto

        return panel;
    }

    private void inicializarTraduccion() {
        try {
            int tamMemoria = Integer.parseInt(campoTamMemoriaVirtual.getText().trim());
            int tamPagina = Integer.parseInt(campoTamPagina.getText().trim());
            int numMarcos = Integer.parseInt(campoNumMarcos.getText().trim());

            controlador.inicializarTraduccion(tamMemoria, tamPagina, numMarcos);
            actualizarTablasTraduccion();
            etiquetaResultadoTraduccion.setText("Resultado: memoria inicializada. Paginas totales: "
                    + controlador.getMemoriaVirtual().getNumPaginas());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error de configuracion: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void traducirDireccionUnica() {
        try {
            int direccion = Integer.parseInt(campoDireccionVirtual.getText().trim());
            Resultado.ResultadoTraduccion r = controlador.traducir(direccion);
            actualizarTablasTraduccion();
            if (r.direccionFisica == -1) {
                etiquetaResultadoTraduccion.setText("<html><b style='color:red'>ERROR:</b> " + r.mensaje + "</html>");
            } else {
                etiquetaResultadoTraduccion.setText(String.format(
                        "<html>VA=%d &rarr; Pagina=%d, Offset=%d &rarr; Marco=%d &rarr; <b>PA=%d</b> &nbsp; (%s)</html>",
                        r.direccionVirtual, r.numeroPagina, r.desplazamiento, r.marco, r.direccionFisica, r.mensaje));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese una direccion virtual valida (entero)",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarDireccionesDesdeArchivo() {
        JFileChooser chooser = new JFileChooser();
        int seleccion = chooser.showOpenDialog(this);
        if (seleccion != JFileChooser.APPROVE_OPTION) return;

        File archivo = chooser.getSelectedFile();
        try {
            List<Integer> direcciones = LectorArchivo.leerReferencias(archivo.getAbsolutePath());
            StringBuilder resumen = new StringBuilder("<html>");
            for (int direccion : direcciones) {
                Resultado.ResultadoTraduccion r = controlador.traducir(direccion);
                resumen.append(r.toString()).append("<br>");
            }
            resumen.append("</html>");
            actualizarTablasTraduccion();
            etiquetaResultadoTraduccion.setText(resumen.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo leer el archivo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarTablasTraduccion() {
        modeloTablaPaginas.setRowCount(0);
        for (Map.Entry<Integer, Pagina> entry : controlador.getTablaPaginas().getEntradas().entrySet()) {
            Pagina p = entry.getValue();
            modeloTablaPaginas.addRow(new Object[]{
                    p.getNumero(),
                    p.isPresente() ? "Si" : "No",
                    p.isPresente() ? p.getMarcoAsignado() : "-",
                    p.getTiempoUltimoUso() == -1 ? "-" : p.getTiempoUltimoUso()
            });
        }

        modeloMemoriaFisica.setRowCount(0);
        List<Integer> estado = controlador.getMemoriaFisica().obtenerEstado();
        for (int i = 0; i < estado.size(); i++) {
            int pagina = estado.get(i);
            modeloMemoriaFisica.addRow(new Object[]{i, pagina == -1 ? "Libre" : ("Ocupado por pagina " + pagina)});
        }
    }

    // =========================================================
    // Panel 2: Simulador de reemplazo de páginas
    // =========================================================
    private JPanel construirPanelReemplazo() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel configPanel = new JPanel();
        configPanel.setLayout(new BoxLayout(configPanel, BoxLayout.Y_AXIS));
        configPanel.setBorder(BorderFactory.createTitledBorder("Configuracion de la simulacion"));

        campoReferencias = new JTextField("7,0,1,2,0,3,0,4,2,3,0,3,2,1,2,0,1,7,0,1", 26);
        spinnerMarcos = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        comboAlgoritmo = new JComboBox<>(new String[]{"FIFO", "LRU", "OPT", "Comparar los tres"});
        JButton botonCargarArchivo = new JButton("Cargar desde archivo...");
        JButton botonEjecutar = new JButton("Ejecutar simulacion");

        // Fila 1: cadena de referencias + boton para cargar archivo
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila1.add(new JLabel("Cadena de referencias (paginas):"));
        fila1.add(campoReferencias);
        fila1.add(botonCargarArchivo);

        // Fila 2: marcos disponibles + algoritmo + boton ejecutar (siempre visible en su propia linea)
        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        fila2.add(new JLabel("Marcos disponibles:"));
        fila2.add(spinnerMarcos);
        fila2.add(new JLabel("Algoritmo:"));
        fila2.add(comboAlgoritmo);
        fila2.add(botonEjecutar);

        configPanel.add(fila1);
        configPanel.add(fila2);

        modeloPasosReemplazo = new DefaultTableModel(
                new Object[]{"Paso", "Pagina solicitada", "Resultado", "Pagina reemplazada", "Estado de marcos"}, 0);
        JTable tablaPasos = new JTable(modeloPasosReemplazo);
        JScrollPane scrollPasos = new JScrollPane(tablaPasos);
        scrollPasos.setBorder(BorderFactory.createTitledBorder("Detalle paso a paso"));

        etiquetaTotales = new JLabel("Totales: (ejecute una simulacion)");
        etiquetaTotales.setBorder(new EmptyBorder(8, 8, 8, 8));
        etiquetaTotales.setFont(etiquetaTotales.getFont().deriveFont(Font.BOLD, 14f));

        panel.add(configPanel, BorderLayout.NORTH);
        panel.add(scrollPasos, BorderLayout.CENTER);
        panel.add(etiquetaTotales, BorderLayout.SOUTH);

        botonEjecutar.addActionListener(e -> ejecutarSimulacionReemplazo());
        botonCargarArchivo.addActionListener(e -> cargarReferenciasDesdeArchivo());

        return panel;
    }

    private void cargarReferenciasDesdeArchivo() {
        JFileChooser chooser = new JFileChooser();
        int seleccion = chooser.showOpenDialog(this);
        if (seleccion != JFileChooser.APPROVE_OPTION) return;

        File archivo = chooser.getSelectedFile();
        try {
            List<Integer> referencias = LectorArchivo.leerReferencias(archivo.getAbsolutePath());
            StringBuilder sb = new StringBuilder();
            for (int r : referencias) sb.append(r).append(",");
            if (sb.length() > 0) sb.setLength(sb.length() - 1);
            campoReferencias.setText(sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "No se pudo leer el archivo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ejecutarSimulacionReemplazo() {
        try {
            List<Integer> referencias = LectorArchivo.parsearListaEnteros(campoReferencias.getText());
            int numMarcos = (Integer) spinnerMarcos.getValue();
            String algoritmoSeleccionado = (String) comboAlgoritmo.getSelectedItem();

            modeloPasosReemplazo.setRowCount(0);

            if ("Comparar los tres".equals(algoritmoSeleccionado)) {
                StringBuilder totales = new StringBuilder("<html>Comparacion de fallos de pagina &nbsp;&nbsp; ");
                for (String nombre : new String[]{"FIFO", "LRU", "OPT"}) {
                    Resultado.ResultadoReemplazo r = controlador.ejecutarReemplazo(referencias, numMarcos, nombre);
                    totales.append(String.format("<b>%s</b>: %d fallos (%.1f%%) &nbsp;&nbsp; ",
                            nombre, r.totalFallos, r.getTasaFallos() * 100));
                    agregarFilasResultado(r, nombre);
                }
                totales.append("</html>");
                etiquetaTotales.setText(totales.toString());
            } else {
                Resultado.ResultadoReemplazo r = controlador.ejecutarReemplazo(referencias, numMarcos, algoritmoSeleccionado);
                agregarFilasResultado(r, null);
                etiquetaTotales.setText(String.format(
                        "Totales (%s): Fallos = %d, Aciertos = %d, Tasa de fallos = %.2f%%",
                        r.algoritmo, r.totalFallos, r.totalAciertos, r.getTasaFallos() * 100));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al ejecutar la simulacion: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarFilasResultado(Resultado.ResultadoReemplazo r, String prefijoAlgoritmo) {
        for (Resultado.PasoReemplazo paso : r.pasos) {
            String etiquetaPaso = (prefijoAlgoritmo != null ? "[" + prefijoAlgoritmo + "] " : "") + paso.paso;
            modeloPasosReemplazo.addRow(new Object[]{
                    etiquetaPaso,
                    paso.paginaSolicitada,
                    paso.fallo ? "FALLO" : "Acierto",
                    paso.paginaReemplazada == null ? "-" : paso.paginaReemplazada,
                    paso.estadoMarcos.toString()
            });
        }
    }
}
