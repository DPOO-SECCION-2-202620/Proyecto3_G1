package InterfazGrafica.graficas;

import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.Dataset;
import org.jfree.data.general.DefaultPieDataset;

import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;
import NucleoSistema.ResultadoPartido;

// Victorias, derrotas y empates de un equipo (partidos internos y externos) o de un jugador (partidos de práctica).
public class GraficaPastel extends GraficaBase {

	public GraficaPastel(ClubSeneca club) {
		super(club);
	}

	@Override
	public String getNombre() {
		return "Victorias, derrotas y empates";
	}

	public Map<ResultadoPartido, Integer> contarResultados(FiltroGrafica filtro) {
		if (filtro.isPorEquipo()) {
			return club.generarResultadosEquipo(filtro.getEquipo(), filtro.getCompetencia());
		}
		return club.generarResultadosJugador(filtro.getSocio(), filtro.getDisciplina());
	}

	@Override
	protected Dataset construirDataset(FiltroGrafica filtro) {
		Map<ResultadoPartido, Integer> resultados = contarResultados(filtro);
		DefaultPieDataset<String> datos = new DefaultPieDataset<>();
		agregarSiHay(datos, "Victorias", resultados.get(ResultadoPartido.VICTORIA));
		agregarSiHay(datos, "Derrotas", resultados.get(ResultadoPartido.DERROTA));
		agregarSiHay(datos, "Empates", resultados.get(ResultadoPartido.EMPATE));
		return datos;
	}

	@Override
	@SuppressWarnings("unchecked")
	public JFreeChart crearGrafica(FiltroGrafica filtro) {
		String titulo;
		if (filtro.isPorEquipo()) {
			titulo = filtro.getEquipo() == null ? "Resultados" : "Resultados de " + filtro.getEquipo().getNombre();
		} else {
			titulo = filtro.getSocio() == null ? "Resultados" : "Resultados de " + filtro.getSocio().getNombre()
					+ " en partidos de práctica";
		}
		DefaultPieDataset<String> datos = (DefaultPieDataset<String>) construirDataset(filtro);
		JFreeChart grafica = ChartFactory.createPieChart(titulo, datos, true, true, false);
		PiePlot<String> plot = (PiePlot<String>) grafica.getPlot();
		plot.setBackgroundPaint(Tema.FONDO_TARJETA);
		plot.setOutlineVisible(false);
		plot.setSectionOutlinesVisible(true);
		plot.setDefaultSectionOutlinePaint(Tema.AZUL);
		plot.setNoDataMessage(SIN_DATOS);
		plot.setSectionPaint("Victorias", Tema.GRAFICA_VICTORIAS);
		plot.setSectionPaint("Derrotas", Tema.GRAFICA_DERROTAS);
		plot.setSectionPaint("Empates", Tema.GRAFICA_EMPATES);
		plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
		return grafica;
	}

	private void agregarSiHay(DefaultPieDataset<String> datos, String nombre, int cantidad) {
		if (cantidad > 0) {
			datos.setValue(nombre, cantidad);
		}
	}
}
