package InterfazGrafica.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.SpinnerNumberModel;

import org.jfree.chart.ChartPanel;

import DeportesConjunto_Competencias.Equipo;
import DeportesIndividuales.DisciplinaIndividual;
import DeportesIndividuales.RankingJugadorDisciplina;
import InterfazGrafica.graficas.FiltroGrafica;
import InterfazGrafica.graficas.GraficaBarras;
import InterfazGrafica.graficas.GraficaBase;
import InterfazGrafica.graficas.GraficaComplementaria;
import InterfazGrafica.graficas.GraficaLineas;
import InterfazGrafica.graficas.GraficaPastel;
import InterfazGrafica.graficas.ModoBarras;
import InterfazGrafica.principal.PanelBase;
import InterfazGrafica.principal.SelectorFecha;
import NucleoSistema.ClubSeneca;
import NucleoSistema.TipoCompetencia;
import TorneosInternos.EstadoTorneo;
import Usuarios.Socio;

// Una pestaña por gráfica y un solo grupo de filtros que se aplica a todas.
@SuppressWarnings("serial")
public class PanelGraficas extends PanelBase implements ActionListener {

	private static final String APLICAR = "aplicar";
	private static final String EQUIPO = "equipo";
	private static final String DISCIPLINA = "disciplina";
	private static final String[] TIPOS_PASTEL = { "Equipo", "Jugador individual" };
	private static final String[] MODOS_BARRAS = { "Estadística por jugador", "Ingresos por rubro" };
	private static final String[] ESTADOS_TORNEO = { "Todos", "Inscripciones abiertas", "En curso", "Finalizados" };
	private static final String[] COMPETENCIAS = { "Todas", "Internos", "ASCUN", "Torneo Cerros" };

	private final JTabbedPane pestanas;
	private final FiltroGrafica filtro;
	private final List<GraficaBase> graficas;
	private final List<ChartPanel> panelesGrafica;
	private final List<Equipo> equipos;
	private final List<Socio> jugadores;
	private final JComboBox<String> cmbTipoPastel;
	private final JComboBox<String> cmbEquipo;
	private final JComboBox<String> cmbJugador;
	private final JComboBox<String> cmbDisciplina;
	private final JComboBox<String> cmbCompetencia;
	private final JComboBox<String> cmbEstadistica;
	private final JComboBox<String> cmbModoBarras;
	private final JComboBox<String> cmbEstadoTorneo;
	private final SelectorFecha selectorDesde;
	private final JSpinner spnSemanas;
	private final JButton btnAplicar;
	private boolean cargando;

	public PanelGraficas(ClubSeneca club) {
		super(club);
		filtro = new FiltroGrafica();
		equipos = new ArrayList<>();
		jugadores = new ArrayList<>();
		graficas = new ArrayList<>();
		graficas.add(new GraficaPastel(club));
		graficas.add(new GraficaBarras(club));
		graficas.add(new GraficaLineas(club));
		graficas.add(new GraficaComplementaria(club));

		pestanas = new JTabbedPane();
		panelesGrafica = new ArrayList<>();
		for (GraficaBase grafica : graficas) {
			ChartPanel panelGrafica = new ChartPanel(null);
			panelesGrafica.add(panelGrafica);
			pestanas.addTab(grafica.getNombre(), panelGrafica);
		}

		cmbTipoPastel = new JComboBox<>(TIPOS_PASTEL);
		cmbEquipo = new JComboBox<>();
		cmbJugador = new JComboBox<>();
		cmbDisciplina = new JComboBox<>();
		cmbCompetencia = new JComboBox<>(COMPETENCIAS);
		cmbEstadistica = new JComboBox<>();
		cmbModoBarras = new JComboBox<>(MODOS_BARRAS);
		cmbEstadoTorneo = new JComboBox<>(ESTADOS_TORNEO);
		selectorDesde = new SelectorFecha(filtro.getDesde());
		spnSemanas = new JSpinner(new SpinnerNumberModel(filtro.getSemanas(), 1, 26, 1));
		btnAplicar = new JButton("Aplicar filtros");
		cmbEquipo.setActionCommand(EQUIPO);
		cmbEquipo.addActionListener(this);
		cmbDisciplina.setActionCommand(DISCIPLINA);
		cmbDisciplina.addActionListener(this);
		btnAplicar.setActionCommand(APLICAR);
		btnAplicar.addActionListener(this);

		JPanel filtros = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(3, 4, 3, 4);
		c.anchor = GridBagConstraints.WEST;
		c.fill = GridBagConstraints.HORIZONTAL;
		int fila = 0;
		fila = agregarFila(filtros, c, fila, "Pastel: ver", cmbTipoPastel);
		fila = agregarFila(filtros, c, fila, "Equipo", cmbEquipo);
		fila = agregarFila(filtros, c, fila, "Competencia", cmbCompetencia);
		fila = agregarFila(filtros, c, fila, "Disciplina", cmbDisciplina);
		fila = agregarFila(filtros, c, fila, "Jugador", cmbJugador);
		fila = agregarFila(filtros, c, fila, "Barras: modo", cmbModoBarras);
		fila = agregarFila(filtros, c, fila, "Estadística", cmbEstadistica);
		fila = agregarFila(filtros, c, fila, "Semanas (líneas)", spnSemanas);
		fila = agregarFila(filtros, c, fila, "Estado de torneos", cmbEstadoTorneo);
		c.gridx = 0;
		c.gridy = fila;
		c.gridwidth = 2;
		filtros.add(conTitulo(selectorDesde, "Fecha de referencia"), c);
		c.gridy = fila + 1;
		JPanel boton = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		boton.add(btnAplicar);
		filtros.add(boton, c);

		JPanel columnaFiltros = new JPanel(new BorderLayout());
		columnaFiltros.add(conTitulo(filtros, "Filtros"), BorderLayout.NORTH);
		cuerpo.add(columnaFiltros, BorderLayout.WEST);
		cuerpo.add(pestanas, BorderLayout.CENTER);
	}

	private int agregarFila(JPanel panel, GridBagConstraints c, int fila, String etiqueta, java.awt.Component campo) {
		c.gridwidth = 1;
		c.gridx = 0;
		c.gridy = fila;
		panel.add(new JLabel(etiqueta), c);
		c.gridx = 1;
		panel.add(campo, c);
		return fila + 1;
	}

	@Override
	public String getTitulo() {
		return "Gráficas del club";
	}

	@Override
	public String getDescripcion() {
		return "Resultados, desempeño, ingresos y asistencia en gráficas.";
	}

	@Override
	public String getIcono() {
		return "grafica";
	}

	@Override
	public void actualizar() {
		cargando = true;
		int equipoAnterior = cmbEquipo.getSelectedIndex();
		equipos.clear();
		equipos.addAll(club.getEquipos());
		cmbEquipo.removeAllItems();
		for (Equipo equipo : equipos) {
			cmbEquipo.addItem(equipo.getNombre());
		}
		if (equipoAnterior >= 0 && equipoAnterior < equipos.size()) {
			cmbEquipo.setSelectedIndex(equipoAnterior);
		}
		int disciplinaAnterior = cmbDisciplina.getSelectedIndex();
		cmbDisciplina.removeAllItems();
		for (DisciplinaIndividual disciplina : club.getDisciplinas()) {
			cmbDisciplina.addItem(disciplina.getNombre());
		}
		if (disciplinaAnterior >= 0 && disciplinaAnterior < cmbDisciplina.getItemCount()) {
			cmbDisciplina.setSelectedIndex(disciplinaAnterior);
		}
		cargarEstadisticas();
		cargarJugadores();
		cargando = false;
		aplicarFiltros();
	}

	private void cargarEstadisticas() {
		Equipo equipo = equipoElegido();
		Object anterior = cmbEstadistica.getSelectedItem();
		cmbEstadistica.removeAllItems();
		if (equipo == null) {
			return;
		}
		for (String estadistica : club.getEstadisticasDisponibles(equipo)) {
			cmbEstadistica.addItem(estadistica);
		}
		if (anterior != null) {
			cmbEstadistica.setSelectedItem(anterior);
		}
	}

	private void cargarJugadores() {
		DisciplinaIndividual disciplina = disciplinaElegida();
		jugadores.clear();
		cmbJugador.removeAllItems();
		for (RankingJugadorDisciplina ranking : club.generarReporteDeportivo()) {
			if (ranking.getDisciplina() == disciplina && !jugadores.contains(ranking.getJugador())) {
				jugadores.add(ranking.getJugador());
				cmbJugador.addItem(ranking.getJugador().getNombre());
			}
		}
	}

	private Equipo equipoElegido() {
		int indice = cmbEquipo.getSelectedIndex();
		return indice < 0 || indice >= equipos.size() ? null : equipos.get(indice);
	}

	private DisciplinaIndividual disciplinaElegida() {
		int indice = cmbDisciplina.getSelectedIndex();
		return indice < 0 || indice >= club.getDisciplinas().size() ? null : club.getDisciplinas().get(indice);
	}

	private Socio jugadorElegido() {
		int indice = cmbJugador.getSelectedIndex();
		return indice < 0 || indice >= jugadores.size() ? null : jugadores.get(indice);
	}

	public void aplicarFiltros() {
		filtro.setPorEquipo(cmbTipoPastel.getSelectedIndex() == 0);
		filtro.setEquipo(equipoElegido());
		filtro.setDisciplina(disciplinaElegida());
		filtro.setSocio(jugadorElegido());
		filtro.setCompetencia(TipoCompetencia.values()[Math.max(0, cmbCompetencia.getSelectedIndex())]);
		filtro.setEstadistica((String) cmbEstadistica.getSelectedItem());
		filtro.setModoBarras(cmbModoBarras.getSelectedIndex() == 1 ? ModoBarras.INGRESOS_RUBRO
				: ModoBarras.ESTADISTICA_JUGADORES);
		filtro.setDesde(selectorDesde.getFecha());
		filtro.setSemanas((Integer) spnSemanas.getValue());
		int estado = cmbEstadoTorneo.getSelectedIndex();
		filtro.setEstadoTorneo(estado <= 0 ? null : EstadoTorneo.values()[estado - 1]);
		refrescarGraficas();
	}

	public void refrescarGraficas() {
		for (int i = 0; i < graficas.size(); i++) {
			try {
				panelesGrafica.get(i).setChart(graficas.get(i).crearGrafica(filtro));
			} catch (RuntimeException excepcion) {
				panelesGrafica.get(i).setChart(null);
				mostrarError("No se pudo dibujar " + graficas.get(i).getNombre() + ": " + excepcion.getMessage());
			}
		}
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		if (cargando) {
			return;
		}
		String comando = evento.getActionCommand();
		if (comando.equals(EQUIPO)) {
			cargarEstadisticas();
		} else if (comando.equals(DISCIPLINA)) {
			cargarJugadores();
		} else if (comando.equals(APLICAR)) {
			aplicarFiltros();
		}
	}
}
