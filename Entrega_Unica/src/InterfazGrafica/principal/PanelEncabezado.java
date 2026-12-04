package InterfazGrafica.principal;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import Usuarios.Usuario;

@SuppressWarnings("serial")
public class PanelEncabezado extends JPanel implements ActionListener {

	private static final String INICIO = "inicio";
	private static final String CERRAR_SESION = "cerrar-sesion";

	private final VentanaPrincipal ventana;
	private final JLabel lblTitulo;
	private final JLabel lblNombre;
	private final JLabel lblRol;
	private final JButton btnInicio;
	private final JButton btnCerrarSesion;

	public PanelEncabezado(VentanaPrincipal ventana, String rol) {
		super(new GridLayout(1, 3));
		this.ventana = ventana;
		Tema.propio(this);
		setBackground(Tema.AZUL);
		setBorder(BorderFactory.createEmptyBorder(10, Tema.MARGEN_CONTENIDO, 10, Tema.MARGEN_CONTENIDO));
		setPreferredSize(new Dimension(0, Tema.ALTO_ENCABEZADO));

		btnInicio = new JButton(Tema.icono("casa", 24, java.awt.Color.WHITE));
		btnInicio.setToolTipText("Volver al inicio");
		btnInicio.setActionCommand(INICIO);
		btnInicio.addActionListener(this);
		Tema.estilizarBoton(Tema.tipoBoton(btnInicio, Tema.BOTON_ENCABEZADO));
		btnInicio.setBorder(BorderFactory.createCompoundBorder(
				new Tema.BordeRedondeado(Tema.AZUL_BORDE_ENCABEZADO, Tema.RADIO_BOTON),
				BorderFactory.createEmptyBorder(8, 8, 8, 8)));
		lblTitulo = new JLabel("Inicio");
		lblTitulo.setForeground(java.awt.Color.WHITE);
		lblTitulo.setFont(Tema.fuente(Font.BOLD, Tema.TAMANO_TITULO_ENCABEZADO));
		JPanel izquierda = transparente(new FlowLayout(FlowLayout.LEFT, 14, 0));
		izquierda.add(btnInicio);
		izquierda.add(lblTitulo);

		JLabel lblMarca = new JLabel(Tema.MARCA);
		lblMarca.setForeground(java.awt.Color.WHITE);
		lblMarca.setFont(Tema.fuenteMarca(Tema.TAMANO_MARCA));
		JLabel lblSubtitulo = new JLabel(Tema.SUBTITULO_MARCA);
		lblSubtitulo.setForeground(Tema.AMARILLO);
		lblSubtitulo.setFont(Tema.fuente(Font.BOLD, Tema.TAMANO_SUBTITULO_MARCA));
		JPanel marca = transparente(new GridBagLayout());
		GridBagConstraints posicion = new GridBagConstraints();
		posicion.anchor = GridBagConstraints.CENTER;
		posicion.insets = new java.awt.Insets(0, 0, 0, Tema.SEPARACION_MARCA);
		marca.add(lblSubtitulo, posicion);
		posicion.insets = new java.awt.Insets(0, 0, 0, 0);
		marca.add(lblMarca, posicion);

		lblNombre = new JLabel();
		lblNombre.setForeground(java.awt.Color.WHITE);
		lblNombre.setFont(Tema.fuente(Font.BOLD, Tema.TAMANO_TEXTO));
		lblRol = new JLabel(rol);
		lblRol.setForeground(Tema.TEXTO_ROL);
		lblRol.setFont(Tema.fuente(Font.PLAIN, 14f));
		JPanel datos = transparente(new GridLayout(2, 1));
		datos.add(lblNombre);
		datos.add(lblRol);
		JLabel lblPersona = new JLabel(Tema.icono("persona", 24, Tema.AMARILLO));
		btnCerrarSesion = new JButton("Cerrar sesión", Tema.icono("cerrar_sesion", 20, java.awt.Color.WHITE));
		btnCerrarSesion.setActionCommand(CERRAR_SESION);
		btnCerrarSesion.addActionListener(this);
		Tema.estilizarBoton(Tema.tipoBoton(btnCerrarSesion, Tema.BOTON_ENCABEZADO));
		JPanel derecha = transparente(new FlowLayout(FlowLayout.RIGHT, 12, 0));
		derecha.add(lblPersona);
		derecha.add(datos);
		derecha.add(btnCerrarSesion);

		add(centrarVertical(izquierda, GridBagConstraints.WEST));
		add(marca);
		add(centrarVertical(derecha, GridBagConstraints.EAST));
	}

	private static JPanel centrarVertical(JPanel contenido, int lado) {
		JPanel envoltura = transparente(new GridBagLayout());
		GridBagConstraints posicion = new GridBagConstraints();
		posicion.weightx = 1;
		posicion.anchor = lado;
		envoltura.add(contenido, posicion);
		return envoltura;
	}

	private static JPanel transparente(java.awt.LayoutManager layout) {
		JPanel panel = new JPanel(layout);
		panel.setOpaque(false);
		return panel;
	}

	public void actualizarUsuario(Usuario usuario) {
		lblNombre.setText(usuario.getNombre());
	}

	public void setTitulo(String titulo) {
		lblTitulo.setText(titulo);
	}

	public void mostrarBotones(boolean visibles) {
		btnInicio.setVisible(visibles);
		btnCerrarSesion.setVisible(visibles);
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(INICIO)) {
			ventana.mostrarInicio();
		} else if (comando.equals(CERRAR_SESION)) {
			ventana.cerrarSesion();
		}
	}
}
