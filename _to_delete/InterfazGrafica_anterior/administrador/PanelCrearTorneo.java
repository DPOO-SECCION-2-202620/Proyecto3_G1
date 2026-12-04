package InterfazGrafica.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import Consola.FormatoTorneo;
import DeportesConjunto_Competencias.Categoria;
import DeportesConjunto_Competencias.DeporteConjunto;
import DeportesIndividuales.DisciplinaIndividual;
import DeportesIndividuales.Modalidad;
import DeportesIndividuales.NivelJugador;
import InterfazGrafica.principal.PanelOpcion;
import NucleoSistema.ClubSeneca;
import TorneosInternos.Premiacion;
import TorneosInternos.PremiacionCompetitiva;
import TorneosInternos.PremiacionRecreativa;
import TorneosInternos.Torneo;
import TorneosInternos.TorneoConjunto;
import TorneosInternos.TorneoIndividual;

@SuppressWarnings("serial")
public class PanelCrearTorneo extends PanelOpcion implements ActionListener {

	private static final String TIPO = "tipo";
	private static final String CLASE = "clase";
	private static final String CREAR = "crear";

	private static final String[] DEPORTES_CONJUNTO = { "Futbol", "Baloncesto", "Voleibol" };

	private final JTextField campoNombre;
	private final JComboBox<String> comboTipo;
	private final JComboBox<String> comboDeporte;
	private final JComboBox<Categoria> comboCategoria;
	private final JComboBox<String> comboDisciplina;
	private final JComboBox<NivelJugador> comboNivel;
	private final JComboBox<Modalidad> comboModalidad;
	private final JSpinner campoCupos;
	private final JComboBox<String> comboClase;
	private final JSpinner campoTarifa;
	private final JTextField campoInicio;
	private final JTextField campoLimite;

	public PanelCrearTorneo(ClubSeneca club) {
		super(club);
		campoNombre = new JTextField(22);
		comboTipo = new JComboBox<>(new String[] { "De conjunto", "Individual" });
		comboDeporte = new JComboBox<>(DEPORTES_CONJUNTO);
		comboCategoria = new JComboBox<>(Categoria.values());
		comboDisciplina = new JComboBox<>();
		comboNivel = new JComboBox<>(NivelJugador.values());
		comboModalidad = new JComboBox<>(Modalidad.values());
		campoCupos = new JSpinner(new SpinnerNumberModel(8, Torneo.CUPOS_MINIMOS, Torneo.CUPOS_MAXIMOS, 1));
		comboClase = new JComboBox<>(new String[] { "Recreativo", "Competitivo" });
		campoTarifa = new JSpinner(new SpinnerNumberModel(50000.0, 1.0, 10000000.0, 1000.0));
		campoInicio = new JTextField(10);
		campoLimite = new JTextField(10);

		JPanel formulario = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(4, 4, 4, 4);
		c.anchor = GridBagConstraints.WEST;
		int fila = 0;
		fila = agregarFila(formulario, c, fila, "Nombre del torneo", campoNombre);
		fila = agregarFila(formulario, c, fila, "Tipo de deporte", comboTipo);
		fila = agregarFila(formulario, c, fila, "Deporte de conjunto", comboDeporte);
		fila = agregarFila(formulario, c, fila, "Categoría", comboCategoria);
		fila = agregarFila(formulario, c, fila, "Disciplina individual", comboDisciplina);
		fila = agregarFila(formulario, c, fila, "Nivel", comboNivel);
		fila = agregarFila(formulario, c, fila, "Modalidad", comboModalidad);
		fila = agregarFila(formulario, c, fila, "Número de cupos", campoCupos);
		fila = agregarFila(formulario, c, fila, "Clase de torneo", comboClase);
		fila = agregarFila(formulario, c, fila, "Tarifa por jugador (COP)", campoTarifa);
		fila = agregarFila(formulario, c, fila, "Fecha de inicio (AAAA-MM-DD)", campoInicio);
		agregarFila(formulario, c, fila, "Límite cupos preferenciales (AAAA-MM-DD)", campoLimite);

		comboTipo.setActionCommand(TIPO);
		comboTipo.addActionListener(this);
		comboClase.setActionCommand(CLASE);
		comboClase.addActionListener(this);

		JButton botonCrear = new JButton("Crear torneo");
		botonCrear.setActionCommand(CREAR);
		botonCrear.addActionListener(this);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonCrear);

		JPanel arriba = new JPanel(new BorderLayout());
		arriba.add(formulario, BorderLayout.WEST);
		cuerpo.add(arriba, BorderLayout.NORTH);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	private int agregarFila(JPanel formulario, GridBagConstraints c, int fila, String etiqueta,
			java.awt.Component campo) {
		c.gridx = 0;
		c.gridy = fila;
		formulario.add(new JLabel(etiqueta), c);
		c.gridx = 1;
		formulario.add(campo, c);
		return fila + 1;
	}

	@Override
	public String getTitulo() {
		return "Crear un torneo";
	}

	@Override
	public void refrescar() {
		comboDisciplina.removeAllItems();
		for (DisciplinaIndividual disciplina : club.getDisciplinas()) {
			comboDisciplina.addItem(disciplina.getNombre());
		}
		LocalDate hoy = LocalDate.now();
		if (campoInicio.getText().isBlank()) {
			campoInicio.setText(hoy.plusDays(14).toString());
			campoLimite.setText(hoy.plusDays(7).toString());
		}
		actualizarCampos();
	}

	private void actualizarCampos() {
		boolean conjunto = comboTipo.getSelectedIndex() == 0;
		comboDeporte.setEnabled(conjunto);
		comboCategoria.setEnabled(conjunto);
		comboDisciplina.setEnabled(!conjunto);
		comboNivel.setEnabled(!conjunto);
		comboModalidad.setEnabled(!conjunto);
		campoTarifa.setEnabled(comboClase.getSelectedIndex() == 1);
	}

	private void crear() {
		String nombre = campoNombre.getText().trim();
		if (nombre.isEmpty()) {
			mostrarError("Escriba el nombre del torneo.");
			return;
		}
		boolean conjunto = comboTipo.getSelectedIndex() == 0;
		if (!conjunto && comboDisciplina.getSelectedIndex() < 0) {
			mostrarError("No hay disciplinas individuales registradas en el club.");
			return;
		}
		LocalDate hoy = LocalDate.now();
		LocalDate inicio = leerFecha(campoInicio.getText(), "La fecha de inicio", hoy.plusDays(1), hoy.plusYears(2));
		if (inicio == null) {
			return;
		}
		LocalDate limite = leerFecha(campoLimite.getText(), "La fecha límite", hoy, inicio);
		if (limite == null) {
			return;
		}
		int cupos = (Integer) campoCupos.getValue();
		boolean competitivo = comboClase.getSelectedIndex() == 1;
		ejecutar(() -> {
			Premiacion premiacion;
			if (competitivo) {
				premiacion = new PremiacionCompetitiva((Double) campoTarifa.getValue());
			} else {
				premiacion = new PremiacionRecreativa();
			}
			Torneo torneo;
			if (conjunto) {
				DeporteConjunto deporte = club.obtenerDeporte((String) comboDeporte.getSelectedItem());
				Categoria categoria = (Categoria) comboCategoria.getSelectedItem();
				torneo = new TorneoConjunto(nombre, cupos, inicio, limite, premiacion, deporte, categoria);
			} else {
				DisciplinaIndividual disciplina = club.getDisciplinas().get(comboDisciplina.getSelectedIndex());
				NivelJugador nivel = (NivelJugador) comboNivel.getSelectedItem();
				Modalidad modalidad = (Modalidad) comboModalidad.getSelectedItem();
				torneo = new TorneoIndividual(nombre, cupos, inicio, limite, premiacion, disciplina, nivel,
						modalidad);
			}
			club.agregarTorneo(torneo);
			mostrarMensaje("Torneo creado: " + FormatoTorneo.linea(torneo) + "\nCupos preferenciales reservados: "
					+ torneo.getCuposPreferenciales()
					+ "\nPara iniciarlo se necesitan exactamente 2, 4, 8, 16 o 32 inscritos.");
			campoNombre.setText("");
		});
	}

	private LocalDate leerFecha(String texto, String nombreCampo, LocalDate minima, LocalDate maxima) {
		try {
			LocalDate fecha = LocalDate.parse(texto.trim());
			if (fecha.isBefore(minima) || fecha.isAfter(maxima)) {
				mostrarError(nombreCampo + " debe estar entre " + minima + " y " + maxima + ".");
				return null;
			}
			return fecha;
		} catch (DateTimeParseException excepcion) {
			mostrarError(nombreCampo + " tiene un formato inválido. Use AAAA-MM-DD, por ejemplo 2026-12-20.");
			return null;
		}
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(TIPO)) {
			actualizarCampos();
		} else if (comando.equals(CLASE)) {
			actualizarCampos();
		} else if (comando.equals(CREAR)) {
			crear();
		}
	}
}
