package es.smartocupation;

import es.smartocupation.datos.AlquilerDAO;
import es.smartocupation.datos.ConexionBD;
import es.smartocupation.datos.InicializadorBD;
import es.smartocupation.ui.VentanaPrincipal;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;

/** Punto de entrada de la aplicación. */
public class App {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo laf : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(laf.getName())) {
                    UIManager.setLookAndFeel(laf.getClassName());
                }
            }
        } catch (Exception ignorada) {
            // si no está Nimbus se usa el aspecto por defecto
        }

        Path config = Path.of(args.length > 0 ? args[0] : "config.properties");
        SwingUtilities.invokeLater(() -> {
            try {
                ConexionBD conexion = ConexionBD.desdeFichero(config);
                if (InicializadorBD.inicializarSiHaceFalta(conexion)) {
                    JOptionPane.showMessageDialog(null,
                            "Se han creado las tablas de SmartOcupation con datos de ejemplo.",
                            "Base de datos preparada", JOptionPane.INFORMATION_MESSAGE);
                }
                VentanaPrincipal ventana = new VentanaPrincipal(new AlquilerDAO(conexion));
                ventana.setVisible(true);
                ventana.buscar(); // primera búsqueda con el rango por defecto
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "No se pudo conectar con la base de datos.\n\n" + e.getMessage()
                                + "\n\nRevisa que MySQL esté arrancado y los datos de config.properties.",
                        "Error al iniciar", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
