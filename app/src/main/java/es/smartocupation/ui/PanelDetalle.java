package es.smartocupation.ui;

import es.smartocupation.modelo.Alquiler;
import es.smartocupation.modelo.Cliente;
import es.smartocupation.modelo.Vivienda;

import javax.swing.BorderFactory;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.format.DateTimeFormatter;

/** Muestra todos los datos del alquiler seleccionado: expediente, cliente (personales y facturación) y vivienda. */
public class PanelDetalle extends JPanel {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final JEditorPane contenido = new JEditorPane("text/html", "");

    public PanelDetalle() {
        super(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Detalle del alquiler"));
        contenido.setEditable(false);
        add(new JScrollPane(contenido), BorderLayout.CENTER);
        setPreferredSize(new Dimension(300, 0));
        mostrar(null);
    }

    public void mostrar(Alquiler a) {
        if (a == null) {
            contenido.setText("<html><body style='font-family:sans-serif;color:gray;padding:8px'>"
                    + "Selecciona un alquiler de la tabla para ver sus datos.</body></html>");
            return;
        }
        Cliente c = a.cliente();
        Vivienda v = a.vivienda();
        contenido.setText("<html><body style='font-family:sans-serif;font-size:11px;padding:4px'>"
                + "<h3 style='margin:2px'>Expediente " + a.numExpediente() + "</h3>"
                + fila("Entrada", a.fechaEntrada().format(FECHA))
                + fila("Duración estimada", a.mesesEstimados() + " meses (hasta " + a.fechaSalidaPrevista().format(FECHA) + ")")
                + fila("Estado de cobro", "<b>" + a.estadoCobro() + "</b>")
                + fila("Importe pendiente", a.importePendiente() + " €")
                + "<h4 style='margin:6px 2px 2px'>Cliente</h4>"
                + fila("Nombre", c.nombreCompleto())
                + fila("DNI", c.dni())
                + fila("Teléfono", texto(c.telefono()))
                + fila("Email", texto(c.email()))
                + fila("Facturación", c.direccionFacturacion() + ", " + c.cpFacturacion() + " " + c.ciudadFacturacion())
                + fila("IBAN", texto(c.iban()))
                + "<h4 style='margin:6px 2px 2px'>Vivienda</h4>"
                + fila("Referencia", v.referencia())
                + fila("Dirección", v.direccion() + " (" + v.ciudad() + ")")
                + fila("Superficie", v.metros() + " m²")
                + fila("Habitaciones / baños", v.habitaciones() + " / " + v.banos())
                + fila("Precio mensual", v.precioMensual() + " €")
                + "</body></html>");
        contenido.setCaretPosition(0);
    }

    private static String fila(String etiqueta, String valor) {
        return "<div style='margin:1px 2px'><span style='color:#555'>" + etiqueta + ":</span> " + valor + "</div>";
    }

    private static String texto(String valor) {
        return valor == null || valor.isBlank() ? "—" : valor;
    }
}
