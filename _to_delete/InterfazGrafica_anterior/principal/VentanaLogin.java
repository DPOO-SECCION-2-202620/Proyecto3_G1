package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import InterfazGrafica.administrador.VentanaAdministrador;
import InterfazGrafica.empleado.VentanaEmpleado;
import InterfazGrafica.socio.VentanaSocio;
import NucleoSistema.ClubSeneca;
import Usuarios.Administrador;
import Usuarios.Empleado;
import Usuarios.ParticipanteExterno;
import Usuarios.Socio;
import Usuarios.Usuario;

@SuppressWarnings("serial")
public class VentanaLogin extends JFrame implements ActionListener {

	private static final String INGRESAR = "ingresar";

	private static final int MAX_INTENTOS = 3;

	private final ClubSeneca club;
	private final JTextField campoUsuario;
	private final JPasswordField campoContrasena;
	private final JLabel etiquetaMensaje;
	private int intentosFallidos;

	public VentanaLogin(ClubSeneca club) {
		super("Club Séneca - Iniciar sesión");
		this.club = club;
		this.intentosFallidos = 0;

		campoUsuario = new JTextField(18);
		campoContrasena = new JPasswordField(18);
		etiquetaMensaje = new JLabel(" ", SwingConstants.CENTER);
		JButton botonIngresar = new JButton("Ingresar");

		JLabel titulo = new JLabel("Club Deportivo Séneca", SwingConstants.CENTER);
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));

		JPanel formulario = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.insets = new Insets(6, 6, 6, 6);
		c.anchor = GridBagConstraints.WEST;
		c.gridx = 0;
		c.gridy = 0;
		formulario.add(new JLabel("Usuario"), c);
		c.gridx = 1;
		formulario.add(campoUsuario, c);
		c.gridx = 0;
		c.gridy = 1;
		formulario.add(new JLabel("Contraseña"), c);
		c.gridx = 1;
		formulario.add(campoContrasena, c);
		c.gridx = 1;
		c.gridy = 2;
		c.anchor = GridBagConstraints.EAST;
		formulario.add(botonIngresar, c);

		JPanel contenido = new JPanel(new BorderLayout(10, 10));
		contenido.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
		contenido.add(titulo, BorderLayout.NORTH);
		contenido.add(formulario, BorderLayout.CENTER);
		contenido.add(etiquetaMensaje, BorderLayout.SOUTH);
		setContentPane(contenido);

		botonIngresar.setActionCommand(INGRESAR);
		botonIngresar.addActionListener(this);
		campoContrasena.setActionCommand(INGRESAR);
		campoContrasena.addActionListener(this);
		getRootPane().setDefaultButton(botonIngresar);

		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		pack();
		setResizable(false);
		setLocationRelativeTo(null);
	}

	private void ingresar() {
		String login = campoUsuario.getText().trim();
		String contrasena = new String(campoContrasena.getPassword());
		if (login.isEmpty() || contrasena.isEmpty()) {
			etiquetaMensaje.setText("Escriba el usuario y la contraseña.");
			return;
		}
		Usuario usuario = club.iniciarSesion(login, contrasena);
		if (usuario == null) {
			intentosFallidos++;
			if (intentosFallidos >= MAX_INTENTOS) {
				etiquetaMensaje.setText("Demasiados intentos fallidos.");
				dispose();
				return;
			}
			etiquetaMensaje.setText("Datos incorrectos. Intentos restantes: " + (MAX_INTENTOS - intentosFallidos));
			campoContrasena.setText("");
			return;
		}
		abrirVentanaDe(usuario);
	}

	private void abrirVentanaDe(Usuario usuario) {
		VentanaPrincipal ventana;
		if (usuario instanceof Administrador) {
			Administrador administrador = (Administrador) usuario;
			administrador.setClub(club);
			ventana = new VentanaAdministrador(club, administrador);
		} else if (usuario instanceof Empleado) {
			ventana = new VentanaEmpleado(club, (Empleado) usuario);
		} else if (usuario instanceof Socio || usuario instanceof ParticipanteExterno) {
			ventana = new VentanaSocio(club, usuario);
		} else {
			etiquetaMensaje.setText("Este usuario no tiene una ventana asignada.");
			return;
		}
		ventana.setVisible(true);
		dispose();
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(INGRESAR)) {
			ingresar();
		}
	}
}
