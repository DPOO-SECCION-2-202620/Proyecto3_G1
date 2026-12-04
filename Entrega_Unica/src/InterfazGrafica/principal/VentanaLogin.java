package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import InterfazGrafica.administrador.VentanaAdministrador;
import InterfazGrafica.empleado.VentanaEmpleado;
import InterfazGrafica.socio.VentanaSocio;
import NucleoSistema.ClubSeneca;
import Usuarios.Administrador;
import Usuarios.Empleado;
import Usuarios.ParticipanteExterno;
import Usuarios.Socio;
import Usuarios.Usuario;

// Ventana de entrada: muestra el PanelLogin o el PanelRegistro y abre la ventana del rol al iniciar sesión.
@SuppressWarnings("serial")
public class VentanaLogin extends JFrame {

	public static final String LOGIN = "login";
	public static final String REGISTRO = "registro";

	private final ClubSeneca club;
	private final CardLayout layout;
	private final JPanel contenedor;
	private final PanelLogin panelLogin;
	private final PanelRegistro panelRegistro;
	private final PanelBarraMensajes barraMensajes;
	private final JLabel lblTitulo;
	private final JLabel lblTexto;

	public VentanaLogin(ClubSeneca club) {
		super("Club Séneca - Iniciar sesión");
		this.club = club;
		this.layout = new CardLayout();
		this.contenedor = new JPanel(layout);
		this.barraMensajes = new PanelBarraMensajes();
		this.panelLogin = new PanelLogin(club, this);
		this.panelRegistro = new PanelRegistro(club, this);
		panelLogin.setBarraMensajes(barraMensajes);
		panelRegistro.setBarraMensajes(barraMensajes);
		contenedor.add(centrar(panelLogin), LOGIN);
		contenedor.add(centrar(panelRegistro), REGISTRO);

		lblTitulo = new JLabel("<html><body style='width:380px'>" + Tema.TITULO_LOGIN + "</body></html>");
		lblTitulo.setFont(Tema.fuenteMarca(Tema.TAMANO_TITULO_LOGIN));
		lblTitulo.setForeground(Tema.AZUL);
		lblTexto = new JLabel();
		lblTexto.setFont(Tema.fuente(Font.PLAIN, Tema.TAMANO_TEXTO_LOGIN));
		lblTexto.setForeground(Tema.TINTA);
		JPanel textos = new JPanel(new BorderLayout(0, 20));
		textos.setOpaque(false);
		textos.add(lblTitulo, BorderLayout.NORTH);
		textos.add(lblTexto, BorderLayout.CENTER);
		JPanel izquierda = new JPanel(new GridBagLayout());
		izquierda.setBackground(Tema.AMARILLO);
		izquierda.setBorder(BorderFactory.createEmptyBorder(48, 48, 48, 48));
		izquierda.add(textos);
		Tema.propio(izquierda);

		JPanel tarjeta = new JPanel(new GridLayout(1, 2));
		tarjeta.setBorder(new Tema.BordeRedondeado(Tema.LINEA, 16));
		tarjeta.add(izquierda);
		tarjeta.add(contenedor);
		JPanel centro = new JPanel(new BorderLayout());
		centro.setBorder(BorderFactory.createEmptyBorder(Tema.MARGEN_CONTENIDO, Tema.MARGEN_CONTENIDO + 8,
				Tema.MARGEN_CONTENIDO, Tema.MARGEN_CONTENIDO + 8));
		centro.add(tarjeta, BorderLayout.CENTER);
		JPanel contenido = new JPanel(new BorderLayout());
		contenido.add(centro, BorderLayout.CENTER);
		contenido.add(barraMensajes, BorderLayout.SOUTH);
		setContentPane(contenido);
		Tema.aplicar(contenido);
		Tema.aplicar(contenedor, Tema.FONDO_TARJETA);

		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setSize(Tema.ANCHO_VENTANA_LOGIN, Tema.ALTO_VENTANA_LOGIN);
		setMinimumSize(new Dimension(900, 600));
		setLocationRelativeTo(null);
		mostrarPanel(LOGIN);
	}

	private static JPanel centrar(PanelBase panel) {
		JPanel envoltura = new JPanel(new GridBagLayout());
		envoltura.setBackground(Tema.FONDO_TARJETA);
		java.awt.GridBagConstraints c = new java.awt.GridBagConstraints();
		c.weightx = 1;
		c.fill = java.awt.GridBagConstraints.HORIZONTAL;
		envoltura.add(panel, c);
		return envoltura;
	}

	public void mostrarPanel(String nombre) {
		barraMensajes.limpiar();
		if (nombre.equals(REGISTRO)) {
			panelRegistro.actualizar();
		} else {
			panelLogin.actualizar();
		}
		lblTexto.setText("<html><body style='width:380px'>" + (nombre.equals(REGISTRO) ? Tema.TEXTO_REGISTRO : Tema.TEXTO_LOGIN)
				+ "</body></html>");
		layout.show(contenedor, nombre);
		getRootPane().setDefaultButton(nombre.equals(REGISTRO) ? panelRegistro.getBotonPrincipal()
				: panelLogin.getBotonPrincipal());
	}

	public void iniciarSesion(Usuario usuario) {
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
			barraMensajes.mostrarError("Este usuario no tiene una ventana asignada.");
			return;
		}
		ventana.setVisible(true);
		dispose();
	}
}
