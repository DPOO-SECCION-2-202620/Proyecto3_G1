package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;

// Barra inferior azul: un punto verde o rojo con el último mensaje y el teléfono del club a la derecha.
@SuppressWarnings("serial")
public class PanelBarraMensajes extends JPanel {

	private final JLabel lblMensaje;
	private final JLabel lblTelefono;

	public PanelBarraMensajes() {
		super(new BorderLayout(10, 0));
		Tema.propio(this);
		setBackground(Tema.AZUL);
		setBorder(BorderFactory.createEmptyBorder(10, Tema.MARGEN_CONTENIDO, 10, Tema.MARGEN_CONTENIDO));
		setPreferredSize(new Dimension(0, 44));
		lblMensaje = new JLabel(" ");
		lblMensaje.setForeground(Color.WHITE);
		lblMensaje.setFont(Tema.fuente(Font.PLAIN, 14f));
		lblMensaje.setIconTextGap(10);
		lblTelefono = new JLabel(Tema.TELEFONO);
		lblTelefono.setForeground(Color.WHITE);
		lblTelefono.setFont(Tema.fuente(Font.PLAIN, 14f));
		lblTelefono.setVisible(Tema.MOSTRAR_TELEFONO);
		add(lblMensaje, BorderLayout.CENTER);
		add(lblTelefono, BorderLayout.EAST);
	}

	public void mostrarError(String mensaje) {
		lblMensaje.setIcon(new Punto(Tema.PUNTO_ERROR));
		lblMensaje.setText(mensaje);
	}

	public void mostrarConfirmacion(String mensaje) {
		lblMensaje.setIcon(new Punto(Tema.PUNTO_CONFIRMACION));
		lblMensaje.setText(mensaje);
	}

	public void limpiar() {
		lblMensaje.setIcon(null);
		lblMensaje.setText(" ");
	}

	private static class Punto implements Icon {

		private final Color color;

		Punto(Color color) {
			this.color = color;
		}

		@Override
		public void paintIcon(java.awt.Component componente, Graphics graficos, int x, int y) {
			Graphics2D g2d = (Graphics2D) graficos.create();
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2d.setColor(color);
			g2d.fillOval(x, y, 10, 10);
			g2d.dispose();
		}

		@Override
		public int getIconWidth() {
			return 10;
		}

		@Override
		public int getIconHeight() {
			return 10;
		}
	}
}
