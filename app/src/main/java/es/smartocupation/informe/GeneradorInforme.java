package es.smartocupation.informe;

import es.smartocupation.modelo.Alquiler;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Genera el informe de alquileres con JasperReports a partir del resultado de la consulta. */
public class GeneradorInforme {

    private static final String PLANTILLA = "/informes/alquileres.jrxml";
    private JasperReport compilado; // se compila una sola vez

    /**
     * Rellena el informe con los alquileres.
     *
     * @param desde        texto de la fecha inicial (para el título)
     * @param hasta        texto de la fecha final
     * @param filtroEstado texto del filtro de estado aplicado
     */
    public JasperPrint generar(List<Alquiler> alquileres, String desde, String hasta, String filtroEstado)
            throws JRException {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("DESDE", desde);
        parametros.put("HASTA", hasta);
        parametros.put("FILTRO_ESTADO", filtroEstado);
        return JasperFillManager.fillReport(plantilla(), parametros, new JRBeanCollectionDataSource(alquileres));
    }

    /** Guarda el informe en PDF. */
    public void exportarPdf(JasperPrint informe, Path destino) throws JRException, IOException {
        if (destino.getParent() != null) {
            Files.createDirectories(destino.getParent());
        }
        JasperExportManager.exportReportToPdfFile(informe, destino.toString());
    }

    private JasperReport plantilla() throws JRException {
        if (compilado == null) {
            try (InputStream in = getClass().getResourceAsStream(PLANTILLA)) {
                if (in == null) {
                    throw new JRException("No se encuentra la plantilla " + PLANTILLA);
                }
                compilado = JasperCompileManager.compileReport(in);
            } catch (IOException e) {
                throw new JRException("No se pudo leer la plantilla del informe", e);
            }
        }
        return compilado;
    }
}
