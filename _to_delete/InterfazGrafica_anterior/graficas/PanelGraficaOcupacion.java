package InterfazGrafica.graficas;

import java.awt.Color;
import java.util.Map;

import javax.swing.JComboBox;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import NucleoSistema.ClubSeneca;
import NucleoSistema.GeneradorReportes;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.Torneo;
import TorneosInternos.TorneoConjunto;
import TorneosInternos.TorneoIndividual;

@SuppressWarnings("serial")
public class PanelGraficaOcupacion extends PanelGrafica {

	private static final String[] ESTADOS = { "Todos los estados", "Inscripciones abiertas", "En curso", "Finalizados" };
	private static final String[] TIPOS = { "Todos los tipos", "Individuales", "De conjunto" };

	private final JComboBox<String> comboEstado;
	private final JComboBox<String> comboTipo;

	public PanelGraficaOcupacion(ClubSeneca club) {
		super(club);
		comboEstado = new JComboBox<>(ESTADOS);
		comboTipo = new JComboBox<>(TIPOS);
		agregarFiltro("Estado:", comboEstado);
		agregarFiltro("Tipo:", comboTipo);
	}

	@Override
	public String getTitulo() {
		return "Gráfica: ocupación de los torneos internos";
	}

	@Override
	protected void cargarFiltros() {
	}

	private boolean pasaFiltros(Torneo torneo) {
		EstadoTorneo[] estados = { null, EstadoTorneo.INSCRIPCIONES_ABIERTAS, EstadoTorneo.EN_CURSO,
				EstadoTorneo.FINALIZADO };
		EstadoTorneo estado = estados[comboEstado.getSelectedIndex()];
		if (estado != null && torneo.getEstado() != estado) {
			return false;
		}
		int tipo = comboTipo.getSelectedIndex();
		if (tipo == 1 && !(torneo instanceof TorneoIndividual)) {
			return false;
		}
		if (tipo == 2 && !(torneo instanceof TorneoConjunto)) {
			return false;
		}
		return true;
	}

	@Override
	protected JFreeChart crearGrafica() {
		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		for (Torneo torneo : club.getTorneos()) {
			if (pasaFiltros(torneo)) {
				Map<String, Integer> ocupacion = club.generarOcupacionTorneo(torneo);
				for (Map.Entry<String, Integer> parte : ocupacion.entrySet()) {
					datos.addValue(parte.getValue(), parte.getKey(), torneo.getNombre());
				}
			}
		}
		JFreeChart grafica = ChartFactory.createStackedBarChart("Ocupación de cupos por torneo", "Torneo", "Cupos",
				datos, PlotOrientation.HORIZONTAL, true, true, false);
		aplicarEstiloBarras(grafica);
		BarRenderer renderer = (BarRenderer) grafica.getCategoryPlot().getRenderer();
		pintarSerie(renderer, datos, GeneradorReportes.CUPOS_NORMALES, new Color(43, 108, 176));
		pintarSerie(renderer, datos, GeneradorReportes.CUPOS_PREFERENCIALES, new Color(214, 158, 46));
		pintarSerie(renderer, datos, GeneradorReportes.CUPOS_LIBRES, new Color(200, 200, 200));
		return grafica;
	}

	private void pintarSerie(BarRenderer renderer, DefaultCategoryDataset datos, String serie, Color color) {
		int indice = datos.getRowIndex(serie);
		if (indice >= 0) {
			renderer.setSeriesPaint(indice, color);
		}
	}
}
