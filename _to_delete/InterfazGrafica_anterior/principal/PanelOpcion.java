package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import Excepciones.ReglaNegocioException;
import NucleoSistema.ClubSeneca;

@SuppressWarnings("serial")
public abstract class PanelOpcion extends JPanel {

	protected interface Accion {
		void ejecutar() throws ReglaNegocioException;
	}

	protected final ClubSeneca club;
	protected final JPanel cuerpo;

	protected PanelOpcion(ClubSeneca club) {
		super(new BorderLayout(8, 8));
		this.club = club;
		setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
		JLabel titulo = new JLabel(getTitulo());
		titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 17f));
		add(titulo, BorderLayout.NORTH);
		cuerpo = new JPanel(new BorderLayout(8, 8));
		add(cuerpo, BorderLayout.CENTER);
	}

	public abstract String getTitulo();

	public abstract void refrescar();

	protected void ejecutar(Accion accion) {
		try {
			accion.ejecutar();
		} catch (ReglaNegocioException excepcion) {
			mostrarError("Operación rechazada: " + excepcion.getMessage());
		} catch (RuntimeException excepcion) {
			mostrarError("Ocurrió un error inesperado: " + excepcion.getMessage());
		}
		refrescar();
	}

	protected void mostrarMensaje(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, getTitulo(), JOptionPane.INFORMATION_MESSAGE);
	}

	protected void mostrarError(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, getTitulo(), JOptionPane.ERROR_MESSAGE);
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
		area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
		return area;
	}

	protected static JScrollPane conTitulo(java.awt.Component componente, String titulo) {
		JScrollPane panel = new JScrollPane(componente);
		panel.setBorder(BorderFactory.createTitledBorder(titulo));
		return panel;
	}
}
