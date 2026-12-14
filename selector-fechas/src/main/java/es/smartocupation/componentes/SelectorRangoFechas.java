package es.smartocupation.componentes;

import com.toedter.calendar.JDateChooser;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.FlowLayout;
import java.io.Serial;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/**
 * Componente Swing reutilizable para elegir un rango de fechas.
 *
 * Agrupa dos {@link JDateChooser} (librería JCalendar de Kai Toedter), un desplegable
 * con rangos rápidos y un aviso que aparece cuando la fecha "desde" es posterior a "hasta".
 * Es un JavaBean: tiene constructor sin parámetros, propiedades con get/set y
 * notifica sus cambios con el evento de propiedad {@link #PROPIEDAD_RANGO}, así que se puede
 * añadir a la paleta del diseñador de NetBeans.
 */
public class SelectorRangoFechas extends JPanel {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Nombre del evento PropertyChange que se lanza al cambiar cualquiera de las dos fechas. */
    public static final String PROPIEDAD_RANGO = "rango";

    private static final String FORMATO = "dd/MM/yyyy";
    private static final String[] RAPIDOS = {"Personalizado", "Último mes", "Últimos 3 meses", "Últimos 12 meses", "Este año"};

    private final JDateChooser selectorDesde = new JDateChooser();
    private final JDateChooser selectorHasta = new JDateChooser();
    private final JComboBox<String> comboRapido = new JComboBox<>(RAPIDOS);
    private final JLabel aviso = new JLabel(" ");
    private boolean ajustando; // evita bucles al cambiar las fechas desde el combo

    public SelectorRangoFechas() {
        super(new FlowLayout(FlowLayout.LEFT, 6, 2));
        setBorder(BorderFactory.createTitledBorder("Fecha de entrada"));

        selectorDesde.setDateFormatString(FORMATO);
        selectorHasta.setDateFormatString(FORMATO);
        selectorDesde.setToolTipText("Primer día del rango de búsqueda (incluido)");
        selectorHasta.setToolTipText("Último día del rango de búsqueda (incluido)");
        comboRapido.setToolTipText("Rangos de fechas habituales");
        aviso.setForeground(new Color(180, 0, 0));

        JLabel etiquetaDesde = new JLabel("Desde:");
        etiquetaDesde.setDisplayedMnemonic('D');
        etiquetaDesde.setLabelFor(selectorDesde.getDateEditor().getUiComponent());
        JLabel etiquetaHasta = new JLabel("Hasta:");
        etiquetaHasta.setDisplayedMnemonic('H');
        etiquetaHasta.setLabelFor(selectorHasta.getDateEditor().getUiComponent());

        add(etiquetaDesde);
        add(selectorDesde);
        add(etiquetaHasta);
        add(selectorHasta);
        add(comboRapido);
        add(aviso);

        // Eventos: JDateChooser lanza la propiedad "date" cuando el usuario elige una fecha
        selectorDesde.addPropertyChangeListener("date", e -> fechaCambiada());
        selectorHasta.addPropertyChangeListener("date", e -> fechaCambiada());
        comboRapido.addActionListener(e -> aplicarRangoRapido());

        comboRapido.setSelectedIndex(3); // por defecto, últimos 12 meses
    }

    private void fechaCambiada() {
        if (!ajustando) {
            comboRapido.setSelectedIndex(0); // el usuario eligió fechas a mano
        }
        aviso.setText(isRangoValido() || getDesde() == null || getHasta() == null
                ? " " : "La fecha \"desde\" es posterior a \"hasta\"");
        firePropertyChange(PROPIEDAD_RANGO, null, new LocalDate[]{getDesde(), getHasta()});
    }

    private void aplicarRangoRapido() {
        LocalDate hoy = LocalDate.now();
        LocalDate desde = switch (comboRapido.getSelectedIndex()) {
            case 1 -> hoy.minusMonths(1);
            case 2 -> hoy.minusMonths(3);
            case 3 -> hoy.minusMonths(12);
            case 4 -> hoy.withDayOfYear(1);
            default -> null; // "Personalizado": no se toca nada
        };
        if (desde != null) {
            ajustando = true;
            setDesde(desde);
            setHasta(hoy);
            ajustando = false;
        }
    }

    /** true si las dos fechas están puestas y "desde" no es posterior a "hasta". */
    public boolean isRangoValido() {
        LocalDate desde = getDesde();
        LocalDate hasta = getHasta();
        return desde != null && hasta != null && !desde.isAfter(hasta);
    }

    public LocalDate getDesde() {
        return aLocalDate(selectorDesde.getDate());
    }

    public void setDesde(LocalDate fecha) {
        selectorDesde.setDate(aDate(fecha));
    }

    public LocalDate getHasta() {
        return aLocalDate(selectorHasta.getDate());
    }

    public void setHasta(LocalDate fecha) {
        selectorHasta.setDate(aDate(fecha));
    }

    @Override
    public void setEnabled(boolean activo) {
        super.setEnabled(activo);
        selectorDesde.setEnabled(activo);
        selectorHasta.setEnabled(activo);
        comboRapido.setEnabled(activo);
    }

    private static LocalDate aLocalDate(Date fecha) {
        return fecha == null ? null : fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static Date aDate(LocalDate fecha) {
        return fecha == null ? null : Date.from(fecha.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }
}
