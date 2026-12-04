package Consola;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import Tienda_Cafeteria_Inventario.Alergeno;
import Tienda_Cafeteria_Inventario.Articulo;
import Tienda_Cafeteria_Inventario.Bebida;
import Tienda_Cafeteria_Inventario.Snack;
import DeportesConjunto_Competencias.Baloncesto;
import DeportesConjunto_Competencias.Categoria;
import DeportesConjunto_Competencias.Equipo;
import DeportesConjunto_Competencias.Futbol;
import DeportesIndividuales.Modalidad;
import DeportesIndividuales.NivelJugador;
import DeportesIndividuales.Padel;
import DeportesIndividuales.Tenis;
import DeportesIndividuales.TenisDeMesa;
import Excepciones.ReglaNegocioException;
import Instalaciones.CanchaPadel;
import Instalaciones.CanchaTenis;
import Instalaciones.MesaTenisDeMesa;
import NucleoSistema.ClubSeneca;
import TorneosInternos.Encuentro;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.InscripcionTorneoIndividual;
import TorneosInternos.JugadorTorneo;
import TorneosInternos.PremiacionCompetitiva;
import TorneosInternos.PremiacionRecreativa;
import TorneosInternos.TorneoConjunto;
import TorneosInternos.Torneo;
import TorneosInternos.TorneoIndividual;
import TurnosEmpleados.Turno;
import Usuarios.Administrador;
import Usuarios.Entrenador;
import Usuarios.Fisioterapeuta;
import Usuarios.Socio;

public class DatosIniciales {

	public static void main(String[] args) throws Exception {
		ClubSeneca club = new ClubSeneca("Club Seneca");

		club.registrarUsuario(new Administrador("Admin Seneca", "admin", "admin123"));
		Entrenador luis = new Entrenador(38, "Luis Perez", "luis", "clave-luis", "EMP-001");
		Entrenador carla = new Entrenador(34, "Carla Gomez", "carla", "clave-carla", "EMP-002");
		Entrenador pablo = new Entrenador(41, "Pablo Rios", "pablo", "clave-pablo", "EMP-003");
		Fisioterapeuta marta = new Fisioterapeuta(36, "Marta Diaz", "marta", "clave-marta", "EMP-004");
		Fisioterapeuta diego = new Fisioterapeuta(39, "Diego Castro", "diego", "clave-diego", "EMP-005");
		club.registrarUsuario(luis);
		club.registrarUsuario(carla);
		club.registrarUsuario(pablo);
		club.registrarUsuario(marta);
		club.registrarUsuario(diego);

		Turno turnoLuis = turno(8, 12);
		Turno turnoCarla = turno(8, 12);
		Turno turnoPablo = turno(8, 12);
		Turno turnoMarta = turno(8, 12);
		club.asignarTurno(luis, turnoLuis);
		club.asignarTurno(carla, turnoCarla);
		club.asignarTurno(pablo, turnoPablo);
		club.asignarTurno(marta, turnoMarta);
		club.asignarTurno(diego, turno(14, 18));

		club.registrarSolicitudTurno(luis, turnoLuis, turno(14, 18));
		club.registrarSolicitudTurno(marta, turnoMarta, turno(14, 18));

		Socio[] jugadores = new Socio[10];
		for (int numero = 1; numero <= 9; numero++) {
			jugadores[numero] = club.crearSocio(19 + numero, "Jugador " + numero,
					String.format("jugador%02d", numero), "clave" + numero);
		}
		club.crearSocio(24, "Ana Torres", "ana", "clave-ana");
		club.crearSocio(15, "Nino Sub17", "nino", "clave-nino");

		Equipo cerros = club.crearEquipo("Cerros FC", 10, new Futbol(), Categoria.MAYORES);
		for (int numero = 1; numero <= 8; numero++) {
			club.inscribirJugador(jugadores[numero], cerros, "Posicion " + numero, numero);
		}
		cerros.getInscripcionDe(jugadores[8]).registrarTarjetas(0, 1);

		club.crearEquipo("Andes FC", 8, new Futbol(), Categoria.MAYORES);
		club.crearEquipo("Seneca Sub17", 8, new Futbol(), Categoria.SUB17);

		Equipo basket = club.crearEquipo("Basket Seneca", 6, new Baloncesto(), Categoria.MAYORES);
		for (int numero = 1; numero <= 5; numero++) {
			club.inscribirJugador(jugadores[numero], basket, "Posicion " + numero, numero);
		}
		basket.getInscripcionDe(jugadores[5]).registrarTarjetas(0, 1);

		Tenis tenis = new Tenis(2, "Tenis");
		new CanchaTenis("Cancha Tenis 1", false, 1, tenis);
		new CanchaTenis("Cancha Tenis 2", true, 1, tenis);
		club.registrarDisciplina(tenis);
		for (int numero = 1; numero <= 3; numero++) {
			club.inscribirEnDisciplina(jugadores[numero], tenis, NivelJugador.INTERMEDIO);
		}
		Socio ana = club.buscarSocio("ana");
		club.inscribirEnDisciplina(ana, tenis, NivelJugador.INTERMEDIO);
		club.getRanking(tenis, ana).setPuntajeElo(1100);
		club.inscribirEnDisciplina(carla, tenis, NivelJugador.INTERMEDIO);
		club.registrarParticipanteExterno(20, "Valentina Ruiz", "valentina", "clave-valentina", true,
				Map.of(tenis, NivelJugador.INTERMEDIO));

		LocalDate domingo = LocalDate.now().plusDays(14);
		while (domingo.getDayOfWeek() != DayOfWeek.SUNDAY) {
			domingo = domingo.plusDays(1);
		}
		club.agregarTorneo(new TorneoIndividual("Copa Tenis Intermedio", 4, domingo, domingo.minusDays(7),
				new PremiacionRecreativa(), tenis, NivelJugador.INTERMEDIO, Modalidad.SENCILLOS));
		club.agregarTorneo(new TorneoConjunto("Mini-campeonato Futbol Mayores", 4, domingo, domingo.minusDays(7),
				new PremiacionCompetitiva(50000), cerros.getDeporte(), Categoria.MAYORES));
		
		club.reabastecerTienda(new Articulo("Pelotas de tenis (x3)", "Equipamiento", 15000, 20), 1);
		club.reabastecerTienda(new Articulo("Camiseta Seneca", "Ropa", 45000, 10), 1);
		club.reabasteceCafeteriaSocios(new Bebida("Agua", "Bebida fría", 3000, 30, false), 1);
		club.reabasteceCafeteriaSocios(new Snack("Barra de cereal", "Snack", 4000, 25, List.of(Alergeno.GLUTEN)), 1);
		club.reabasteceCafeteriaSocios(new Bebida("Café", "Bebida caliente", 3500, 40, true), 1);

		agregarDatosDePrueba(club, tenis, domingo);

		club.guardarDatos();
		System.out.println("Datos iniciales creados en datos/club.json");
	}

	private static void agregarDatosDePrueba(ClubSeneca club, Tenis tenis, LocalDate domingo) throws ReglaNegocioException {
		Socio ana = club.buscarSocio("ana");
		Socio[] jugadores = new Socio[10];
		for (int numero = 1; numero <= 9; numero++) {
			jugadores[numero] = club.buscarSocio(String.format("jugador%02d", numero));
		}
		for (int numero = 4; numero <= 6; numero++) {
			club.inscribirEnDisciplina(jugadores[numero], tenis, NivelJugador.INTERMEDIO);
		}

		Padel padel = new Padel(2, "Padel");
		new CanchaPadel("Cancha Padel 1", true, 2, padel);
		club.registrarDisciplina(padel);
		TenisDeMesa tenisDeMesa = new TenisDeMesa(2, "TenisDeMesa");
		new MesaTenisDeMesa("Mesa 1", true, 3, tenisDeMesa);
		club.registrarDisciplina(tenisDeMesa);
		club.inscribirEnDisciplina(ana, padel, NivelJugador.INTERMEDIO);
		club.inscribirEnDisciplina(ana, tenisDeMesa, NivelJugador.PRINCIPIANTE);
		for (int numero = 1; numero <= 4; numero++) {
			club.inscribirEnDisciplina(jugadores[numero], padel, NivelJugador.INTERMEDIO);
			club.inscribirEnDisciplina(jugadores[numero], tenisDeMesa, NivelJugador.PRINCIPIANTE);
		}

		Torneo dobles = torneoTenis(club, "Tenis Dobles Intermedio", 4, domingo, domingo.minusDays(7), tenis, Modalidad.DOBLES);
		club.inscribirEnTorneo(dobles, new InscripcionTorneoIndividual(jugadores[2], jugadores[3]));
		club.agregarTorneo(new TorneoIndividual("Copa Padel Dobles", 8, domingo.plusDays(7), domingo, new PremiacionRecreativa(),
				padel, NivelJugador.INTERMEDIO, Modalidad.DOBLES));
		club.agregarTorneo(new TorneoIndividual("Copa Tenis de Mesa", 4, domingo.plusDays(7), domingo,
				new PremiacionCompetitiva(20000), tenisDeMesa, NivelJugador.PRINCIPIANTE, Modalidad.SENCILLOS));

		LocalDate hoy = LocalDate.now();
		Torneo listo = torneoTenis(club, "Relampago Tenis (4 inscritos)", 4, domingo, hoy.minusDays(1), tenis,
				Modalidad.SENCILLOS);
		Torneo incompleto = torneoTenis(club, "Relampago Tenis (3 inscritos)", 4, domingo, hoy.minusDays(1), tenis,
				Modalidad.SENCILLOS);
		for (int numero = 4; numero <= 6; numero++) {
			club.inscribirEnTorneo(listo, new InscripcionTorneoIndividual(jugadores[numero], null));
			club.inscribirEnTorneo(incompleto, new InscripcionTorneoIndividual(jugadores[numero], null));
		}
		club.inscribirEnTorneo(listo, new InscripcionTorneoIndividual(jugadores[1], null));

		Torneo enCurso = torneoTenis(club, "Copa Tenis Otoño", 8, hoy.minusDays(2), hoy.minusDays(9), tenis,
				Modalidad.SENCILLOS);
		club.inscribirEnTorneo(enCurso, new InscripcionTorneoIndividual(ana, null));
		for (int numero = 1; numero <= 6; numero++) {
			club.inscribirEnTorneo(enCurso, new InscripcionTorneoIndividual(jugadores[numero], null));
		}
		club.inscribirEnTorneo(enCurso, new InscripcionTorneoIndividual(
				(JugadorTorneo) club.iniciarSesion("valentina", "clave-valentina"), null));
		club.iniciarTorneo(enCurso);
		Encuentro primero = enCurso.getEncuentros().get(0);
		club.registrarGanadorTorneo(enCurso, primero, primero.getParticipanteA());

		Torneo recreativo = torneoTenis(club, "Copa Tenis Invierno", 2, hoy.minusDays(30), hoy.minusDays(37), tenis,
				Modalidad.SENCILLOS);
		club.inscribirEnTorneo(recreativo, new InscripcionTorneoIndividual(ana, null));
		club.inscribirEnTorneo(recreativo, new InscripcionTorneoIndividual(jugadores[2], null));
		jugarHastaElFinal(club, recreativo);
		Torneo competitivo = new TorneoIndividual("Copa Tenis Competitiva", 4, hoy.minusDays(20), hoy.minusDays(27),
				new PremiacionCompetitiva(30000), tenis, NivelJugador.INTERMEDIO, Modalidad.SENCILLOS);
		club.agregarTorneo(competitivo);
		for (int numero = 3; numero <= 6; numero++) {
			club.inscribirEnTorneo(competitivo, new InscripcionTorneoIndividual(jugadores[numero], null));
		}
		jugarHastaElFinal(club, competitivo);

		club.agregarTorneo(new TorneoConjunto("Liga Baloncesto Mayores", 4, domingo, domingo.minusDays(7),
				new PremiacionRecreativa(), club.obtenerDeporte("Baloncesto"), Categoria.MAYORES));

		Socio retirado = club.crearSocio(30, "Socio Retirado", "retirado", "clave-retirado");
		club.darDeBajaSocio(retirado);
	}

	private static Torneo torneoTenis(ClubSeneca club, String nombre, int cupos, LocalDate inicio, LocalDate limite,
			Tenis tenis, Modalidad modalidad) throws ReglaNegocioException {
		Torneo torneo = new TorneoIndividual(nombre, cupos, inicio, limite, new PremiacionRecreativa(), tenis,
				NivelJugador.INTERMEDIO, modalidad);
		club.agregarTorneo(torneo);
		return torneo;
	}

	private static void jugarHastaElFinal(ClubSeneca club, Torneo torneo) throws ReglaNegocioException {
		club.iniciarTorneo(torneo);
		while (torneo.getEstado() == EstadoTorneo.EN_CURSO) {
			for (Encuentro encuentro : new java.util.ArrayList<>(torneo.getEncuentros())) {
				if (encuentro.getRonda() == torneo.getRondaActual() && !encuentro.tieneGanador()
						&& torneo.getEstado() == EstadoTorneo.EN_CURSO) {
					club.registrarGanadorTorneo(torneo, encuentro, encuentro.getParticipanteA());
				}
			}
		}
	}

	private static Turno turno(int horaInicio, int horaFin) {
		return new Turno("Lunes", LocalTime.of(horaInicio, 0), LocalTime.of(horaFin, 0));
	}
}