package es.smartocupation.ui;

import es.smartocupation.modelo.Alquiler;
import es.smartocupation.modelo.EstadoCobro;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Modelo de la tabla de alquileres: adapta la lista de objetos Alquiler a filas y columnas. */
public class AlquilerTableModel extends AbstractTableModel {

    private static final String[] COLUMNAS = {
            "Expediente", "Fecha entrada", "Meses", "Cliente", "Ref. vivienda", "Ciudad", "€/mes", "Cobro", "Pendiente €"};
    private static final Class<?>[] TIPOS = {
            String.class, LocalDate.class, Integer.class, String.class, String.class, String.class,
            BigDecimal.class, EstadoCobro.class, BigDecimal.class};

    private List<Alquiler> alquileres = new ArrayList<>();

    public void setAlquileres(List<Alquiler> nuevos) {
        alquileres = new ArrayList<>(nuevos);
        fireTableDataChanged(); // avisa a la JTable para que se repinte
    }

    public List<Alquiler> getAlquileres() {
        return List.copyOf(alquileres);
    }

    public Alquiler getAlquiler(int fila) {
        return alquileres.get(fila);
    }

    @Override
    public int getRowCount() {
        return alquileres.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        return TIPOS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Alquiler a = alquileres.get(fila);
        return switch (columna) {
            case 0 -> a.numExpediente();
            case 1 -> a.fechaEntrada();
            case 2 -> a.mesesEstimados();
            case 3 -> a.cliente().nombreCompleto();
            case 4 -> a.vivienda().referencia();
            case 5 -> a.vivienda().ciudad();
            case 6 -> a.vivienda().precioMensual();
            case 7 -> a.estadoCobro();
            case 8 -> a.importePendiente();
            default -> null;
        };
    }
}
