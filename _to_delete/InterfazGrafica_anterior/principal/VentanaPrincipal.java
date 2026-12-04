package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

import NucleoSistema.ClubSeneca;
import Usuarios.Usuario;

@SuppressWarnings("serial")
public abstract class VentanaPrincipal extends JFrame implements ActionListener {

	private static final String CERRAR_SESION = "cerrar-sesion";

	protected final ClubSeneca club;
	protected final Usuario usuario;
	private final List<PanelOpcion> paneles;
	private final CardLayout tarjetas;
	private final JPanel contenedorPaneles;

	protected VentanaPrincipal(ClubSeneca club, Usuario usuario, String nombreRol) {
		super("Club Séneca - " + nombreRol);
		this.club = club;
		this.usuario = usuario;
		this.paneles = crearPaneles();
		this.tarjetas = new CardLayout();
		this.contenedorPaneles = new JPanel(tarjetas);

		DefaultListModel<String> titulos = new DefaultListModel<>();
		for (int i = 0; i < paneles.size(); i++) {
			titulos.addElement(paneles.get(i).getTitulo());
			contenedorPaneles.add(paneles.get(i), String.valueOf(i));
		}
		JList<String> menu = new JList<>(titulos);
		menu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		menu.setFixedCellHeight(30);
		menu.addListSelectionListener(evento -> {
			if (!evento.getValueIsAdjusting() && menu.getSelectedIndex() >= 0) {
				mostrarPanel(menu.getSelectedIndex());
			}
		});
		JScrollPane barraMenu = new JScrollPane(menu);
		barraMenu.setPreferredSize(new Dimension(360, 0));
		barraMenu.setBorder(BorderFactory.createTitledBorder("Menú"));

		JLabel saludo = new JLabel("Bienvenido, " + usuario.getNombre() + " (" + nombreRol + ")");
		saludo.setFont(saludo.getFont().deriveFont(Font.BOLD, 15f));
		JButton botonCerrarSesion = new JButton("Cerrar sesión");
		botonCerrarSesion.setActionCommand(CERRAR_SESION);
		botonCerrarSesion.addActionListener(this);
		JPanel encabezado = new JPanel(new BorderLayout());
		encabezado.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
		encabezado.add(saludo, BorderLayout.WEST);
		encabezado.add(botonCerrarSesion, BorderLayout.EAST);

		JPanel contenido = new JPanel(new BorderLayout(8, 8));
		contenido.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
		contenido.add(encabezado, BorderLayout.NORTH);
		contenido.add(barraMenu, BorderLayout.WEST);
		contenido.add(contenedorPaneles, BorderLayout.CENTER);
		setContentPane(contenido);

		setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent evento) {
				salir();
			}
		});
		setSize(1200, 680);
		setLocationRelativeTo(null);

		if (!paneles.isEmpty()) {
			menu.setSelectedIndex(0);
		}
	}

	protected abstract List<PanelOpcion> crearPaneles();

	private void mostrarPanel(int indice) {
		paneles.get(indice).refrescar();
		tarjetas.show(contenedorPaneles, String.valueOf(indice));
	}

	private void cerrarSesion() {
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
			JOptionPane.showMessageDialog(this, "No se pudieron guardar los datos: " + excepcion.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(CERRAR_SESION)) {
			cerrarSesion();
		}
	}
}
