package es.smartocupation.datos;

import es.smartocupation.modelo.Alquiler;
import es.smartocupation.modelo.Cliente;
import es.smartocupation.modelo.EstadoCobro;
import es.smartocupation.modelo.Vivienda;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Consultas sobre el histórico de alquileres. */
public class AlquilerDAO {

    private static final String SQL_BUSCAR = """
            SELECT a.id, a.num_expediente, a.fecha_entrada, a.meses_estimados, a.estado_cobro, a.importe_pendiente,
                   c.id AS c_id, c.dni, c.nombre, c.apellidos, c.telefono, c.email,
                   c.direccion_facturacion, c.ciudad_facturacion, c.cp_facturacion, c.iban,
                   v.id AS v_id, v.referencia, v.direccion, v.ciudad, v.metros, v.habitaciones, v.banos, v.precio_mensual
            FROM alquiler a
            JOIN cliente  c ON c.id = a.cliente_id
            JOIN vivienda v ON v.id = a.vivienda_id
            WHERE a.fecha_entrada BETWEEN ? AND ?
            """;

    private final ConexionBD conexion;

    public AlquilerDAO(ConexionBD conexion) {
        this.conexion = conexion;
    }

    /**
     * Busca los alquileres cuya fecha de entrada está entre {@code desde} y {@code hasta} (ambas incluidas),
     * ordenados del más reciente al más antiguo.
     *
     * @param estado si no es null, solo se devuelven los alquileres con ese estado de cobro
     * @throws IllegalArgumentException si falta alguna fecha o si desde es posterior a hasta
     */
    public List<Alquiler> buscarPorFechas(LocalDate desde, LocalDate hasta, EstadoCobro estado) throws SQLException {
        if (desde == null || hasta == null) {
            throw new IllegalArgumentException("Hay que indicar la fecha de inicio y la de fin.");
        }
        if (desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha de inicio no puede ser posterior a la de fin.");
        }
        String sql = SQL_BUSCAR + (estado != null ? " AND a.estado_cobro = ?" : "")
                + " ORDER BY a.fecha_entrada DESC, a.num_expediente";

        try (Connection con = conexion.abrir(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            if (estado != null) {
                ps.setString(3, estado.name());
            }
            List<Alquiler> resultado = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(leerFila(rs));
                }
            }
            return resultado;
        }
    }

    /** Busca sin filtrar por estado de cobro. */
    public List<Alquiler> buscarPorFechas(LocalDate desde, LocalDate hasta) throws SQLException {
        return buscarPorFechas(desde, hasta, null);
    }

    private static Alquiler leerFila(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getInt("c_id"), rs.getString("dni"), rs.getString("nombre"), rs.getString("apellidos"),
                rs.getString("telefono"), rs.getString("email"), rs.getString("direccion_facturacion"),
                rs.getString("ciudad_facturacion"), rs.getString("cp_facturacion"), rs.getString("iban"));
        Vivienda vivienda = new Vivienda(
                rs.getInt("v_id"), rs.getString("referencia"), rs.getString("direccion"), rs.getString("ciudad"),
                rs.getInt("metros"), rs.getInt("habitaciones"), rs.getInt("banos"), rs.getBigDecimal("precio_mensual"));
        return new Alquiler(
                rs.getInt("id"), rs.getString("num_expediente"), rs.getDate("fecha_entrada").toLocalDate(),
                rs.getInt("meses_estimados"), EstadoCobro.valueOf(rs.getString("estado_cobro")),
                rs.getBigDecimal("importe_pendiente"), cliente, vivienda);
    }
}
