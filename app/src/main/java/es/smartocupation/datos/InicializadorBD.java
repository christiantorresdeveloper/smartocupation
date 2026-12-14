package es.smartocupation.datos;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Crea las tablas y carga los datos de ejemplo si la base de datos está vacía. */
public class InicializadorBD {

    private static final String SCRIPT = "/bd/smartocupation.sql";

    private InicializadorBD() {
    }

    /** @return true si ha tenido que crear las tablas */
    public static boolean inicializarSiHaceFalta(ConexionBD conexion) throws SQLException {
        try (Connection con = conexion.abrir()) {
            if (existeTabla(con, "alquiler")) {
                return false;
            }
            ejecutarScript(con);
            return true;
        }
    }

    private static boolean existeTabla(Connection con, String nombre) throws SQLException {
        DatabaseMetaData meta = con.getMetaData();
        for (String variante : new String[]{nombre, nombre.toUpperCase()}) {
            try (ResultSet rs = meta.getTables(con.getCatalog(), null, variante, new String[]{"TABLE"})) {
                if (rs.next()) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Ejecuta las sentencias del script separadas por ";" (ignora las líneas de comentario). */
    static void ejecutarScript(Connection con) throws SQLException {
        String script;
        try (InputStream in = InicializadorBD.class.getResourceAsStream(SCRIPT)) {
            if (in == null) {
                throw new SQLException("No se encuentra el script " + SCRIPT);
            }
            script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new SQLException("No se pudo leer el script " + SCRIPT, e);
        }
        StringBuilder sinComentarios = new StringBuilder();
        for (String linea : script.split("\\R")) {
            if (!linea.strip().startsWith("--")) {
                sinComentarios.append(linea).append('\n');
            }
        }
        try (Statement st = con.createStatement()) {
            for (String sentencia : sinComentarios.toString().split(";")) {
                if (!sentencia.isBlank()) {
                    st.execute(sentencia);
                }
            }
        }
    }
}
