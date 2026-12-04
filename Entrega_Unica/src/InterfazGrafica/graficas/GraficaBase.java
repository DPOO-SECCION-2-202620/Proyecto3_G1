package InterfazGrafica.graficas;


import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.general.Dataset;

import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;

// Base de las cuatro gráficas: cada una arma sus datos desde el club y construye su JFreeChart.
public abstract class GraficaBase {

	protected static final String SIN_DATOS = "No hay datos para los filtros elegidos.";

	protected final ClubSeneca club;

	protected GraficaBase(ClubSeneca club) {
		this.club = club;
	}

	public abstract String getNombre();

	public abstract JFreeChart crearGrafica(FiltroGrafica filtro);

	protected abstract Dataset construirDataset(FiltroGrafica filtro);

	protected static void aplicarEstiloBarras(JFreeChart grafica) {
		CategoryPlot plot = grafica.getCategoryPlot();
		plot.setBackgroundPaint(Tema.FONDO_TARJETA);
		plot.setOutlineVisible(false);
		plot.setRangeGridlinePaint(Tema.LINEA);
		plot.setNoDataMessage(SIN_DATOS);
		((NumberAxis) plot.getRangeAxis()).setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		BarRenderer renderer = (BarRenderer) plot.getRenderer();
		renderer.setBarPainter(new StandardBarPainter());
		renderer.setShadowVisible(false);
		renderer.setDrawBarOutline(true);
		renderer.setDefaultOutlinePaint(Tema.AZUL);
		renderer.setSeriesPaint(0, Tema.GRAFICA_SERIE_1);
		renderer.setSeriesPaint(1, Tema.GRAFICA_SERIE_2);
		renderer.setSeriesPaint(2, Tema.GRAFICA_SERIE_3);
	}
}
