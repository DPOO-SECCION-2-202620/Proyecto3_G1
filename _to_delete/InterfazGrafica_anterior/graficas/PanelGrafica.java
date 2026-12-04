package InterfazGrafica.graficas;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;

import DeportesIndividuales.RankingJugadorDisciplina;
import InterfazGrafica.principal.PanelOpcion;
import NucleoSistema.ClubSeneca;
import NucleoSistema.TipoCompetencia;
import Usuarios.Socio;

@SuppressWarnings("serial")
public abstract class PanelGrafica extends PanelOpcion implements ActionListener {

	protected static final String FILTRO = "filtro";

	protected static final String[] NOMBRES_COMPETENCIA = { "Todas las competencias", "Torneos internos", "ASCUN",
			"Torneo de los Cerros" };

	private final JPanel panelFiltros;
	private final ChartPanel panelGrafica;
	private boolean cargandoFiltros;

	protected PanelGrafica(ClubSeneca club) {
		super(club);
		panelFiltros = new JPanel(new GridLayout(0, 3, 4, 0));
		panelGrafica = new ChartPanel(null);
		panelGrafica.setMouseWheelEnabled(true);
		cuerpo.add(panelFiltros, BorderLayout.NORTH);
		cuerpo.add(panelGrafica, BorderLayout.CENTER);
	}

	protected abstract void cargarFiltros();

	protected abstract JFreeChart crearGrafica();

	@Override
	public void refrescar() {
		cargandoFiltros = true;
		cargarFiltros();
		cargandoFiltros = false;
		actualizarGrafica();
	}

	protected void actualizarGrafica() {
		JFreeChart grafica = crearGrafica();
		if (grafica != null) {
			grafica.getPlot().setNoDataMessage("No hay datos para los filtros elegidos.");
		}
		panelGrafica.setChart(grafica);
	}

	protected void agregarFiltro(String etiqueta, JComboBox<?> combo) {
		combo.setActionCommand(FILTRO);
		combo.addActionListener(this);
		JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filtro.add(new JLabel(etiqueta));
		filtro.add(combo);
		panelFiltros.add(filtro);
	}

	protected void reemplazarOpciones(JComboBox<String> combo, List<String> opciones) {
		Object anterior = combo.getSelectedItem();
		combo.removeAllItems();
		for (String opcion : opciones) {
			combo.addItem(opcion);
		}
		if (anterior != null && opciones.contains(anterior.toString())) {
			combo.setSelectedItem(anterior);
		}
	}

	protected TipoCompetencia tipoCompetencia(JComboBox<String> combo) {
		int indice = combo.getSelectedIndex();
		if (indice < 0) {
			return TipoCompetencia.TODAS;
		}
		return TipoCompetencia.values()[indice];
	}

	protected List<Socio> jugadoresIndividuales(String nombreDisciplina) {
		List<Socio> jugadores = new ArrayList<>();
		for (RankingJugadorDisciplina ranking : club.generarReporteDeportivo()) {
			boolean esDeLaDisciplina = nombreDisciplina == null
					|| ranking.getDisciplina().getNombre().equals(nombreDisciplina);
			if (esDeLaDisciplina && !jugadores.contains(ranking.getJugador())) {
				jugadores.add(ranking.getJugador());
			}
		}
		return jugadores;
	}

	protected static void aplicarEstiloBarras(JFreeChart grafica) {
		CategoryPlot plot = grafica.getCategoryPlot();
		plot.setBackgroundPaint(Color.WHITE);
		plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
		((NumberAxis) plot.getRangeAxis()).setStandardTickUnits(NumberAxis.createIntegerTickUnits());
		BarRenderer renderer = (BarRenderer) plot.getRenderer();
		renderer.setBarPainter(new StandardBarPainter());
		renderer.setShadowVisible(false);
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(FILTRO) && !cargandoFiltros) {
			cargandoFiltros = true;
			alCambiarFiltro();
			cargandoFiltros = false;
			actualizarGrafica();
		}
	}

	protected void alCambiarFiltro() {
	}
}
