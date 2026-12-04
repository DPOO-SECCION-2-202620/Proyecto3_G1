package Consola;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import DeportesConjunto_Competencias.ASCUN;
import DeportesConjunto_Competencias.Categoria;
import DeportesConjunto_Competencias.Competencia;
import DeportesConjunto_Competencias.Equipo;
import DeportesConjunto_Competencias.FaseASCUN;
import DeportesConjunto_Competencias.InscripcionEquipo;
import DeportesConjunto_Competencias.TorneoCerros;
import DeportesIndividuales.DisciplinaIndividual;
import DeportesIndividuales.EstadisticaPractica;
import DeportesIndividuales.EstadisticaRaqueta;
import DeportesIndividuales.PartidoPractica;
import Entrenamiento.EstadoAsistencia;
import Entrenamiento.SesionEntrenamiento;
import Instalaciones.InstalacionIndividual;
import NucleoSistema.ClubSeneca;
import PartidosEquipo_Estadisticas.EstadisticaBaloncesto;
import PartidosEquipo_Estadisticas.EstadisticaConjunto;
import PartidosEquipo_Estadisticas.EstadisticaFutbol;
import TorneosInternos.InscripcionTorneoEquipo;
import TorneosInternos.InscripcionTorneoIndividual;
import Tienda_Cafeteria_Inventario.Producto;
import Tienda_Cafeteria_Inventario.Rubro;
import TorneosInternos.Torneo;
import Usuarios.Empleado;
import Usuarios.Entrenador;
import Usuarios.Socio;

// Datos de ejemplo para las gráficas (mock-up). Vuelve a crear los datos de DatosIniciales y agrega
// partidos con estadísticas, semanas de partidos de práctica e inscripciones en los torneos internos.
public class DatosGraficas {

	private static final Random AZAR = new Random(2026);

	public static void main(String[] args) throws Exception {
		DatosIniciales.main(args);
		ClubSeneca club = new ClubSeneca("Club Seneca");
		club.cargarDatos();

		Equipo cerros = buscarEquipo(club, "Cerros FC");
		Equipo andes = buscarEquipo(club, "Andes FC");
		for (int numero = 1; numero <= 8; numero++) {
			Socio socio = club.crearSocio(20 + numero, "Rival Andes " + numero, "andes" + numero, "clave");
			club.inscribirJugador(socio, andes, "Posicion " + numero, numero);
		}
		Equipo basket = buscarEquipo(club, "Basket Seneca");
		for (int numero = 6; numero <= 6; numero++) {
			club.inscribirJugador(club.buscarSocio(String.format("jugador%02d", numero)), basket, "Posicion " + numero,
					numero);
		}
		Equipo basketRival = club.crearEquipo("Basket Andes", 8, basket.getDeporte(), Categoria.MAYORES);
		for (int numero = 1; numero <= 6; numero++) {
			Socio socio = club.crearSocio(22 + numero, "Rival Basket " + numero, "basket" + numero, "clave");
			club.inscribirJugador(socio, basketRival, "Posicion " + numero, numero);
		}

		int[][] marcadoresFutbol = { { 2, 1 }, { 0, 0 }, { 3, 1 }, { 1, 2 }, { 2, 2 }, { 4, 0 } };
		for (int[] marcador : marcadoresFutbol) {
			club.registrarPartidoInterno(cerros, andes, marcador[0], marcador[1], estadisticasFutbol(cerros, marcador[0]));
		}
		int[][] marcadoresBasket = { { 78, 70 }, { 65, 72 }, { 81, 79 } };
		for (int[] marcador : marcadoresBasket) {
			club.registrarPartidoInterno(basket, basketRival, marcador[0], marcador[1],
					estadisticasBaloncesto(basket, marcador[0]));
		}

		LocalDate hoy = LocalDate.now();
		Competencia cerrosLiga = new TorneoCerros("Torneo de los Cerros 2026", hoy.getYear(), 7, Categoria.MAYORES,
				cerros.getDeporte());
		Competencia ascun = new ASCUN("ASCUN 2026", hoy.getYear(), 7, Categoria.MAYORES, cerros.getDeporte(),
				FaseASCUN.GRUPOS);
		registrarExternos(club, cerrosLiga, cerros, hoy, new int[][] { { 1, 0 }, { 2, 3 }, { 1, 1 } }, "Universidad del Norte");
		registrarExternos(club, ascun, cerros, hoy, new int[][] { { 3, 0 }, { 0, 1 }, { 2, 1 }, { 1, 1 } },
				"Universidad Central");

		DisciplinaIndividual tenis = club.getDisciplinas().get(0);
		InstalacionIndividual cancha = tenis.getInstalaciones().get(0);
		List<Socio> tenistas = new ArrayList<>();
		for (int numero = 1; numero <= 3; numero++) {
			tenistas.add(club.buscarSocio(String.format("jugador%02d", numero)));
		}
		tenistas.add(club.buscarSocio("ana"));
		for (int semana = 8; semana >= 1; semana--) {
			for (int partido = 0; partido < 2; partido++) {
				Socio primero = tenistas.get(AZAR.nextInt(tenistas.size()));
				Socio segundo = tenistas.get(AZAR.nextInt(tenistas.size()));
				while (segundo == primero) {
					segundo = tenistas.get(AZAR.nextInt(tenistas.size()));
				}
				LocalDate fecha = hoy.minusWeeks(semana).plusDays(partido * 3);
				PartidoPractica practica = club.programarPartidoPractica(tenis, cancha, fecha, List.of(primero, segundo));
				if (practica != null) {
					int setsPrimero = 2;
					int setsSegundo = AZAR.nextInt(2);
					if (AZAR.nextBoolean()) {
						setsPrimero = setsSegundo;
						setsSegundo = 2;
					}
					List<EstadisticaPractica> estadisticas = new ArrayList<>();
					estadisticas.add(new EstadisticaRaqueta(setsPrimero, primero, 6 * setsPrimero + 3, AZAR.nextInt(6), AZAR.nextInt(10)));
					estadisticas.add(new EstadisticaRaqueta(setsSegundo, segundo, 6 * setsSegundo + 3, AZAR.nextInt(6), AZAR.nextInt(10)));
					club.finalizarPartidoPractica(practica, estadisticas);
				}
			}
		}

		for (Torneo torneo : club.getTorneos()) {
			if (torneo.getNombre().startsWith("Copa Tenis")) {
				club.inscribirEnTorneo(torneo, new InscripcionTorneoIndividual(club.buscarSocio("ana"), null));
				club.inscribirEnTorneo(torneo, new InscripcionTorneoIndividual(tenistas.get(0), null));
			} else if (torneo.getNombre().startsWith("Mini-campeonato")) {
				club.inscribirEnTorneo(torneo, new InscripcionTorneoEquipo(cerros));
			}
		}

		registrarEntrenamientos(club, cerros, cancha, hoy);
		registrarIngresos(club, cancha, hoy);

		club.guardarDatos();
		System.out.println("Datos para las gráficas agregados en datos/club.json");
	}

	private static void registrarEntrenamientos(ClubSeneca club, Equipo equipo, InstalacionIndividual instalacion,
			LocalDate hoy) {
		Entrenador entrenador = null;
		for (Empleado empleado : club.getEmpleados()) {
			if (entrenador == null && empleado instanceof Entrenador) {
				entrenador = (Entrenador) empleado;
			}
		}
		List<Socio> convocados = new ArrayList<>();
		for (InscripcionEquipo inscripcion : habilitados(equipo)) {
			convocados.add(inscripcion.getJugador());
		}
		LocalDate lunes = hoy.with(DayOfWeek.MONDAY);
		for (int semana = 7; semana >= 0; semana--) {
			for (int dia = 0; dia < 2; dia++) {
				LocalDate fecha = lunes.minusWeeks(semana).plusDays(dia * 2);
				if (fecha.isAfter(hoy)) {
					continue;
				}
				SesionEntrenamiento sesion = club.planearSesion(entrenador, fecha, LocalTime.of(7, 0), 90, instalacion,
						convocados);
				for (Socio jugador : convocados) {
					int sorteo = AZAR.nextInt(10);
					EstadoAsistencia estado = sorteo < 6 ? EstadoAsistencia.ASISTIO
							: sorteo < 8 ? EstadoAsistencia.LLEGOTARDE : EstadoAsistencia.FALTO;
					club.registrarAsistencia(sesion, jugador, estado, 3 + AZAR.nextInt(3), "");
				}
			}
		}
	}

	private static void registrarIngresos(ClubSeneca club, InstalacionIndividual instalacion, LocalDate hoy) {
		for (int dia = 4; dia >= 0; dia--) {
			for (int numero = 1; numero <= 1 + AZAR.nextInt(3); numero++) {
				Socio socio = club.buscarSocio(String.format("jugador%02d", numero + dia));
				club.registrarMensualidad(socio, 150000, hoy.minusDays(dia));
			}
		}
		Socio comprador = club.buscarSocio("ana");
		Rubro[] rubros = { Rubro.TIENDA, Rubro.CAFETERIA };
		for (Rubro rubro : rubros) {
			List<Producto> productos = club.getProductosDisponibles(rubro);
			for (int i = 0; i < productos.size() && i < 3; i++) {
				club.registrarVenta(comprador, Map.of(productos.get(i), 1), rubro, instalacion, null, 0, 0);
			}
		}
	}

	private static Equipo buscarEquipo(ClubSeneca club, String nombre) {
		for (Equipo equipo : club.getEquipos()) {
			if (equipo.getNombre().equals(nombre)) {
				return equipo;
			}
		}
		throw new IllegalStateException("No existe el equipo " + nombre);
	}

	private static List<InscripcionEquipo> habilitados(Equipo equipo) {
		List<InscripcionEquipo> jugadores = new ArrayList<>();
		for (InscripcionEquipo inscripcion : equipo.getInscripciones()) {
			if (inscripcion.estaHabilitado()) {
				jugadores.add(inscripcion);
			}
		}
		return jugadores;
	}

	private static List<EstadisticaConjunto> estadisticasFutbol(Equipo equipo, int goles) {
		List<InscripcionEquipo> jugadores = habilitados(equipo);
		int[] golesPorJugador = new int[jugadores.size()];
		for (int gol = 0; gol < goles; gol++) {
			golesPorJugador[AZAR.nextInt(jugadores.size())]++;
		}
		List<EstadisticaConjunto> estadisticas = new ArrayList<>();
		for (int i = 0; i < jugadores.size(); i++) {
			estadisticas.add(new EstadisticaFutbol(jugadores.get(i), golesPorJugador[i], AZAR.nextInt(2), 0, 0));
		}
		return estadisticas;
	}

	private static List<EstadisticaConjunto> estadisticasBaloncesto(Equipo equipo, int puntos) {
		List<InscripcionEquipo> jugadores = habilitados(equipo);
		int[] puntosPorJugador = new int[jugadores.size()];
		for (int canasta = 0; canasta < puntos / 2; canasta++) {
			puntosPorJugador[AZAR.nextInt(jugadores.size())] += 2;
		}
		List<EstadisticaConjunto> estadisticas = new ArrayList<>();
		for (int i = 0; i < jugadores.size(); i++) {
			estadisticas.add(new EstadisticaBaloncesto(jugadores.get(i), puntosPorJugador[i], AZAR.nextInt(9)));
		}
		return estadisticas;
	}

	private static void registrarExternos(ClubSeneca club, Competencia competencia, Equipo equipo, LocalDate hoy,
			int[][] marcadores, String rival) {
		club.inscribirEquipoEnCompetencia(equipo, competencia);
		for (InscripcionEquipo inscripcion : habilitados(equipo)) {
			competencia.getInscripcionDe(equipo).agregarANomina(inscripcion.getJugador());
		}
		for (int i = 0; i < marcadores.length; i++) {
			club.registrarPartidoExterno(competencia, equipo, hoy.minusWeeks(marcadores.length - i), marcadores[i][0],
					marcadores[i][1], rival, "Estadio " + rival, estadisticasFutbol(equipo, marcadores[i][0]));
		}
	}
}
