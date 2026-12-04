package InterfazGrafica.graficas;

import java.awt.BasicStroke;
import java.awt.Color;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import DeportesIndividuales.DisciplinaIndividual;
import NucleoSistema.ClubSeneca;
import Usuarios.Socio;

@SuppressWarnings("serial")
public class PanelGraficaRanking extends PanelGrafica {

	private static final DateTimeFormatter FORMATO_SEMANA = DateTimeFormatter.ofPattern("dd/MM");

	private final JComboBox<String> comboDisciplina;
	private final JComboBox<String> comboJugador;
	private final List<Socio> jugadores;

	public PanelGraficaRanking(ClubSeneca club) {
		super(club);
		jugadores = new ArrayList<>();
		comboDisciplina = new JComboBox<>();
		comboJugador = new JComboBox<>();
		agregarFiltro("Disciplina:", comboDisciplina);
		agregarFiltro("Jugador:", comboJugador);
	}

	@Override
	public String getTitulo() {
		return "Gráfica: evolución del ranking de un jugador";
	}

	@Override
	protected void cargarFiltros() {
		List<String> nombres = new ArrayList<>();
		for (DisciplinaIndividual disciplina : club.getDisciplinas()) {
			nombres.add(disciplina.getNombre());
		}
		reemplazarOpciones(comboDisciplina, nombres);
		alCambiarFiltro();
	}

	@Override
	protected void alCambiarFiltro() {
		jugadores.clear();
		String disciplina = (String) comboDisciplina.getSelectedItem();
		if (disciplina != null) {
			jugadores.addAll(jugadoresIndividuales(disciplina));
		}
		List<String> nombres = new ArrayList<>();
		for (Socio jugador : jugadores) {
			nombres.add(jugador.getNombre());
		}
		reemplazarOpciones(comboJugador, nombres);
	}

	@Override
	protected JFreeChart crearGrafica() {
		int indiceDisciplina = comboDisciplina.getSelectedIndex();
		int indiceJugador = comboJugador.getSelectedIndex();
		if (indiceDisciplina < 0 || indiceJugador < 0) {
			return null;
		}
		DisciplinaIndividual disciplina = club.getDisciplinas().get(indiceDisciplina);
		Socio jugador = jugadores.get(indiceJugador);
		Map<LocalDate, Double> evolucion = club.generarEvolucionRanking(jugador, disciplina);

		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		for (Map.Entry<LocalDate, Double> semana : evolucion.entrySet()) {
			datos.addValue(Math.round(semana.getValue() * 10) / 10.0, "Puntaje ELO",
					semana.getKey().format(FORMATO_SEMANA));
		}
		JFreeChart grafica = ChartFactory.createLineChart(
				"Ranking de " + jugador.getNombre() + " en " + disciplina.getNombre(), "Semana (lunes)", "Puntaje ELO", datos,
				PlotOrientation.VERTICAL, false, true, false);
		CategoryPlot plot = grafica.getCategoryPlot();
		plot.setBackgroundPaint(Color.WHITE);
		plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
		((NumberAxis) plot.getRangeAxis()).setAutoRangeIncludesZero(false);
		LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
		renderer.setDefaultShapesVisible(true);
		renderer.setSeriesStroke(0, new BasicStroke(2.5f));
		renderer.setSeriesPaint(0, new Color(43, 108, 176));
		return grafica;
	}
}
