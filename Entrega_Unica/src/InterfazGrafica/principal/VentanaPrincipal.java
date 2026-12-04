package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import NucleoSistema.ClubSeneca;
import Usuarios.Usuario;

// Ventana base de cada rol: encabezado, pantalla de inicio con las opciones, pantalla actual y barra de mensajes.
@SuppressWarnings("serial")
public abstract class VentanaPrincipal extends JFrame {

	private static final String INICIO = "inicio";

	protected final ClubSeneca club;
	protected final Usuario usuario;
	private final CardLayout layout;
	private final JPanel contenedor;
	private final Map<String, PanelBase> paneles;
	private final PanelEncabezado encabezado;
	private final PanelBarraMensajes barraMensajes;
	private final PanelInicio inicio;

	protected VentanaPrincipal(ClubSeneca club, Usuario usuario, String nombreRol) {
		super("Club Séneca - " + nombreRol);
		this.club = club;
		this.usuario = usuario;
		this.layout = new CardLayout();
		this.contenedor = new JPanel(layout);
		this.paneles = new LinkedHashMap<>();
		this.encabezado = new PanelEncabezado(this, nombreRol);
		this.barraMensajes = new PanelBarraMensajes();

		List<PanelBase> lista = crearPaneles();
		for (PanelBase panel : lista) {
			panel.setUsuario(usuario);
			panel.setBarraMensajes(barraMensajes);
			paneles.put(panel.getTitulo(), panel);
			JScrollPane desplazamiento = new JScrollPane(panel);
			desplazamiento.setBorder(null);
			desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
			Tema.propio(desplazamiento);
			contenedor.add(desplazamiento, panel.getTitulo());
		}
		inicio = new PanelInicio(this, lista, getSubtituloInicio());
		inicio.actualizarUsuario(usuario);
		contenedor.add(inicio, INICIO);
		encabezado.actualizarUsuario(usuario);

		JPanel contenido = new JPanel(new BorderLayout());
		contenido.add(encabezado, BorderLayout.NORTH);
		contenido.add(contenedor, BorderLayout.CENTER);
		contenido.add(barraMensajes, BorderLayout.SOUTH);
		setContentPane(contenido);
		Tema.aplicar(contenido);

		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent evento) {
				salir();
			}
		});
		setSize(Tema.ANCHO_VENTANA, Tema.ALTO_VENTANA);
		setMinimumSize(new Dimension(960, 640));
		setLocationRelativeTo(null);
		mostrarInicio();
	}

	protected String getSubtituloInicio() {
		return Tema.SUBTITULO_INICIO;
	}

	protected abstract List<PanelBase> crearPaneles();

	public void mostrarPanel(String titulo) {
		PanelBase panel = paneles.get(titulo);
		if (panel == null) {
			return;
		}
		barraMensajes.limpiar();
		panel.actualizar();
		Tema.aplicar(panel);
		encabezado.setTitulo(titulo);
		layout.show(contenedor, titulo);
	}

	public void mostrarInicio() {
		encabezado.setTitulo("Inicio");
		layout.show(contenedor, INICIO);
	}

	public void mostrarError(String mensaje) {
		barraMensajes.mostrarError(mensaje);
	}

	public void mostrarConfirmacion(String mensaje) {
		barraMensajes.mostrarConfirmacion(mensaje);
	}

	public ClubSeneca getClub() {
		return club;
	}

	public void cerrarSesion() {
		guardar();
		dispose();
		new VentanaLogin(club).setVisible(true);
	}

	private void salir() {
		guardar();
		dispose();
		System.exit(0);
	}

	private void guardar() {
		try {
			club.guardarDatos();
		} catch (RuntimeException excepcion) {
			mostrarError("No se pudieron guardar los datos: " + excepcion.getMessage());
		}
	}
}
