package InterfazGrafica.graficas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JComboBox;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import DeportesConjunto_Competencias.Equipo;
import NucleoSistema.ClubSeneca;
import Usuarios.Socio;

@SuppressWarnings("serial")
public class PanelGraficaEstadisticas extends PanelGrafica {

	private final JComboBox<String> comboEquipo;
	private final JComboBox<String> comboEstadistica;
	private final JComboBox<String> comboCompetencia;
	private final List<Equipo> equipos;

	public PanelGraficaEstadisticas(ClubSeneca club) {
		super(club);
		equipos = new ArrayList<>();
		comboEquipo = new JComboBox<>();
		comboEstadistica = new JComboBox<>();
		comboCompetencia = new JComboBox<>(NOMBRES_COMPETENCIA);
		agregarFiltro("Equipo:", comboEquipo);
		agregarFiltro("Estadística:", comboEstadistica);
		agregarFiltro("Competencia:", comboCompetencia);
	}

	@Override
	public String getTitulo() {
		return "Gráfica: estadística por jugador de un equipo";
	}

	@Override
	protected void cargarFiltros() {
		equipos.clear();
		equipos.addAll(club.getEquipos());
		List<String> nombres = new ArrayList<>();
		for (Equipo equipo : equipos) {
			nombres.add(equipo.getNombre() + " (" + equipo.getDeporte().getNombre() + ")");
		}
		reemplazarOpciones(comboEquipo, nombres);
		alCambiarFiltro();
	}

	@Override
	protected void alCambiarFiltro() {
		reemplazarOpciones(comboEstadistica, club.getEstadisticasDisponibles(equipoElegido()));
	}

	private Equipo equipoElegido() {
		int indice = comboEquipo.getSelectedIndex();
		if (indice < 0) {
			return null;
		}
		return equipos.get(indice);
	}

	@Override
	protected JFreeChart crearGrafica() {
		Equipo equipo = equipoElegido();
		String estadistica = (String) comboEstadistica.getSelectedItem();
		if (equipo == null || estadistica == null) {
			return null;
		}
		Map<Socio, Integer> totales = club.generarEstadisticaPorJugador(equipo, estadistica,
				tipoCompetencia(comboCompetencia));
		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		boolean hayDatos = false;
		for (Map.Entry<Socio, Integer> total : totales.entrySet()) {
			datos.addValue(total.getValue(), estadistica, total.getKey().getNombre());
			if (total.getValue() > 0) {
				hayDatos = true;
			}
		}
		if (!hayDatos) {
			datos.clear();
		}
		JFreeChart grafica = ChartFactory.createBarChart(estadistica + " por jugador de " + equipo.getNombre() + " ("
				+ comboCompetencia.getSelectedItem() + ")", "Jugador", estadistica, datos, PlotOrientation.VERTICAL,
				false, true, false);
		aplicarEstiloBarras(grafica);
		grafica.getCategoryPlot().getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
		return grafica;
	}
}
