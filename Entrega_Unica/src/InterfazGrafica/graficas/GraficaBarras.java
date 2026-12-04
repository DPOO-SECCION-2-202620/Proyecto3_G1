package InterfazGrafica.graficas;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.Dataset;

import NucleoSistema.ClubSeneca;
import Tienda_Cafeteria_Inventario.Rubro;
import Usuarios.Socio;

// Barras con dos modos: una estadística por jugador de un equipo, o los ingresos sin impuestos por rubro en 5 días.
public class GraficaBarras extends GraficaBase {

	public static final int DIAS_INGRESOS = 5;
	private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("dd/MM");

	private ModoBarras modo;

	public GraficaBarras(ClubSeneca club) {
		super(club);
		this.modo = ModoBarras.ESTADISTICA_JUGADORES;
	}

	@Override
	public String getNombre() {
		return "Barras";
	}

	public ModoBarras getModo() {
		return modo;
	}

	@Override
	protected Dataset construirDataset(FiltroGrafica filtro) {
		DefaultCategoryDataset datos = new DefaultCategoryDataset();
		if (modo == ModoBarras.INGRESOS_RUBRO) {
			Map<LocalDate, Map<Rubro, Double>> ingresos = club.generarIngresosSinImpuestos(filtro.getDesde(), DIAS_INGRESOS);
			boolean hayDatos = false;
			for (Map.Entry<LocalDate, Map<Rubro, Double>> dia : ingresos.entrySet()) {
				for (Map.Entry<Rubro, Double> rubro : dia.getValue().entrySet()) {
					datos.addValue(Math.round(rubro.getValue()), nombreRubro(rubro.getKey()), dia.getKey().format(FORMATO_DIA));
					if (rubro.getValue() > 0) {
						hayDatos = true;
					}
				}
			}
			if (!hayDatos) {
				datos.clear();
			}
			return datos;
		}
		if (filtro.getEquipo() == null || filtro.getEstadistica() == null) {
			return datos;
		}
		Map<Socio, Integer> totales = club.generarEstadisticaPorJugador(filtro.getEquipo(), filtro.getEstadistica(),
				filtro.getCompetencia());
		boolean hayDatos = false;
		for (Map.Entry<Socio, Integer> total : totales.entrySet()) {
			datos.addValue(total.getValue(), filtro.getEstadistica(), total.getKey().getNombre());
			if (total.getValue() > 0) {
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
		modo = filtro.getModoBarras();
		DefaultCategoryDataset datos = (DefaultCategoryDataset) construirDataset(filtro);
		JFreeChart grafica;
		if (modo == ModoBarras.INGRESOS_RUBRO) {
			grafica = ChartFactory.createBarChart("Ingresos sin impuestos por rubro (" + DIAS_INGRESOS + " días)", "Día",
					"Pesos (COP)", datos, PlotOrientation.VERTICAL, true, true, false);
			aplicarEstiloBarras(grafica);
		} else {
			String estadistica = filtro.getEstadistica() == null ? "Estadística" : filtro.getEstadistica();
			String equipo = filtro.getEquipo() == null ? "" : " de " + filtro.getEquipo().getNombre();
			grafica = ChartFactory.createBarChart(estadistica + " por jugador" + equipo, "Jugador", estadistica, datos,
					PlotOrientation.VERTICAL, false, true, false);
			aplicarEstiloBarras(grafica);
			grafica.getCategoryPlot().getDomainAxis().setCategoryLabelPositions(CategoryLabelPositions.UP_45);
		}
		return grafica;
	}

	private String nombreRubro(Rubro rubro) {
		if (rubro == Rubro.TIENDA) {
			return "Tienda";
		}
		if (rubro == Rubro.CAFETERIA) {
			return "Cafetería";
		}
		return "Mensualidades";
	}
}
