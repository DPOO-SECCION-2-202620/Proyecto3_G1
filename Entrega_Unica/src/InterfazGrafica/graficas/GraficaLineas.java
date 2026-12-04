package InterfazGrafica.graficas;

import java.awt.BasicStroke;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.Dataset;

import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;

// Asistencia de los jugadores de un equipo a los entrenamientos en las semanas que terminan en la fecha elegida.
public class GraficaLineas extends GraficaBase {

	private static final DateTimeFormatter FORMATO_SEMANA = DateTimeFormatter.ofPattern("dd/MM");

	public GraficaLineas(ClubSeneca club) {
		super(club);
	}

	@Override
	public String getNombre() {
		return "Asistencia a entrenamientos";
	}

	public Map<LocalDate, Integer> agruparPorSemana(FiltroGrafica filtro) {
		LocalDate fin = filtro.getDesde().plusDays(GraficaBarras.DIAS_INGRESOS - 1);
		LocalDate inicio = fin.minusWeeks(filtro.getSemanas() - 1);
		return club.generarAsistenciaSemanal(filtro.getEquipo(), inicio, filtro.getSemanas());
	}

	@Override
	protected Dataset construirDataset(FiltroGrafica filtro) {
		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		Map<LocalDate, Integer> asistencia = agruparPorSemana(filtro);
		boolean hayDatos = false;
		for (Map.Entry<LocalDate, Integer> semana : asistencia.entrySet()) {
			datos.addValue(semana.getValue(), "Asistencias", semana.getKey().format(FORMATO_SEMANA));
			if (semana.getValue() > 0) {
				hayDatos = true;
			}
		}
		if (!hayDatos) {
			datos.clear();
		}
		return datos;
	}

	@Override
	public JFreeChart crearGrafica(FiltroGrafica filtro) {
		DefaultCategoryDataset datos = (DefaultCategoryDataset) construirDataset(filtro);
		String equipo = filtro.getEquipo() == null ? "" : " de " + filtro.getEquipo().getNombre();
		JFreeChart grafica = ChartFactory.createLineChart("Asistencia a entrenamientos" + equipo, "Semana (lunes)",
				"Asistencias", datos, PlotOrientation.VERTICAL, false, true, false);
		CategoryPlot plot = grafica.getCategoryPlot();
		plot.setBackgroundPaint(Tema.FONDO_TARJETA);
		plot.setOutlineVisible(false);
		plot.setRangeGridlinePaint(Tema.LINEA);
		plot.setNoDataMessage(SIN_DATOS);
		((NumberAxis) plot.getRangeAxis()).setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		LineAndShapeRenderer renderer = (LineAndShapeRenderer) plot.getRenderer();
		renderer.setDefaultShapesVisible(true);
		renderer.setSeriesStroke(0, new BasicStroke(3f));
		renderer.setSeriesPaint(0, Tema.GRAFICA_SERIE_1);
		renderer.setUseFillPaint(true);
		renderer.setSeriesFillPaint(0, Tema.GRAFICA_SERIE_2);
		renderer.setDrawOutlines(true);
		renderer.setUseOutlinePaint(true);
		renderer.setSeriesOutlinePaint(0, Tema.GRAFICA_SERIE_1);
		renderer.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-5, -5, 10, 10));
		return grafica;
	}
}
