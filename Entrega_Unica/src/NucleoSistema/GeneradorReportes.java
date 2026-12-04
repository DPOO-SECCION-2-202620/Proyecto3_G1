package NucleoSistema;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import DeportesConjunto_Competencias.ASCUN;
import DeportesConjunto_Competencias.Competencia;
import DeportesConjunto_Competencias.Equipo;
import DeportesConjunto_Competencias.InscripcionEquipo;
import DeportesConjunto_Competencias.TorneoCerros;
import DeportesIndividuales.DisciplinaIndividual;
import DeportesIndividuales.EstadisticaPractica;
import DeportesIndividuales.PartidoPractica;
import DeportesIndividuales.RankingJugadorDisciplina;
import Entrenamiento.AsistenciaEntrenamiento;
import Entrenamiento.EstadoAsistencia;
import Entrenamiento.SesionEntrenamiento;
import PartidosEquipo_Estadisticas.EstadisticaBaloncesto;
import PartidosEquipo_Estadisticas.EstadisticaConjunto;
import PartidosEquipo_Estadisticas.EstadisticaFutbol;
import PartidosEquipo_Estadisticas.EstadisticaVoleibol;
import PartidosEquipo_Estadisticas.Partido;
import PartidosEquipo_Estadisticas.PartidoExterno;
import PartidosEquipo_Estadisticas.PartidoInterno;
import Tienda_Cafeteria_Inventario.Rubro;
import Tienda_Cafeteria_Inventario.Venta;
import TorneosInternos.InscripcionTorneo;
import TorneosInternos.Torneo;
import Usuarios.Socio;

public class GeneradorReportes {

	public GeneradorReportes() {
		super();
	}

	public Map<LocalDate, Map<Rubro, Double>> reporteVentas(List<Venta> ventas, Rubro rubro, Periodo periodo) {
		Map<LocalDate, Map<Rubro, Double>> ventasDiscriminadas = new TreeMap<>();

		if (ventas == null || periodo == null) {
			return ventasDiscriminadas;
		}

		for (Venta venta : ventas) {
			if (venta == null || venta.getRubro() == null) {
				continue;
			}
			if (rubro != null && venta.getRubro() != rubro) {
				continue;
			}

			if (venta.getFecha() == null) {
				continue;
			}
			LocalDate fecha = venta.getFecha();

			LocalDate clave;
			switch (periodo) {
				case SEMANAL:
					clave = fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
					break;
				case MENSUAL:
					clave = fecha.withDayOfMonth(1);
					break;
				default:
					clave = fecha;
					break;
			}

			Map<Rubro, Double> totalesPorRubro = ventasDiscriminadas.get(clave);
			if (totalesPorRubro == null) {
				totalesPorRubro = new HashMap<>();
				ventasDiscriminadas.put(clave, totalesPorRubro);
			}
			double acumulado = totalesPorRubro.getOrDefault(venta.getRubro(), 0.0);
			totalesPorRubro.put(venta.getRubro(), acumulado + venta.getTotal());
		}

		return ventasDiscriminadas;
	}

	public Map<Socio, Integer> reporteAsistencias(List<AsistenciaEntrenamiento> asistencias) {
		Map<Socio, Integer> asistenciasPorSocio = new HashMap<>();

		if (asistencias == null) {
			return asistenciasPorSocio;
		}

		for (AsistenciaEntrenamiento asistencia : asistencias) {
			if (asistencia != null && asistencia.getJugador() != null
					&& asistencia.getEstado() != EstadoAsistencia.FALTO) {
				Socio socio = asistencia.getJugador();

				int totalAsistencias = asistenciasPorSocio.getOrDefault(socio, 0);
				asistenciasPorSocio.put(socio, totalAsistencias + 1);
			}
		}

		return asistenciasPorSocio;
	}

	public List<String> reporteResultados(List<Partido> partidos) {
		List<String> resultadosFormateados = new ArrayList<>();

		if (partidos == null) {
			return resultadosFormateados;
		}

		for (Partido partido : partidos) {
			if (partido != null) {
				resultadosFormateados.add(partido.toString());
			}
		}

		return resultadosFormateados;
	}

	public List<RankingJugadorDisciplina> reporteRankings(List<RankingJugadorDisciplina> rankingsGlobales) {
		List<RankingJugadorDisciplina> listaOrdenada = new ArrayList<>();

		if (rankingsGlobales == null) {
			return listaOrdenada;
		}

		listaOrdenada.addAll(rankingsGlobales);

		listaOrdenada.sort((r1, r2) -> {
			if (r1 == null || r2 == null) return 0;
			return Double.compare(r2.getPuntajeElo(), r1.getPuntajeElo());
		});

		return listaOrdenada;
	}

	public static final String APORTE = "Aporte";
	public static final String CUPOS_NORMALES = "Cupos normales ocupados";
	public static final String CUPOS_PREFERENCIALES = "Cupos preferenciales ocupados";
	public static final String CUPOS_LIBRES = "Cupos libres";

	public Map<ResultadoPartido, Integer> resultadosEquipo(Equipo equipo, List<Partido> partidos,
			List<Competencia> competencias, TipoCompetencia tipo) {
		Map<ResultadoPartido, Integer> resultados = resultadosVacios();
		if (equipo == null || partidos == null) {
			return resultados;
		}
		for (Partido partido : partidosDelTipo(partidos, competencias, tipo)) {
			if (!juegaEquipo(partido, equipo)) {
				continue;
			}
			int propios;
			int rivales;
			if (partido instanceof PartidoInterno) {
				PartidoInterno interno = (PartidoInterno) partido;
				if (interno.getEquipoLocal() == equipo) {
					propios = interno.getMarcadorLocal();
					rivales = interno.getMarcadorVisitante();
				} else {
					propios = interno.getMarcadorVisitante();
					rivales = interno.getMarcadorLocal();
				}
			} else {
				PartidoExterno externo = (PartidoExterno) partido;
				propios = externo.getMarcadorPropio();
				rivales = externo.getMarcadorRival();
			}
			sumarResultado(resultados, propios, rivales);
		}
		return resultados;
	}

	public Map<ResultadoPartido, Integer> resultadosJugador(Socio jugador, DisciplinaIndividual disciplina,
			List<PartidoPractica> partidos) {
		Map<ResultadoPartido, Integer> resultados = resultadosVacios();
		if (jugador == null || partidos == null) {
			return resultados;
		}
		for (PartidoPractica partido : partidos) {
			if (!partido.isFinalizado() || !partido.getJugadores().contains(jugador)) {
				continue;
			}
			if (disciplina != null && !partido.getDisciplina().equals(disciplina)) {
				continue;
			}
			int propios = 0;
			int mejorRival = 0;
			for (EstadisticaPractica estadistica : partido.getEstadisticas()) {
				if (estadistica.getJugador() == jugador) {
					propios = estadistica.getSetsGanados();
				} else if (estadistica.getSetsGanados() > mejorRival) {
					mejorRival = estadistica.getSetsGanados();
				}
			}
			sumarResultado(resultados, propios, mejorRival);
		}
		return resultados;
	}

	public List<String> estadisticasDisponibles(Equipo equipo) {
		List<String> estadisticas = new ArrayList<>();
		if (equipo == null) {
			return estadisticas;
		}
		String deporte = equipo.getDeporte().getNombre().toLowerCase();
		if (deporte.equals("futbol")) {
			estadisticas.add("Goles");
			estadisticas.add("Asistencias");
		} else if (deporte.equals("baloncesto")) {
			estadisticas.add("Puntos");
			estadisticas.add("Rebotes");
		} else if (deporte.equals("voleibol")) {
			estadisticas.add("Aces");
			estadisticas.add("Bloqueos");
		}
		estadisticas.add(APORTE);
		return estadisticas;
	}

	public Map<Socio, Integer> estadisticaPorJugador(Equipo equipo, String estadistica, List<Partido> partidos,
			List<Competencia> competencias, TipoCompetencia tipo) {
		Map<Socio, Integer> totales = new LinkedHashMap<>();
		if (equipo == null || estadistica == null || partidos == null) {
			return totales;
		}
		for (InscripcionEquipo inscripcion : equipo.getInscripciones()) {
			totales.put(inscripcion.getJugador(), 0);
		}
		for (Partido partido : partidosDelTipo(partidos, competencias, tipo)) {
			if (!juegaEquipo(partido, equipo)) {
				continue;
			}
			for (EstadisticaConjunto estadisticaJugador : partido.getEstadisticas()) {
				InscripcionEquipo inscripcion = estadisticaJugador.getJugador();
				if (inscripcion == null || inscripcion.getEquipo() != equipo) {
					continue;
				}
				Socio jugador = inscripcion.getJugador();
				int acumulado = totales.getOrDefault(jugador, 0);
				totales.put(jugador, acumulado + valorDe(estadisticaJugador, estadistica));
			}
		}
		return totales;
	}

	public Map<LocalDate, Double> evolucionRankingSemanal(RankingJugadorDisciplina ranking) {
		Map<LocalDate, Double> evolucion = new TreeMap<>();
		if (ranking == null) {
			return evolucion;
		}
		for (Map.Entry<LocalDate, Double> punto : ranking.getHistorialPuntajes().entrySet()) {
			LocalDate semana = punto.getKey().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
			evolucion.put(semana, punto.getValue());
		}
		return evolucion;
	}

	public Map<String, Integer> ocupacionTorneo(Torneo torneo) {
		Map<String, Integer> ocupacion = new LinkedHashMap<>();
		if (torneo == null) {
			return ocupacion;
		}
		int preferenciales = 0;
		for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
			if (inscripcion.esPreferencial()) {
				preferenciales++;
			}
		}
		int ocupados = torneo.getInscripciones().size();
		ocupacion.put(CUPOS_NORMALES, ocupados - preferenciales);
		ocupacion.put(CUPOS_PREFERENCIALES, preferenciales);
		ocupacion.put(CUPOS_LIBRES, torneo.getCupos() - ocupados);
		return ocupacion;
	}

	private Map<ResultadoPartido, Integer> resultadosVacios() {
		Map<ResultadoPartido, Integer> resultados = new LinkedHashMap<>();
		for (ResultadoPartido resultado : ResultadoPartido.values()) {
			resultados.put(resultado, 0);
		}
		return resultados;
	}

	private void sumarResultado(Map<ResultadoPartido, Integer> resultados, int propios, int rivales) {
		ResultadoPartido resultado = ResultadoPartido.EMPATE;
		if (propios > rivales) {
			resultado = ResultadoPartido.VICTORIA;
		} else if (propios < rivales) {
			resultado = ResultadoPartido.DERROTA;
		}
		resultados.put(resultado, resultados.get(resultado) + 1);
	}

	private boolean juegaEquipo(Partido partido, Equipo equipo) {
		if (partido instanceof PartidoInterno) {
			PartidoInterno interno = (PartidoInterno) partido;
			return interno.getEquipoLocal() == equipo || interno.getEquipoVisitante() == equipo;
		}
		if (partido instanceof PartidoExterno) {
			return ((PartidoExterno) partido).getEquipo() == equipo;
		}
		return false;
	}

	// Los partidos internos salen del historial y los externos de cada competencia, porque al cargar el JSON
	// la competencia y el historial guardan copias distintas del mismo partido externo.
	private List<Partido> partidosDelTipo(List<Partido> partidos, List<Competencia> competencias,
			TipoCompetencia tipo) {
		List<Partido> resultado = new ArrayList<>();
		boolean todas = tipo == null || tipo == TipoCompetencia.TODAS;
		if (todas || tipo == TipoCompetencia.INTERNOS) {
			for (Partido partido : partidos) {
				if (partido instanceof PartidoInterno) {
					resultado.add(partido);
				}
			}
		}
		if (competencias != null) {
			for (Competencia competencia : competencias) {
				boolean esDelTipo = todas || (tipo == TipoCompetencia.ASCUN && competencia instanceof ASCUN)
						|| (tipo == TipoCompetencia.TORNEO_CERROS && competencia instanceof TorneoCerros);
				if (esDelTipo) {
					resultado.addAll(competencia.getListaPartidos());
				}
			}
		}
		return resultado;
	}

	private int valorDe(EstadisticaConjunto estadistica, String nombre) {
		if (nombre.equals(APORTE)) {
			return estadistica.calcularAporte();
		}
		if (estadistica instanceof EstadisticaFutbol) {
			EstadisticaFutbol futbol = (EstadisticaFutbol) estadistica;
			if (nombre.equals("Goles")) {
				return futbol.getGoles();
			}
			if (nombre.equals("Asistencias")) {
				return futbol.getAsistencias();
			}
		} else if (estadistica instanceof EstadisticaBaloncesto) {
			EstadisticaBaloncesto baloncesto = (EstadisticaBaloncesto) estadistica;
			if (nombre.equals("Puntos")) {
				return baloncesto.getPuntos();
			}
			if (nombre.equals("Rebotes")) {
				return baloncesto.getRebotes();
			}
		} else if (estadistica instanceof EstadisticaVoleibol) {
			EstadisticaVoleibol voleibol = (EstadisticaVoleibol) estadistica;
			if (nombre.equals("Aces")) {
				return voleibol.getAces();
			}
			if (nombre.equals("Bloqueos")) {
				return voleibol.getBloqueos();
			}
		}
		return 0;
	}

	public Map<LocalDate, Map<Rubro, Double>> ingresosSinImpuestos(List<Venta> ventas, LocalDate desde, int dias) {
		Map<LocalDate, Map<Rubro, Double>> ingresos = new TreeMap<>();
		if (desde == null || dias <= 0) {
			return ingresos;
		}
		for (int dia = 0; dia < dias; dia++) {
			Map<Rubro, Double> porRubro = new LinkedHashMap<>();
			for (Rubro rubro : Rubro.values()) {
				porRubro.put(rubro, 0.0);
			}
			ingresos.put(desde.plusDays(dia), porRubro);
		}
		if (ventas == null) {
			return ingresos;
		}
		for (Venta venta : ventas) {
			Map<Rubro, Double> porRubro = ingresos.get(venta.getFecha());
			if (porRubro != null) {
				double sinImpuestos = (venta.getTotal() - venta.getPropina()) / (1 + venta.getTasaImpuestos());
				porRubro.put(venta.getRubro(), porRubro.get(venta.getRubro()) + sinImpuestos);
			}
		}
		return ingresos;
	}

	public Map<LocalDate, Integer> asistenciaSemanal(Equipo equipo, List<SesionEntrenamiento> sesiones, LocalDate desde,
			int semanas) {
		Map<LocalDate, Integer> asistencia = new TreeMap<>();
		if (equipo == null || desde == null || semanas <= 0) {
			return asistencia;
		}
		LocalDate primerLunes = desde.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
		for (int semana = 0; semana < semanas; semana++) {
			asistencia.put(primerLunes.plusWeeks(semana), 0);
		}
		if (sesiones == null) {
			return asistencia;
		}
		for (SesionEntrenamiento sesion : sesiones) {
			LocalDate lunes = sesion.getFecha().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
			if (!asistencia.containsKey(lunes)) {
				continue;
			}
			for (AsistenciaEntrenamiento registro : sesion.getAsistencias()) {
				boolean asistio = registro.getEstado() == EstadoAsistencia.ASISTIO
						|| registro.getEstado() == EstadoAsistencia.LLEGOTARDE;
				if (asistio && equipo.getInscripcionDe(registro.getJugador()) != null) {
					asistencia.put(lunes, asistencia.get(lunes) + 1);
				}
			}
		}
		return asistencia;
	}

}
