package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.Scrollable;

import Excepciones.ReglaNegocioException;
import NucleoSistema.ClubSeneca;
import Usuarios.Usuario;

// Base de todas las pantallas: cumple el papel que tenía OpcionMenu en la consola.
@SuppressWarnings("serial")
public abstract class PanelBase extends JPanel implements Scrollable {

	protected interface Accion {
		void ejecutar() throws ReglaNegocioException;
	}

	protected final ClubSeneca club;
	protected Usuario usuario;
	protected final JPanel cuerpo;
	private PanelBarraMensajes barraMensajes;

	protected PanelBase(ClubSeneca club) {
		this(club, true);
	}

	protected PanelBase(ClubSeneca club, boolean conTarjeta) {
		super(new BorderLayout(0, 20));
		this.club = club;
		setBorder(BorderFactory.createEmptyBorder(Tema.MARGEN_CONTENIDO, Tema.MARGEN_CONTENIDO + 8, Tema.MARGEN_CONTENIDO,
				Tema.MARGEN_CONTENIDO + 8));
		JLabel titulo = new JLabel(getTitulo());
		titulo.setFont(Tema.fuente(Font.BOLD, Tema.TAMANO_TITULO_PANTALLA));
		JLabel subtitulo = new JLabel(getDescripcion());
		subtitulo.setFont(Tema.fuente(Font.PLAIN, Tema.TAMANO_TEXTO));
		subtitulo.setForeground(Tema.TEXTO_SUAVE);
		subtitulo.setVisible(!getDescripcion().isEmpty());
		JPanel encabezado = new JPanel(new GridLayout(0, 1, 0, 4));
		encabezado.add(titulo);
		encabezado.add(subtitulo);
		add(encabezado, BorderLayout.NORTH);
		cuerpo = conTarjeta ? new Tema.Tarjeta(new BorderLayout(12, 12)) : new JPanel(new BorderLayout(12, 12));
		add(cuerpo, BorderLayout.CENTER);
	}

	public abstract String getTitulo();

	public String getDescripcion() {
		return "";
	}

	public String getIcono() {
		return "lista";
	}

	public abstract void actualizar();

	public void setUsuario(Usuario usuario) {
		this.usuario = usuario;
	}

	public void setBarraMensajes(PanelBarraMensajes barraMensajes) {
		this.barraMensajes = barraMensajes;
	}

	protected void ejecutar(Accion accion) {
		try {
			accion.ejecutar();
		} catch (ReglaNegocioException excepcion) {
			mostrarError("Operación rechazada: " + excepcion.getMessage());
		} catch (RuntimeException excepcion) {
			mostrarError("Ocurrió un error inesperado: " + excepcion.getMessage());
		}
		actualizar();
	}

	protected void mostrarMensaje(String mensaje) {
		if (barraMensajes != null) {
			barraMensajes.mostrarConfirmacion(mensaje.replace("\n", " "));
		} else {
			JOptionPane.showMessageDialog(this, mensaje, getTitulo(), JOptionPane.INFORMATION_MESSAGE);
		}
	}

	protected void mostrarError(String mensaje) {
		if (barraMensajes != null) {
			barraMensajes.mostrarError(mensaje);
		} else {
			JOptionPane.showMessageDialog(this, mensaje, getTitulo(), JOptionPane.ERROR_MESSAGE);
		}
	}

	protected boolean confirmar(String pregunta) {
		int respuesta = JOptionPane.showConfirmDialog(this, pregunta, getTitulo(), JOptionPane.YES_NO_OPTION);
		return respuesta == JOptionPane.YES_OPTION;
	}

	protected static JTextArea crearAreaTexto() {
		JTextArea area = new JTextArea();
		area.setEditable(false);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);
		area.setFont(Tema.fuente(Font.PLAIN, 14f));
		return area;
	}

	protected static JScrollPane conTitulo(java.awt.Component componente, String titulo) {
		JScrollPane panel = new JScrollPane(componente);
		panel.setBorder(BorderFactory.createTitledBorder(new Tema.BordeRedondeado(Tema.LINEA, Tema.RADIO_BOTON), titulo));
		return panel;
	}

	@Override
	public java.awt.Dimension getPreferredScrollableViewportSize() {
		return getPreferredSize();
	}

	@Override
	public int getScrollableUnitIncrement(java.awt.Rectangle visible, int orientacion, int direccion) {
		return 16;
	}

	@Override
	public int getScrollableBlockIncrement(java.awt.Rectangle visible, int orientacion, int direccion) {
		return visible.height - 32;
	}

	@Override
	public boolean getScrollableTracksViewportWidth() {
		return true;
	}

	@Override
	public boolean getScrollableTracksViewportHeight() {
		return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
	}
}
