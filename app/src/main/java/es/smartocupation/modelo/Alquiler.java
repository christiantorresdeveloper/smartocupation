package es.smartocupation.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Un alquiler: expediente, fechas, cliente, vivienda y estado de los cobros. */
public record Alquiler(
        int id,
        String numExpediente,
        LocalDate fechaEntrada,
        int mesesEstimados,
        EstadoCobro estadoCobro,
        BigDecimal importePendiente,
        Cliente cliente,
        Vivienda vivienda) {

    /** Fecha prevista de salida según el tiempo estimado de alquiler. */
    public LocalDate fechaSalidaPrevista() {
        return fechaEntrada.plusMonths(mesesEstimados);
    }

    // Getters estilo JavaBean para que JasperReports pueda leer los campos del informe
    public String getNumExpediente() { return numExpediente; }
    public java.util.Date getFechaEntrada() { return java.sql.Date.valueOf(fechaEntrada); }
    public Integer getMesesEstimados() { return mesesEstimados; }
    public String getEstado() { return estadoCobro.toString(); }
    public BigDecimal getImportePendiente() { return importePendiente; }
    public String getCliente() { return cliente.nombreCompleto(); }
    public String getDni() { return cliente.dni(); }
    public String getReferencia() { return vivienda.referencia(); }
    public String getVivienda() { return vivienda.direccion() + " (" + vivienda.ciudad() + ")"; }
    public BigDecimal getPrecioMensual() { return vivienda.precioMensual(); }
}
