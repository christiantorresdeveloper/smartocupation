package es.smartocupation.datos;

import es.smartocupation.modelo.Alquiler;
import es.smartocupation.modelo.EstadoCobro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias de la búsqueda de alquileres por rango de fechas.
 * Usan una base de datos H2 en memoria (modo MySQL) cargada con el mismo script que la aplicación,
 * así no hace falta tener MySQL arrancado para ejecutarlas.
 */
class AlquilerDAOTest {

    private AlquilerDAO dao;

    @BeforeEach
    void prepararBaseDeDatos() throws SQLException {
        ConexionBD conexion = new ConexionBD(
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
        assertTrue(InicializadorBD.inicializarSiHaceFalta(conexion));
        dao = new AlquilerDAO(conexion);
    }

    @Test
    @DisplayName("Devuelve solo los alquileres con fecha de entrada dentro del rango")
    void buscaDentroDelRango() throws SQLException {
        List<Alquiler> r = dao.buscarPorFechas(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertEquals(10, r.size());
        assertTrue(r.stream().allMatch(a -> a.fechaEntrada().getYear() == 2026));
    }

    @Test
    @DisplayName("Las fechas de inicio y fin están incluidas en la búsqueda")
    void incluyeLosExtremos() throws SQLException {
        List<Alquiler> r = dao.buscarPorFechas(LocalDate.of(2025, 2, 1), LocalDate.of(2025, 3, 10));
        assertEquals(List.of("EXP-2025-0003", "EXP-2025-0002"),
                r.stream().map(Alquiler::numExpediente).toList());
    }

    @Test
    @DisplayName("Un rango de un solo día encuentra el alquiler de ese día")
    void rangoDeUnDia() throws SQLException {
        List<Alquiler> r = dao.buscarPorFechas(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 1));
        assertEquals(1, r.size());
        assertEquals("EXP-2026-0007", r.get(0).numExpediente());
    }

    @Test
    @DisplayName("Los resultados salen del más reciente al más antiguo")
    void ordenadosPorFechaDescendente() throws SQLException {
        List<Alquiler> r = dao.buscarPorFechas(LocalDate.of(2025, 1, 1), LocalDate.of(2026, 12, 31));
        assertEquals(19, r.size());
        for (int i = 1; i < r.size(); i++) {
            assertFalse(r.get(i).fechaEntrada().isAfter(r.get(i - 1).fechaEntrada()));
        }
    }

    @Test
    @DisplayName("Cada alquiler trae los datos completos del cliente y de la vivienda")
    void cargaClienteYVivienda() throws SQLException {
        Alquiler a = dao.buscarPorFechas(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 1)).get(0);
        assertEquals("EXP-2026-0002", a.numExpediente());
        assertEquals(12, a.mesesEstimados());
        assertEquals(EstadoCobro.IMPAGADO, a.estadoCobro());
        assertEquals(0, new BigDecimal("3000.00").compareTo(a.importePendiente()));
        assertEquals("Elena Jiménez Ortega", a.cliente().nombreCompleto());
        assertEquals("Av. Andalucía 77, 4ºC", a.cliente().direccionFacturacion());
        assertEquals("SO-MAL-002", a.vivienda().referencia());
        assertEquals(95, a.vivienda().metros());
        assertEquals(3, a.vivienda().habitaciones());
        assertEquals(2, a.vivienda().banos());
        assertEquals(0, new BigDecimal("1500.00").compareTo(a.vivienda().precioMensual()));
        assertEquals(LocalDate.of(2027, 2, 1), a.fechaSalidaPrevista());
    }

    @Test
    @DisplayName("Se puede filtrar además por estado de cobro")
    void filtraPorEstado() throws SQLException {
        List<Alquiler> r = dao.buscarPorFechas(LocalDate.of(2025, 1, 1), LocalDate.of(2026, 12, 31), EstadoCobro.PENDIENTE);
        assertEquals(5, r.size());
        assertTrue(r.stream().allMatch(a -> a.estadoCobro() == EstadoCobro.PENDIENTE));
    }

    @Test
    @DisplayName("Un rango sin alquileres devuelve una lista vacía, no un error")
    void rangoSinResultados() throws SQLException {
        assertTrue(dao.buscarPorFechas(LocalDate.of(2020, 1, 1), LocalDate.of(2020, 12, 31)).isEmpty());
    }

    @Test
    @DisplayName("Si la fecha de inicio es posterior a la de fin se lanza una excepción")
    void rangoInvertido() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> dao.buscarPorFechas(LocalDate.of(2026, 12, 31), LocalDate.of(2026, 1, 1)));
        assertTrue(e.getMessage().contains("posterior"));
    }

    @Test
    @DisplayName("Si falta alguna fecha se lanza una excepción")
    void fechasNulas() {
        assertThrows(IllegalArgumentException.class, () -> dao.buscarPorFechas(null, LocalDate.now()));
        assertThrows(IllegalArgumentException.class, () -> dao.buscarPorFechas(LocalDate.now(), null));
    }

    @Test
    @DisplayName("Si la base de datos no está disponible se lanza SQLException")
    void sinConexion() {
        AlquilerDAO sinBD = new AlquilerDAO(new ConexionBD("jdbc:mysql://localhost:1/x?connectTimeout=1000", "x", "y"));
        assertThrows(SQLException.class, () -> sinBD.buscarPorFechas(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31)));
    }
}
