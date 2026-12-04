package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import DeportesIndividuales.DisciplinaIndividual;
import DeportesIndividuales.NivelJugador;
import NucleoSistema.ClubSeneca;
import Usuarios.ParticipanteExterno;

// Un estudiante o una persona externa crea su propia cuenta para jugar torneos individuales.
@SuppressWarnings("serial")
public class PanelRegistro extends PanelBase implements ActionListener {

	private static final String CREAR_CUENTA = "crear-cuenta";
	private static final String VOLVER = "volver";

	private final VentanaLogin ventana;
	private final JTextField txtNombre;
	private final JSpinner txtEdad;
	private final JTextField txtUsuario;
	private final JPasswordField txtPassword;
	private final JComboBox<String> cmbDisciplina;
	private final JComboBox<NivelJugador> cmbNivel;
	private final JCheckBox chkEstudiante;
	private final JButton btnCrearCuenta;

	public PanelRegistro(ClubSeneca club, VentanaLogin ventana) {
		super(club, false);
		this.ventana = ventana;
		txtNombre = new JTextField(18);
		txtEdad = new JSpinner(new SpinnerNumberModel(20, ParticipanteExterno.EDAD_MINIMA,
				ParticipanteExterno.EDAD_MAXIMA, 1));
		txtUsuario = new JTextField(14);
		txtPassword = new JPasswordField(14);
		cmbDisciplina = new JComboBox<>();
		cmbNivel = new JComboBox<>(NivelJugador.values());
		chkEstudiante = new JCheckBox("Soy estudiante de la universidad");
		btnCrearCuenta = new JButton("Crear cuenta");
		JButton btnVolver = Tema.tipoBoton(new JButton("Iniciar sesión"), Tema.BOTON_ENLACE);
		btnCrearCuenta.setActionCommand(CREAR_CUENTA);
		btnCrearCuenta.addActionListener(this);
		btnVolver.setActionCommand(VOLVER);
		btnVolver.addActionListener(this);

		JPanel formulario = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.fill = GridBagConstraints.HORIZONTAL;
		agregarCampo(formulario, c, 0, 0, 2, "Nombre completo", txtNombre);
		agregarCampo(formulario, c, 2, 0, 1, "Edad", txtEdad);
		agregarCampo(formulario, c, 0, 2, 1, "Usuario", txtUsuario);
		agregarCampo(formulario, c, 1, 2, 2, "Contraseña", txtPassword);
		agregarCampo(formulario, c, 0, 4, 1, "Disciplina", cmbDisciplina);
		agregarCampo(formulario, c, 1, 4, 2, "Nivel", cmbNivel);
		c.gridx = 0;
		c.gridy = 6;
		c.gridwidth = 3;
		c.insets = new Insets(0, 0, 14, 0);
		formulario.add(chkEstudiante, c);
		c.gridy = 7;
		formulario.add(btnCrearCuenta, c);
		JPanel volver = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		volver.add(new JLabel("¿Ya tiene cuenta?"));
		volver.add(btnVolver);
		c.gridy = 8;
		formulario.add(volver, c);
		cuerpo.add(formulario, BorderLayout.CENTER);
	}

	private void agregarCampo(JPanel formulario, GridBagConstraints c, int columna, int fila, int ancho, String etiqueta,
			java.awt.Component campo) {
		JLabel texto = new JLabel(etiqueta);
		texto.setFont(Tema.fuente(java.awt.Font.BOLD, Tema.TAMANO_TEXTO));
		c.gridx = columna;
		c.gridy = fila;
		c.gridwidth = ancho;
		c.weightx = ancho;
		c.insets = new Insets(0, columna == 0 ? 0 : 14, 6, 0);
		formulario.add(texto, c);
		c.gridy = fila + 1;
		c.insets = new Insets(0, columna == 0 ? 0 : 14, 16, 0);
		formulario.add(campo, c);
	}

	@Override
	public String getTitulo() {
		return "Registro";
	}

	@Override
	public void actualizar() {
		cmbDisciplina.removeAllItems();
		for (DisciplinaIndividual disciplina : club.getDisciplinas()) {
			cmbDisciplina.addItem(disciplina.getNombre());
		}
	}

	public JButton getBotonPrincipal() {
		return btnCrearCuenta;
	}

	public boolean validarCampos() {
		if (txtNombre.getText().trim().isEmpty() || txtUsuario.getText().trim().isEmpty()
				|| txtPassword.getPassword().length == 0) {
			mostrarError("El nombre, el usuario y la contraseña no pueden estar vacíos.");
			return false;
		}
		if (club.existeLogin(txtUsuario.getText().trim())) {
			mostrarError("El usuario " + txtUsuario.getText().trim() + " ya está ocupado.");
			return false;
		}
		if (cmbDisciplina.getSelectedIndex() < 0) {
			mostrarError("No hay disciplinas individuales registradas en el club.");
			return false;
		}
		return true;
	}

	private void crearCuenta() {
		if (!validarCampos()) {
			return;
		}
		Map<DisciplinaIndividual, NivelJugador> niveles = new LinkedHashMap<>();
		niveles.put(club.getDisciplinas().get(cmbDisciplina.getSelectedIndex()), (NivelJugador) cmbNivel.getSelectedItem());
		String login = txtUsuario.getText().trim();
		ejecutar(() -> {
			club.registrarParticipanteExterno((Integer) txtEdad.getValue(), txtNombre.getText().trim(), login,
					new String(txtPassword.getPassword()), chkEstudiante.isSelected(), niveles);
			txtNombre.setText("");
			txtUsuario.setText("");
			txtPassword.setText("");
			ventana.mostrarPanel(VentanaLogin.LOGIN);
			mostrarMensaje("Cuenta creada para " + login + ". Ya puede iniciar sesión.");
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(CREAR_CUENTA)) {
			crearCuenta();
		} else if (comando.equals(VOLVER)) {
			ventana.mostrarPanel(VentanaLogin.LOGIN);
		}
	}
}
