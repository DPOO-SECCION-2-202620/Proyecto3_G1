package InterfazGrafica.graficas;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import DeportesConjunto_Competencias.Equipo;
import DeportesIndividuales.DisciplinaIndividual;
import NucleoSistema.ClubSeneca;
import NucleoSistema.ResultadoPartido;
import Usuarios.Socio;

@SuppressWarnings("serial")
public class PanelGraficaResultados extends PanelGrafica {

	private static final String EQUIPO = "Equipo";
	private static final String JUGADOR = "Jugador individual";
	private static final String TODAS_DISCIPLINAS = "Todas las disciplinas";

	private final JComboBox<String> comboTipo;
	private final JComboBox<String> comboEquipo;
	private final JComboBox<String> comboCompetencia;
	private final JComboBox<String> comboDisciplina;
	private final JComboBox<String> comboJugador;
	private final List<Equipo> equipos;
	private final List<Socio> jugadores;

	public PanelGraficaResultados(ClubSeneca club) {
		super(club);
		equipos = new ArrayList<>();
		jugadores = new ArrayList<>();
		comboTipo = new JComboBox<>(new String[] { EQUIPO, JUGADOR });
		comboEquipo = new JComboBox<>();
		comboCompetencia = new JComboBox<>(NOMBRES_COMPETENCIA);
		comboDisciplina = new JComboBox<>();
		comboJugador = new JComboBox<>();
		agregarFiltro("Ver:", comboTipo);
		agregarFiltro("Equipo:", comboEquipo);
		agregarFiltro("Competencia:", comboCompetencia);
		agregarFiltro("Disciplina:", comboDisciplina);
		agregarFiltro("Jugador:", comboJugador);
	}

	@Override
	public String getTitulo() {
		return "Gráfica: victorias, derrotas y empates";
	}

	@Override
	protected void cargarFiltros() {
		equipos.clear();
		equipos.addAll(club.getEquipos());
		List<String> nombresEquipos = new ArrayList<>();
		for (Equipo equipo : equipos) {
			nombresEquipos.add(equipo.getNombre());
		}
		reemplazarOpciones(comboEquipo, nombresEquipos);

		List<String> nombresDisciplinas = new ArrayList<>();
		nombresDisciplinas.add(TODAS_DISCIPLINAS);
		for (DisciplinaIndividual disciplina : club.getDisciplinas()) {
			nombresDisciplinas.add(disciplina.getNombre());
		}
		reemplazarOpciones(comboDisciplina, nombresDisciplinas);
		alCambiarFiltro();
	}

	@Override
	protected void alCambiarFiltro() {
		boolean porEquipo = EQUIPO.equals(comboTipo.getSelectedItem());
		comboEquipo.setEnabled(porEquipo);
		comboCompetencia.setEnabled(porEquipo);
		comboDisciplina.setEnabled(!porEquipo);
		comboJugador.setEnabled(!porEquipo);

		jugadores.clear();
		DisciplinaIndividual disciplina = disciplinaElegida();
		if (disciplina == null) {
			jugadores.addAll(jugadoresIndividuales(null));
		} else {
			jugadores.addAll(jugadoresIndividuales(disciplina.getNombre()));
		}
		List<String> nombresJugadores = new ArrayList<>();
		for (Socio jugador : jugadores) {
			nombresJugadores.add(jugador.getNombre());
		}
		reemplazarOpciones(comboJugador, nombresJugadores);
	}

	private DisciplinaIndividual disciplinaElegida() {
		int indice = comboDisciplina.getSelectedIndex();
		if (indice <= 0) {
			return null;
		}
		return club.getDisciplinas().get(indice - 1);
	}

	@Override
	protected JFreeChart crearGrafica() {
		Map<ResultadoPartido, Integer> resultados;
		String titulo;
		if (EQUIPO.equals(comboTipo.getSelectedItem())) {
			int indice = comboEquipo.getSelectedIndex();
			if (indice < 0) {
				return null;
			}
			Equipo equipo = equipos.get(indice);
			resultados = club.generarResultadosEquipo(equipo, tipoCompetencia(comboCompetencia));
			titulo = "Resultados de " + equipo.getNombre() + " (" + comboCompetencia.getSelectedItem() + ")";
		} else {
			int indice = comboJugador.getSelectedIndex();
			if (indice < 0) {
				return null;
			}
			Socio jugador = jugadores.get(indice);
			resultados = club.generarResultadosJugador(jugador, disciplinaElegida());
			titulo = "Resultados de " + jugador.getNombre() + " en partidos de práctica";
		}

		DefaultPieDataset<String> datos = new DefaultPieDataset<>();
		agregarSiHay(datos, "Victorias", resultados.get(ResultadoPartido.VICTORIA));
		agregarSiHay(datos, "Derrotas", resultados.get(ResultadoPartido.DERROTA));
		agregarSiHay(datos, "Empates", resultados.get(ResultadoPartido.EMPATE));

		JFreeChart grafica = ChartFactory.createPieChart(titulo, datos, true, true, false);
		@SuppressWarnings("unchecked")
		PiePlot<String> plot = (PiePlot<String>) grafica.getPlot();
		plot.setBackgroundPaint(Color.WHITE);
		plot.setSectionPaint("Victorias", new Color(46, 139, 87));
		plot.setSectionPaint("Derrotas", new Color(205, 60, 60));
		plot.setSectionPaint("Empates", new Color(150, 150, 150));
		plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
		return grafica;
	}

	private void agregarSiHay(DefaultPieDataset<String> datos, String nombre, int cantidad) {
		if (cantidad > 0) {
			datos.setValue(nombre, cantidad);
		}
	}
}
