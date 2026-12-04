package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import NucleoSistema.ClubSeneca;
import Usuarios.Usuario;

// Inicio de sesión único: igual que la consola, permite tres intentos fallidos.
@SuppressWarnings("serial")
public class PanelLogin extends PanelBase implements ActionListener {

	private static final int MAX_INTENTOS = 3;
	private static final String INGRESAR = "ingresar";
	private static final String REGISTRARSE = "registrarse";

	private final VentanaLogin ventana;
	private final JTextField txtUsuario;
	private final JPasswordField txtPassword;
	private final JLabel lblError;
	private final JButton btnIngresar;
	private int intentosRestantes;

	public PanelLogin(ClubSeneca club, VentanaLogin ventana) {
		super(club, false);
		this.ventana = ventana;
		this.intentosRestantes = MAX_INTENTOS;
		txtUsuario = new JTextField(18);
		txtPassword = new JPasswordField(18);
		lblError = new JLabel(" ");
		lblError.setOpaque(true);
		lblError.setBackground(Tema.FONDO_ALERTA);
		lblError.setForeground(Tema.TEXTO_ALERTA);
		lblError.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
		lblError.setVisible(false);
		Tema.propio(lblError);
		btnIngresar = new JButton("Ingresar");
		JButton btnRegistrarse = Tema.tipoBoton(new JButton("Regístrese aquí"), Tema.BOTON_ENLACE);
		btnIngresar.setActionCommand(INGRESAR);
		btnIngresar.addActionListener(this);
		txtPassword.setActionCommand(INGRESAR);
		txtPassword.addActionListener(this);
		btnRegistrarse.setActionCommand(REGISTRARSE);
		btnRegistrarse.addActionListener(this);

		JPanel formulario = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.gridx = 0;
		c.weightx = 1;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.insets = new Insets(0, 0, 6, 0);
		formulario.add(etiqueta("Usuario"), c);
		c.insets = new Insets(0, 0, 16, 0);
		formulario.add(txtUsuario, c);
		c.insets = new Insets(0, 0, 6, 0);
		formulario.add(etiqueta("Contraseña"), c);
		c.insets = new Insets(0, 0, 16, 0);
		formulario.add(txtPassword, c);
		formulario.add(lblError, c);
		formulario.add(btnIngresar, c);
		JPanel registro = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
		registro.add(new JLabel("¿Aún no tiene cuenta?"));
		registro.add(btnRegistrarse);
		formulario.add(registro, c);
		JPanel centrado = new JPanel(new GridBagLayout());
		GridBagConstraints centro = new GridBagConstraints();
		centro.weightx = 1;
		centro.fill = GridBagConstraints.HORIZONTAL;
		centrado.add(formulario, centro);
		cuerpo.add(centrado, BorderLayout.CENTER);
	}

	private static JLabel etiqueta(String texto) {
		JLabel etiqueta = new JLabel(texto);
		etiqueta.setFont(Tema.fuente(java.awt.Font.BOLD, Tema.TAMANO_TEXTO));
		return etiqueta;
	}

	@Override
	public String getTitulo() {
		return "Iniciar sesión";
	}

	@Override
	public void actualizar() {
		txtPassword.setText("");
	}

	public JButton getBotonPrincipal() {
		return btnIngresar;
	}

	private void mostrarAviso(String mensaje) {
		lblError.setText(mensaje);
		lblError.setVisible(true);
		mostrarError(mensaje);
	}

	public boolean validarCampos() {
		if (txtUsuario.getText().trim().isEmpty() || txtPassword.getPassword().length == 0) {
			mostrarAviso("Escriba el usuario y la contraseña.");
			return false;
		}
		return true;
	}

	private void ingresar() {
		if (!validarCampos()) {
			return;
		}
		Usuario encontrado = club.iniciarSesion(txtUsuario.getText().trim(), new String(txtPassword.getPassword()));
		if (encontrado == null) {
			intentosRestantes--;
			if (intentosRestantes <= 0) {
				ventana.dispose();
				return;
			}
			mostrarAviso("Usuario o contraseña incorrectos. Le quedan " + intentosRestantes + " intento"
					+ (intentosRestantes == 1 ? "." : "s."));
			txtPassword.setText("");
			return;
		}
		ventana.iniciarSesion(encontrado);
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(INGRESAR)) {
			ingresar();
		} else if (comando.equals(REGISTRARSE)) {
			ventana.mostrarPanel(VentanaLogin.REGISTRO);
		}
	}
}
