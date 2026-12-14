package es.smartocupation.datos;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Datos de conexión JDBC. Cada operación abre su propia conexión y la cierra al terminar. */
public class ConexionBD {

    private final String url;
    private final String usuario;
    private final String password;

    public ConexionBD(String url, String usuario, String password) {
        this.url = url;
        this.usuario = usuario;
        this.password = password;
    }

    /** Crea la conexión a partir del fichero config.properties. */
    public static ConexionBD desdeFichero(Path fichero) throws IOException {
        if (!Files.exists(fichero)) {
            throw new IOException("No se encuentra el fichero " + fichero.toAbsolutePath()
                    + ".\nCopia config.example.properties como config.properties y escribe tu usuario y contraseña de MySQL.");
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(fichero)) {
            p.load(in);
        }
        return new ConexionBD(p.getProperty("db.url"), p.getProperty("db.usuario"), p.getProperty("db.password", ""));
    }

    public Connection abrir() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }
}
