package InterfazGrafica.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import DeportesIndividuales.DisciplinaIndividual;
import DeportesIndividuales.NivelJugador;
import InterfazGrafica.principal.PanelBase;
import NucleoSistema.ClubSeneca;
import Usuarios.ParticipanteExterno;

@SuppressWarnings("serial")
public class PanelRegistrarExterno extends PanelBase implements ActionListener {

	private static final String REGISTRAR = "registrar";

	private final JComboBox<String> comboTipo;
	private final JTextField campoNombre;
	private final JSpinner campoEdad;
	private final JTextField campoLogin;
	private final JPasswordField campoContrasena;
	private final JPanel panelDisciplinas;
	private final List<DisciplinaIndividual> disciplinas;
	private final List<JCheckBox> casillas;
	private final List<JComboBox<NivelJugador>> niveles;

	public PanelRegistrarExterno(ClubSeneca club) {
		super(club);
		comboTipo = new JComboBox<>(new String[] { "Estudiante de la universidad", "Persona externa" });
		campoNombre = new JTextField(22);
		campoEdad = new JSpinner(new SpinnerNumberModel(20, ParticipanteExterno.EDAD_MINIMA,
				ParticipanteExterno.EDAD_MAXIMA, 1));
		campoLogin = new JTextField(15);
		campoContrasena = new JPasswordField(15);
		panelDisciplinas = new JPanel(new GridLayout(0, 2, 6, 6));
		disciplinas = new ArrayList<>();
		casillas = new ArrayList<>();
		niveles = new ArrayList<>();

		JPanel formulario = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(4, 4, 4, 4);
		c.anchor = GridBagConstraints.WEST;
		agregarFila(formulario, c, 0, "Tipo", comboTipo);
		agregarFila(formulario, c, 1, "Nombre completo", campoNombre);
		agregarFila(formulario, c, 2, "Edad", campoEdad);
		agregarFila(formulario, c, 3, "Usuario (login)", campoLogin);
		agregarFila(formulario, c, 4, "Contraseña", campoContrasena);

		JScrollPane desplazamiento = new JScrollPane(panelDisciplinas);
		desplazamiento.setBorder(BorderFactory.createTitledBorder("Nivel por disciplina (al menos una)"));

		JButton botonRegistrar = new JButton("Registrar");
		botonRegistrar.setActionCommand(REGISTRAR);
		botonRegistrar.addActionListener(this);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonRegistrar);

		cuerpo.add(formulario, BorderLayout.NORTH);
		cuerpo.add(desplazamiento, BorderLayout.CENTER);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	private void agregarFila(JPanel formulario, GridBagConstraints c, int fila, String etiqueta,
			java.awt.Component campo) {
		c.gridx = 0;
		c.gridy = fila;
		formulario.add(new JLabel(etiqueta), c);
		c.gridx = 1;
		formulario.add(campo, c);
	}

	@Override
	public String getTitulo() {
		return "Registrar participante externo";
	}

	@Override
	public String getDescripcion() {
		return "Estudiantes y personas externas para los torneos individuales.";
	}

	@Override
	public String getIcono() {
		return "agregar_usuario";
	}

	@Override
	public void actualizar() {
		panelDisciplinas.removeAll();
		disciplinas.clear();
		casillas.clear();
		niveles.clear();
		for (DisciplinaIndividual disciplina : club.getDisciplinas()) {
			JCheckBox casilla = new JCheckBox(disciplina.getNombre());
			JComboBox<NivelJugador> nivel = new JComboBox<>(NivelJugador.values());
			disciplinas.add(disciplina);
			casillas.add(casilla);
			niveles.add(nivel);
			panelDisciplinas.add(casilla);
			panelDisciplinas.add(nivel);
		}
		if (disciplinas.isEmpty()) {
			panelDisciplinas.add(new JLabel("No hay disciplinas individuales registradas en el club."));
		}
		panelDisciplinas.revalidate();
		panelDisciplinas.repaint();
	}

	private void registrar() {
		String nombre = campoNombre.getText().trim();
		String login = campoLogin.getText().trim();
		String contrasena = new String(campoContrasena.getPassword());
		if (nombre.isEmpty() || login.isEmpty() || contrasena.isEmpty()) {
			mostrarError("El nombre, el usuario y la contraseña no pueden estar vacíos.");
			return;
		}
		if (club.existeLogin(login)) {
			mostrarError("El login " + login + " ya se encuentra ocupado por otro usuario.");
			return;
		}
		Map<DisciplinaIndividual, NivelJugador> nivelesElegidos = new LinkedHashMap<>();
		for (int i = 0; i < disciplinas.size(); i++) {
			if (casillas.get(i).isSelected()) {
				nivelesElegidos.put(disciplinas.get(i), (NivelJugador) niveles.get(i).getSelectedItem());
			}
		}
		if (nivelesElegidos.isEmpty()) {
			mostrarError("Marque al menos una disciplina con su nivel.");
			return;
		}
		boolean estudiante = comboTipo.getSelectedIndex() == 0;
		int edad = (Integer) campoEdad.getValue();
		ejecutar(() -> {
			ParticipanteExterno participante = club.registrarParticipanteExterno(edad, nombre, login, contrasena,
					estudiante, nivelesElegidos);
			mostrarMensaje("Registro exitoso (" + (participante.esEstudiante() ? "estudiante" : "persona externa")
					+ "): " + participante.getNombre() + " (usuario " + participante.getLogin()
					+ "). Ya puede iniciar sesión.");
			limpiar();
		});
	}

	private void limpiar() {
		campoNombre.setText("");
		campoLogin.setText("");
		campoContrasena.setText("");
		campoEdad.setValue(20);
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(REGISTRAR)) {
			registrar();
		}
	}
}
