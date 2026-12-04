package DeportesIndividuales;

import java.time.LocalDate;
import java.util.Map;
import java.util.TreeMap;

import org.json.JSONArray;
import org.json.JSONObject;

import Usuarios.Socio;
import Usuarios.Usuario;

public class RankingJugadorDisciplina {

	private static final double FACTOR_K = 32;
	private double puntajeElo = 1000;
	private Socio jugador;
	private DisciplinaIndividual disciplina;
	private TreeMap<LocalDate, Double> historialPuntajes;
	
	public RankingJugadorDisciplina(Socio jugador, DisciplinaIndividual disciplina) {
		this.jugador = jugador;
		this.disciplina = disciplina;
		this.historialPuntajes = new TreeMap<>();
	}
	

	public double getPuntajeElo() {
		return puntajeElo;
	}

	public Socio getJugador() {
		return jugador;
	}
	
	public DisciplinaIndividual getDisciplina() {
		return disciplina;
	}
	
	public void calcularPuntajeElo(double puntajeRival, boolean gano) {
		double esperado = 1.0 / (1 + Math.pow(10, (puntajeRival - this.puntajeElo) / 400));
		double resultado = gano ? 1 : 0;
		this.puntajeElo += FACTOR_K * (resultado - esperado);
	}
	
	public void setPuntajeElo(double puntajeElo) {
		this.puntajeElo = puntajeElo;
	}

	public void registrarPuntaje(LocalDate fecha) {
		if (fecha != null) {
			historialPuntajes.put(fecha, puntajeElo);
		}
	}

	public Map<LocalDate, Double> getHistorialPuntajes() {
		return new TreeMap<>(historialPuntajes);
	}

	public JSONObject toJSON() {
		JSONObject json = new JSONObject();
	    json.put("puntajeElo", puntajeElo);
	    json.put("jugador", jugador.getLogin());
	    json.put("disciplina", disciplina.getNombre());
	    JSONArray jsonHistorial = new JSONArray();
	    for (Map.Entry<LocalDate, Double> punto : historialPuntajes.entrySet()) {
	    	JSONObject jsonPunto = new JSONObject();
	    	jsonPunto.put("fecha", punto.getKey().toString());
	    	jsonPunto.put("puntaje", punto.getValue());
	    	jsonHistorial.put(jsonPunto);
	    }
	    json.put("historial", jsonHistorial);
		return json;
	}
	
	public static RankingJugadorDisciplina fromJSON(
			JSONObject json,
			Map<String, Usuario> mapaUsuarios,
			Map<String, DisciplinaIndividual> mapaDisciplinas) {

		String login = json.getString("jugador");
		String nombreDisciplina = json.getString("disciplina");

		Usuario usuario = mapaUsuarios.get(login);
		if (!(usuario instanceof Socio)) {
			throw new IllegalArgumentException("El jugador del ranking no es un socio válido: " + login);
		}

		DisciplinaIndividual disciplina = mapaDisciplinas.get(nombreDisciplina);
		if (disciplina == null) {
			throw new IllegalArgumentException("Disciplina desconocida en ranking: " + nombreDisciplina);
		}

		RankingJugadorDisciplina ranking = new RankingJugadorDisciplina((Socio) usuario, disciplina);
		ranking.puntajeElo = json.getDouble("puntajeElo");
		JSONArray jsonHistorial = json.optJSONArray("historial");
		if (jsonHistorial != null) {
			for (int indice = 0; indice < jsonHistorial.length(); indice++) {
				JSONObject jsonPunto = jsonHistorial.getJSONObject(indice);
				ranking.historialPuntajes.put(LocalDate.parse(jsonPunto.getString("fecha")), jsonPunto.getDouble("puntaje"));
			}
		}
		return ranking;
	}
}
