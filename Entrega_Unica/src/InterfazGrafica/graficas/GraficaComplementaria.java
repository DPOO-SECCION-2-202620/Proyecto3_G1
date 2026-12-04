package InterfazGrafica.graficas;

import java.awt.Color;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.Dataset;

import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;
import NucleoSistema.GeneradorReportes;
import TorneosInternos.Torneo;

// Gráfica complementaria: qué tan llenos están los torneos internos (cupos normales, preferenciales y libres).
public class GraficaComplementaria extends GraficaBase {

	public GraficaComplementaria(ClubSeneca club) {
		super(club);
	}

	@Override
	public String getNombre() {
		return "Ocupación de torneos";
	}

	public double calcularOcupacion(Torneo torneo) {
		if (torneo.getCupos() == 0) {
			return 0;
		}
		return 100.0 * torneo.getInscripciones().size() / torneo.getCupos();
	}

	@Override
	protected Dataset construirDataset(FiltroGrafica filtro) {
		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		for (Torneo torneo : club.getTorneos()) {
			if (filtro.getEstadoTorneo() != null && torneo.getEstado() != filtro.getEstadoTorneo()) {
				continue;
			}
			String nombre = torneo.getNombre() + " (" + Math.round(calcularOcupacion(torneo)) + "%)";
			for (Map.Entry<String, Integer> parte : club.generarOcupacionTorneo(torneo).entrySet()) {
				datos.addValue(parte.getValue(), parte.getKey(), nombre);
			}
		}
		return datos;
	}

	@Override
	public JFreeChart crearGrafica(FiltroGrafica filtro) {
		DefaultCategoryDataset datos = (DefaultCategoryDataset) construirDataset(filtro);
		JFreeChart grafica = ChartFactory.createStackedBarChart("Ocupación de cupos por torneo", "Torneo", "Cupos",
				datos, PlotOrientation.HORIZONTAL, true, true, false);
		aplicarEstiloBarras(grafica);
		BarRenderer renderer = (BarRenderer) grafica.getCategoryPlot().getRenderer();
		pintarSerie(renderer, datos, GeneradorReportes.CUPOS_NORMALES, Tema.GRAFICA_SERIE_1);
		pintarSerie(renderer, datos, GeneradorReportes.CUPOS_PREFERENCIALES, Tema.GRAFICA_SERIE_2);
		pintarSerie(renderer, datos, GeneradorReportes.CUPOS_LIBRES, Tema.GRAFICA_LIBRES);
		return grafica;
	}

	private void pintarSerie(BarRenderer renderer, DefaultCategoryDataset datos, String serie, Color color) {
		int indice = datos.getRowIndex(serie);
		if (indice >= 0) {
			renderer.setSeriesPaint(indice, color);
		}
	}
}
