package NucleoSistema_Tests;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import DeportesConjunto_Competencias.ASCUN;
import DeportesConjunto_Competencias.Baloncesto;
import DeportesConjunto_Competencias.Categoria;
import DeportesConjunto_Competencias.Competencia;
import DeportesConjunto_Competencias.Equipo;
import DeportesConjunto_Competencias.FaseASCUN;
import DeportesConjunto_Competencias.Futbol;
import DeportesConjunto_Competencias.TorneoCerros;
import DeportesIndividuales.EstadisticaPractica;
import DeportesIndividuales.EstadisticaRaqueta;
import DeportesIndividuales.PartidoPractica;
import DeportesIndividuales.RankingJugadorDisciplina;
import DeportesIndividuales.Tenis;
import Entrenamiento.EstadoAsistencia;
import Entrenamiento.SesionEntrenamiento;
import Instalaciones.CanchaTenis;
import NucleoSistema.GeneradorReportes;
import NucleoSistema.ResultadoPartido;
import NucleoSistema.TipoCompetencia;
import PartidosEquipo_Estadisticas.EstadisticaFutbol;
import PartidosEquipo_Estadisticas.Partido;
import PartidosEquipo_Estadisticas.PartidoExterno;
import PartidosEquipo_Estadisticas.PartidoInterno;
import Tienda_Cafeteria_Inventario.Rubro;
import Tienda_Cafeteria_Inventario.Venta;
import Usuarios.Entrenador;
import Usuarios.Socio;

public class GeneradorReportesGraficasTest
{
    private GeneradorReportes generador;

    private Futbol futbol;
    private Equipo cerros;
    private Equipo andes;
    private Socio ana;
    private Socio pedro;
    private Competencia ascun;
    private Competencia torneoCerros;
    private List<Partido> partidos;
    private List<Competencia> competencias;

    @BeforeEach
    void setUp() throws Exception
    {
        generador = new GeneradorReportes();
        futbol = new Futbol();
        cerros = new Equipo("Cerros FC", 10, futbol, Categoria.MAYORES);
        andes = new Equipo("Andes FC", 10, futbol, Categoria.MAYORES);
        ana = new Socio(20, "Ana Torres", "ana", "1");
        pedro = new Socio(25, "Pedro Gil", "pgil", "2");
        cerros.agregarJugador(ana, "Delantero", 9);
        cerros.agregarJugador(pedro, "Portero", 1);

        LocalDate fecha = LocalDate.of(2026, 11, 10);
        PartidoInterno victoria = new PartidoInterno(fecha, cerros, andes, 3, 1);
        victoria.agregarEstadistica(new EstadisticaFutbol(cerros.getInscripcionDe(ana), 2, 1, 0, 0));
        victoria.agregarEstadistica(new EstadisticaFutbol(cerros.getInscripcionDe(pedro), 1, 0, 0, 0));
        PartidoInterno empate = new PartidoInterno(fecha, andes, cerros, 2, 2);
        empate.agregarEstadistica(new EstadisticaFutbol(cerros.getInscripcionDe(ana), 2, 0, 0, 0));
        PartidoExterno derrotaAscun = new PartidoExterno(fecha, 0, 1, "Universidad Central", "Estadio", cerros);
        PartidoExterno victoriaCerros = new PartidoExterno(fecha, 4, 0, "Universidad del Norte", "Estadio", cerros);
        victoriaCerros.agregarEstadistica(new EstadisticaFutbol(cerros.getInscripcionDe(pedro), 4, 0, 0, 0));

        ascun = new ASCUN("ASCUN 2026", 2026, 2, Categoria.MAYORES, futbol, FaseASCUN.GRUPOS);
        ascun.registrarPartido(derrotaAscun);
        torneoCerros = new TorneoCerros("Cerros 2026", 2026, 2, Categoria.MAYORES, futbol);
        torneoCerros.getListaPartidos().add(victoriaCerros);

        partidos = new ArrayList<Partido>();
        partidos.add(victoria);
        partidos.add(empate);
        partidos.add(derrotaAscun);
        partidos.add(victoriaCerros);
        competencias = new ArrayList<Competencia>();
        competencias.add(ascun);
        competencias.add(torneoCerros);
    }

    @AfterEach
    void tearDown() throws Exception
    {
    }

    @Test
    void testResultadosEquipoTodasLasCompetencias()
    {
        Map<ResultadoPartido, Integer> resultados = generador.resultadosEquipo(cerros, partidos, competencias, TipoCompetencia.TODAS);

        assertEquals(2, resultados.get(ResultadoPartido.VICTORIA), "Cerros ganó un partido interno y uno del Torneo de los Cerros.");
        assertEquals(1, resultados.get(ResultadoPartido.DERROTA), "Cerros perdió el partido de ASCUN.");
        assertEquals(1, resultados.get(ResultadoPartido.EMPATE), "Cerros empató un partido interno como visitante.");
    }

    @Test
    void testResultadosEquipoPorTipoDeCompetencia()
    {
        Map<ResultadoPartido, Integer> internos = generador.resultadosEquipo(cerros, partidos, competencias, TipoCompetencia.INTERNOS);
        Map<ResultadoPartido, Integer> enAscun = generador.resultadosEquipo(cerros, partidos, competencias, TipoCompetencia.ASCUN);

        assertEquals(1, internos.get(ResultadoPartido.VICTORIA), "En partidos internos Cerros tiene una victoria.");
        assertEquals(0, internos.get(ResultadoPartido.DERROTA), "En partidos internos Cerros no tiene derrotas.");
        assertEquals(1, enAscun.get(ResultadoPartido.DERROTA), "En ASCUN Cerros tiene una derrota.");
        assertEquals(0, enAscun.get(ResultadoPartido.VICTORIA), "En ASCUN Cerros no tiene victorias.");
    }

    @Test
    void testResultadosEquipoDelRival()
    {
        Map<ResultadoPartido, Integer> resultados = generador.resultadosEquipo(andes, partidos, competencias, TipoCompetencia.TODAS);

        assertEquals(1, resultados.get(ResultadoPartido.DERROTA), "Andes perdió contra Cerros.");
        assertEquals(1, resultados.get(ResultadoPartido.EMPATE), "Andes empató contra Cerros.");
        assertEquals(0, resultados.get(ResultadoPartido.VICTORIA), "Andes no ganó ningún partido.");
    }

    @Test
    void testResultadosEquipoNulo()
    {
        Map<ResultadoPartido, Integer> resultados = generador.resultadosEquipo(null, partidos, competencias, TipoCompetencia.TODAS);

        assertEquals(3, resultados.size(), "Siempre deben estar las tres categorías.");
        assertEquals(0, resultados.get(ResultadoPartido.VICTORIA), "Sin equipo no hay victorias.");
    }

    @Test
    void testEstadisticasDisponibles()
    {
        assertEquals(List.of("Goles", "Asistencias", GeneradorReportes.APORTE), generador.estadisticasDisponibles(cerros), "Las estadísticas de fútbol no son las esperadas.");
        assertEquals(List.of("Puntos", "Rebotes", GeneradorReportes.APORTE), generador.estadisticasDisponibles(new Equipo("Basket", 8, new Baloncesto(), Categoria.MAYORES)), "Las estadísticas de baloncesto no son las esperadas.");
        assertTrue(generador.estadisticasDisponibles(null).isEmpty(), "Sin equipo no hay estadísticas.");
    }

    @Test
    void testEstadisticaPorJugador()
    {
        Map<Socio, Integer> goles = generador.estadisticaPorJugador(cerros, "Goles", partidos, competencias, TipoCompetencia.TODAS);

        assertEquals(4, goles.get(ana), "Ana hizo cuatro goles en partidos internos.");
        assertEquals(5, goles.get(pedro), "Pedro hizo un gol interno y cuatro en el Torneo de los Cerros.");
    }

    @Test
    void testEstadisticaPorJugadorFiltrada()
    {
        Map<Socio, Integer> goles = generador.estadisticaPorJugador(cerros, "Goles", partidos, competencias, TipoCompetencia.INTERNOS);
        Map<Socio, Integer> asistencias = generador.estadisticaPorJugador(cerros, "Asistencias", partidos, competencias, TipoCompetencia.TODAS);

        assertEquals(1, goles.get(pedro), "En partidos internos Pedro solo hizo un gol.");
        assertEquals(1, asistencias.get(ana), "Ana tiene una asistencia.");
        assertEquals(0, asistencias.get(pedro), "Un jugador sin asistencias debe aparecer con cero.");
    }

    @Test
    void testResultadosJugadorEnPartidosDePractica() throws Exception
    {
        Tenis tenis = new Tenis(2, "Tenis");
        CanchaTenis cancha = new CanchaTenis("Tenis 1", true, 1, tenis);
        List<PartidoPractica> practicas = new ArrayList<PartidoPractica>();
        int[][] sets = { { 2, 0 }, { 1, 2 }, { 2, 1 } };
        for (int[] resultado : sets)
        {
            PartidoPractica partido = new PartidoPractica(LocalDate.of(2026, 11, 3), tenis, List.of(ana, pedro), cancha);
            List<EstadisticaPractica> estadisticas = new ArrayList<EstadisticaPractica>();
            estadisticas.add(new EstadisticaRaqueta(resultado[0], ana, 10, 1, 1));
            estadisticas.add(new EstadisticaRaqueta(resultado[1], pedro, 10, 1, 1));
            partido.finalizar(estadisticas);
            practicas.add(partido);
        }
        practicas.add(new PartidoPractica(LocalDate.of(2026, 11, 4), tenis, List.of(ana, pedro), cancha));

        Map<ResultadoPartido, Integer> resultados = generador.resultadosJugador(ana, tenis, practicas);

        assertEquals(2, resultados.get(ResultadoPartido.VICTORIA), "Ana ganó dos partidos de práctica.");
        assertEquals(1, resultados.get(ResultadoPartido.DERROTA), "Ana perdió un partido de práctica.");
        assertEquals(0, resultados.get(ResultadoPartido.EMPATE), "Un partido sin finalizar no cuenta.");
    }

    @Test
    void testEvolucionRankingSemanal()
    {
        RankingJugadorDisciplina ranking = new RankingJugadorDisciplina(ana, new Tenis(2, "Tenis"));
        ranking.setPuntajeElo(1010);
        ranking.registrarPuntaje(LocalDate.of(2026, 11, 3));
        ranking.setPuntajeElo(1020);
        ranking.registrarPuntaje(LocalDate.of(2026, 11, 5));
        ranking.setPuntajeElo(990);
        ranking.registrarPuntaje(LocalDate.of(2026, 11, 12));

        Map<LocalDate, Double> evolucion = generador.evolucionRankingSemanal(ranking);

        assertEquals(2, evolucion.size(), "Debe haber un punto por semana.");
        assertEquals(1020, evolucion.get(LocalDate.of(2026, 11, 2)), 0.001, "La semana queda con el último puntaje registrado.");
        assertEquals(990, evolucion.get(LocalDate.of(2026, 11, 9)), 0.001, "La segunda semana no es la esperada.");
        assertTrue(generador.evolucionRankingSemanal(null).isEmpty(), "Sin ranking no hay evolución.");
    }

    @Test
    void testIngresosSinImpuestosPorDiaYRubro()
    {
        LocalDate desde = LocalDate.of(2026, 11, 2);
        List<Venta> ventas = new ArrayList<Venta>();
        ventas.add(new Venta(desde, 1000, 12900, 0, 0, Rubro.TIENDA, ana, new ArrayList<>(), 0.19));
        ventas.add(new Venta(desde.plusDays(1), 0, 150000, 0, 0, Rubro.MENSUALIDAD, pedro, new ArrayList<>(), 0));
        ventas.add(new Venta(desde.plusDays(9), 0, 5000, 0, 0, Rubro.CAFETERIA, ana, new ArrayList<>(), 0));

        Map<LocalDate, Map<Rubro, Double>> ingresos = generador.ingresosSinImpuestos(ventas, desde, 5);

        assertEquals(5, ingresos.size(), "Debe haber un dato por cada uno de los 5 días.");
        assertEquals(10000, ingresos.get(desde).get(Rubro.TIENDA), 0.001, "Se descuentan la propina y el IVA.");
        assertEquals(0, ingresos.get(desde).get(Rubro.CAFETERIA), 0.001, "Un rubro sin ventas queda en cero.");
        assertEquals(150000, ingresos.get(desde.plusDays(1)).get(Rubro.MENSUALIDAD), 0.001, "La mensualidad no tiene impuestos.");
        assertFalse(ingresos.containsKey(desde.plusDays(9)), "Una venta fuera del periodo no cuenta.");
    }

    @Test
    void testAsistenciaSemanalDeUnEquipo()
    {
        Socio externo = new Socio(30, "Luis Rey", "lrey", "3");
        Entrenador entrenador = new Entrenador(40, "Carla Gomez", "carla", "4", "EMP-002");
        CanchaTenis cancha = new CanchaTenis("Cancha 1", false, 0, new Tenis(2, "Tenis"));
        SesionEntrenamiento lunes = new SesionEntrenamiento(LocalDate.of(2026, 11, 2), LocalTime.of(7, 0), 60, entrenador,
                cancha, List.of(ana, pedro, externo));
        lunes.registrarAsistencia(ana, EstadoAsistencia.ASISTIO, 5, "");
        lunes.registrarAsistencia(pedro, EstadoAsistencia.LLEGOTARDE, 4, "");
        lunes.registrarAsistencia(externo, EstadoAsistencia.ASISTIO, 4, "");
        SesionEntrenamiento jueves = new SesionEntrenamiento(LocalDate.of(2026, 11, 5), LocalTime.of(7, 0), 60, entrenador,
                cancha, List.of(ana, pedro));
        jueves.registrarAsistencia(ana, EstadoAsistencia.ASISTIO, 5, "");
        jueves.registrarAsistencia(pedro, EstadoAsistencia.FALTO, 1, "");

        Map<LocalDate, Integer> asistencia = generador.asistenciaSemanal(cerros, List.of(lunes, jueves),
                LocalDate.of(2026, 11, 4), 2);

        assertEquals(2, asistencia.size(), "Debe haber un dato por semana.");
        assertEquals(3, asistencia.get(LocalDate.of(2026, 11, 2)), "Cuentan las asistencias y llegadas tarde del equipo.");
        assertEquals(0, asistencia.get(LocalDate.of(2026, 11, 9)), "Una semana sin sesiones queda en cero.");
    }
}
