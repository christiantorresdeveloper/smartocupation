package es.smartocupation.ui;

import es.smartocupation.componentes.SelectorRangoFechas;
import es.smartocupation.datos.AlquilerDAO;
import es.smartocupation.informe.GeneradorInforme;
import es.smartocupation.modelo.Alquiler;
import es.smartocupation.modelo.EstadoCobro;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.view.JasperViewer;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Ventana única de la aplicación. Arriba están los filtros (componente SelectorRangoFechas y estado de cobro),
 * en el centro la tabla de alquileres, a la derecha el detalle del alquiler seleccionado y abajo una barra de estado.
 * Todos los avisos al usuario se muestran con diálogos (JOptionPane).
 */
public class VentanaPrincipal extends JFrame {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final String TODOS = "Todos";

    private final AlquilerDAO dao;
    private final GeneradorInforme generadorInforme = new GeneradorInforme();

    private final SelectorRangoFechas selectorFechas = new SelectorRangoFechas();
    private final JComboBox<Object> comboEstado = new JComboBox<>();
    private final JButton botonBuscar = new JButton("Buscar");
    private final JButton botonInforme = new JButton("Generar informe");
    private final AlquilerTableModel modeloTabla = new AlquilerTableModel();
    private final JTable tabla = new JTable(modeloTabla);
    private final PanelDetalle panelDetalle = new PanelDetalle();
    private final JLabel barraEstado = new JLabel(" ");

    /** Filtros con los que se hizo la última búsqueda (se usan en el título del informe). */
    private LocalDate ultimaDesde;
    private LocalDate ultimaHasta;
    private String ultimoEstado = TODOS;

    public VentanaPrincipal(AlquilerDAO dao) {
        super("SmartOcupation · Consulta de alquileres");
        this.dao = dao;
        construirInterfaz();
        registrarEventos();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(1280, 680);
        setMinimumSize(new Dimension(900, 450));
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ interfaz

    private void construirInterfaz() {
        setJMenuBar(crearMenu());

        comboEstado.addItem(TODOS);
        for (EstadoCobro e : EstadoCobro.values()) {
            comboEstado.addItem(e);
        }
        comboEstado.setToolTipText("Filtrar por situación de los cobros");
        botonBuscar.setMnemonic(KeyEvent.VK_B);
        botonBuscar.setToolTipText("Buscar los alquileres con fecha de entrada en el rango (Intro)");
        botonInforme.setMnemonic(KeyEvent.VK_I);
        botonInforme.setToolTipText("Crear un informe con los alquileres que se ven en la tabla");
        botonInforme.setEnabled(false);

        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        panelEstado.setBorder(BorderFactory.createTitledBorder("Cobro"));
        panelEstado.add(comboEstado);

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.add(selectorFechas);
        filtros.add(panelEstado);
        filtros.add(botonBuscar);
        filtros.add(botonInforme);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        tabla.setAutoCreateRowSorter(true); // ordenar al pulsar en la cabecera
        tabla.setFillsViewportHeight(true);
        tabla.setDefaultRenderer(LocalDate.class, new RenderFecha());
        tabla.setDefaultRenderer(EstadoCobro.class, new RenderEstado());
        tabla.setDefaultRenderer(BigDecimal.class, new RenderImporte());
        int[] anchos = {115, 90, 50, 170, 95, 75, 70, 95, 85};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(tabla), panelDetalle);
        division.setResizeWeight(0.75);

        barraEstado.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.add(filtros, BorderLayout.NORTH);
        raiz.add(division, BorderLayout.CENTER);
        raiz.add(barraEstado, BorderLayout.SOUTH);
        setContentPane(raiz);
        getRootPane().setDefaultButton(botonBuscar); // Intro = Buscar
    }

    private JMenuBar crearMenu() {
        JMenuBar barra = new JMenuBar();

        JMenu archivo = new JMenu("Archivo");
        archivo.setMnemonic(KeyEvent.VK_A);
        JMenuItem buscar = new JMenuItem("Buscar alquileres");
        buscar.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        buscar.addActionListener(e -> buscar());
        JMenuItem informe = new JMenuItem("Generar informe...");
        informe.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_P, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        informe.addActionListener(e -> generarInforme());
        JMenuItem salir = new JMenuItem("Salir");
        salir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        salir.addActionListener(e -> confirmarSalida());
        archivo.add(buscar);
        archivo.add(informe);
        archivo.addSeparator();
        archivo.add(salir);

        JMenu ayuda = new JMenu("Ayuda");
        ayuda.setMnemonic(KeyEvent.VK_Y);
        JMenuItem acerca = new JMenuItem("Acerca de");
        acerca.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "SmartOcupation · Consulta de alquileres\nVersión 1.0\n\n"
                        + "1. Elige el rango de fechas de entrada y, si quieres, el estado de cobro.\n"
                        + "2. Pulsa Buscar (o Intro).\n"
                        + "3. Selecciona una fila para ver el detalle.\n"
                        + "4. Pulsa Generar informe para verlo o guardarlo en PDF.",
                "Acerca de", JOptionPane.INFORMATION_MESSAGE));
        ayuda.add(acerca);

        barra.add(archivo);
        barra.add(ayuda);
        return barra;
    }

    // ------------------------------------------------------------------- eventos

    private void registrarEventos() {
        botonBuscar.addActionListener(e -> buscar());
        botonInforme.addActionListener(e -> generarInforme());

        // Al seleccionar una fila se muestra su detalle
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int fila = tabla.getSelectedRow();
                panelDetalle.mostrar(fila < 0 ? null : modeloTabla.getAlquiler(tabla.convertRowIndexToModel(fila)));
            }
        });

        // Evento propio del componente: se activa o desactiva Buscar según el rango sea válido
        selectorFechas.addPropertyChangeListener(SelectorRangoFechas.PROPIEDAD_RANGO,
                e -> botonBuscar.setEnabled(selectorFechas.isRangoValido()));

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmarSalida();
            }
        });
    }

    /** Lanza la búsqueda en segundo plano (SwingWorker) para que la ventana no se congele. */
    public void buscar() {
        if (!selectorFechas.isRangoValido()) {
            JOptionPane.showMessageDialog(this,
                    "Indica una fecha de inicio y una de fin, y comprueba que la de inicio no sea posterior.",
                    "Rango de fechas no válido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDate desde = selectorFechas.getDesde();
        LocalDate hasta = selectorFechas.getHasta();
        Object seleccion = comboEstado.getSelectedItem();
        EstadoCobro estado = seleccion instanceof EstadoCobro e ? e : null;

        ocupado(true);
        new SwingWorker<List<Alquiler>, Void>() {
            @Override
            protected List<Alquiler> doInBackground() throws Exception {
                return dao.buscarPorFechas(desde, hasta, estado);
            }

            @Override
            protected void done() {
                ocupado(false);
                try {
                    List<Alquiler> resultado = get();
                    ultimaDesde = desde;
                    ultimaHasta = hasta;
                    ultimoEstado = String.valueOf(seleccion);
                    mostrarResultado(resultado);
                    if (resultado.isEmpty()) {
                        JOptionPane.showMessageDialog(VentanaPrincipal.this,
                                "No hay alquileres con fecha de entrada entre el " + desde.format(FECHA)
                                        + " y el " + hasta.format(FECHA) + ".",
                                "Sin resultados", JOptionPane.INFORMATION_MESSAGE);
                    }
                } catch (ExecutionException ex) {
                    mostrarError("No se pudo consultar la base de datos", ex.getCause());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void mostrarResultado(List<Alquiler> resultado) {
        modeloTabla.setAlquileres(resultado);
        panelDetalle.mostrar(null);
        botonInforme.setEnabled(!resultado.isEmpty());
        BigDecimal pendiente = resultado.stream().map(Alquiler::importePendiente).reduce(BigDecimal.ZERO, BigDecimal::add);
        long conDeuda = resultado.stream().filter(a -> a.importePendiente().signum() > 0).count();
        barraEstado.setText(resultado.size() + " alquileres   ·   " + conDeuda + " con cobros pendientes   ·   Total pendiente: "
                + String.format("%,.2f €", pendiente));
    }

    private void generarInforme() {
        List<Alquiler> datos = modeloTabla.getAlquileres();
        if (datos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Primero haz una búsqueda que devuelva algún alquiler.",
                    "Informe vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] opciones = {"Ver en pantalla", "Guardar PDF", "Cancelar"};
        int eleccion = JOptionPane.showOptionDialog(this,
                "Se va a generar el informe con los " + datos.size() + " alquileres de la tabla.\n¿Qué quieres hacer?",
                "Generar informe", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        if (eleccion != 0 && eleccion != 1) {
            return;
        }
        try {
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            JasperPrint informe = generadorInforme.generar(datos,
                    ultimaDesde.format(FECHA), ultimaHasta.format(FECHA), ultimoEstado);
            if (eleccion == 0) {
                JasperViewer.viewReport(informe, false); // false: cerrar el visor no cierra la aplicación
            } else {
                guardarPdf(informe);
            }
        } catch (Exception ex) {
            mostrarError("No se pudo generar el informe", ex);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void guardarPdf(JasperPrint informe) throws Exception {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Documento PDF", "pdf"));
        selector.setSelectedFile(new File("informe-alquileres-" + LocalDate.now() + ".pdf"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = selector.getSelectedFile();
        if (!destino.getName().toLowerCase().endsWith(".pdf")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
        }
        if (destino.exists() && JOptionPane.showConfirmDialog(this, "El fichero ya existe. ¿Quieres sustituirlo?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        generadorInforme.exportarPdf(informe, Path.of(destino.getAbsolutePath()));
        int abrir = JOptionPane.showConfirmDialog(this, "Informe guardado en:\n" + destino.getAbsolutePath()
                + "\n\n¿Quieres abrirlo ahora?", "Informe guardado", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (abrir == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(destino);
        }
    }

    private void ocupado(boolean si) {
        botonBuscar.setEnabled(!si);
        selectorFechas.setEnabled(!si);
        setCursor(si ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        if (si) {
            barraEstado.setText("Buscando...");
        }
    }

    private void mostrarError(String titulo, Throwable causa) {
        JOptionPane.showMessageDialog(this, titulo + ".\n\n" + causa.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void confirmarSalida() {
        int r = JOptionPane.showConfirmDialog(this, "¿Seguro que quieres salir?", "Salir",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            dispose();
            System.exit(0);
        }
    }

    // --------------------------------------------------- renderizadores de celdas

    /** Muestra las fechas con formato dd/MM/yyyy. */
    private static class RenderFecha extends DefaultTableCellRenderer {
        @Override
        protected void setValue(Object valor) {
            setText(valor instanceof LocalDate f ? f.format(FECHA) : "");
        }
    }

    /** Importes alineados a la derecha con dos decimales. */
    private static class RenderImporte extends DefaultTableCellRenderer {
        RenderImporte() {
            setHorizontalAlignment(RIGHT);
        }

        @Override
        protected void setValue(Object valor) {
            setText(valor instanceof BigDecimal b ? String.format("%,.2f", b) : "");
        }
    }

    /** Colorea el estado de cobro para verlo de un vistazo. */
    private static class RenderEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int f, int c) {
            super.getTableCellRendererComponent(t, valor, sel, foco, f, c);
            if (!sel && valor instanceof EstadoCobro estado) {
                setForeground(switch (estado) {
                    case AL_CORRIENTE -> new Color(0, 120, 0);
                    case PENDIENTE -> new Color(190, 110, 0);
                    case IMPAGADO -> new Color(190, 0, 0);
                    case FINALIZADO -> Color.GRAY;
                });
            } else if (!sel) {
                setForeground(t.getForeground());
            }
            return this;
        }
    }

    /** Usado por las pruebas y capturas: permite fijar el rango antes de buscar. */
    public SelectorRangoFechas getSelectorFechas() {
        return selectorFechas;
    }
}
