package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import Usuarios.Usuario;

// Pantalla de inicio: saludo en amarillo y una tarjeta por cada opción del rol.
@SuppressWarnings("serial")
public class PanelInicio extends JPanel {

	private final JLabel lblSaludo;
	private final JLabel lblSubtitulo;

	public PanelInicio(VentanaPrincipal ventana, List<PanelBase> paneles, String subtitulo) {
		super(new BorderLayout());
		Tema.propio(this);
		setBackground(Tema.FONDO);

		lblSaludo = new JLabel();
		lblSaludo.setFont(Tema.fuenteMarca(Tema.TAMANO_SALUDO));
		lblSaludo.setForeground(Tema.AZUL);
		lblSubtitulo = new JLabel(subtitulo);
		lblSubtitulo.setFont(Tema.fuente(Font.PLAIN, 18f));
		lblSubtitulo.setForeground(Tema.TINTA);
		Tema.Tarjeta bienvenida = new Tema.Tarjeta(new GridLayout(0, 1, 0, 6), Tema.AMARILLO, null, 14);
		bienvenida.setBorder(BorderFactory.createEmptyBorder(30, 34, 30, 34));
		bienvenida.add(lblSaludo);
		bienvenida.add(lblSubtitulo);

		int columnas = Tema.COLUMNAS_INICIO > 0 ? Tema.COLUMNAS_INICIO : paneles.size() > 6 ? 4 : 3;
		JPanel cuadricula = new JPanel(new GridLayout(0, columnas, 22, 22));
		cuadricula.setOpaque(false);
		for (PanelBase panel : paneles) {
			cuadricula.add(new Opcion(ventana, panel, columnas > 3 ? 170 : 240));
		}

		JPanel contenido = new JPanel();
		contenido.setOpaque(false);
		contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
		contenido.setBorder(BorderFactory.createEmptyBorder(Tema.MARGEN_CONTENIDO, Tema.MARGEN_CONTENIDO + 8,
				Tema.MARGEN_CONTENIDO, Tema.MARGEN_CONTENIDO + 8));
		bienvenida.setAlignmentX(LEFT_ALIGNMENT);
		cuadricula.setAlignmentX(LEFT_ALIGNMENT);
		contenido.add(bienvenida);
		contenido.add(javax.swing.Box.createVerticalStrut(24));
		contenido.add(cuadricula);
		JPanel arriba = new JPanel(new BorderLayout());
		arriba.setOpaque(false);
		arriba.add(contenido, BorderLayout.NORTH);
		JScrollPane desplazamiento = new JScrollPane(arriba);
		desplazamiento.setBorder(null);
		desplazamiento.getViewport().setBackground(Tema.FONDO);
		desplazamiento.getVerticalScrollBar().setUnitIncrement(16);
		Tema.propio(desplazamiento);
		add(desplazamiento, BorderLayout.CENTER);
	}

	public void actualizarUsuario(Usuario usuario) {
		String nombre = usuario.getNombre();
		String primerNombre = nombre.startsWith("Jugador") || !nombre.contains(" ") ? nombre : nombre.substring(0, nombre.indexOf(' '));
		lblSaludo.setText(String.format(Tema.SALUDO, primerNombre));
	}

	private static class Opcion extends JPanel {

		private boolean encima;

		Opcion(VentanaPrincipal ventana, PanelBase panel, int anchoTexto) {
			super(new BorderLayout(0, 14));
			setOpaque(false);
			setBorder(BorderFactory.createEmptyBorder(26, 26, 26, 26));
			setMinimumSize(new Dimension(200, 196));
			setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

			Tema.Tarjeta cuadroIcono = new Tema.Tarjeta(new BorderLayout(), Tema.AMARILLO, null, 14);
			cuadroIcono.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
			cuadroIcono.add(new JLabel(Tema.icono(panel.getIcono(), Tema.TAMANO_ICONO_TARJETA, Tema.TINTA)));
			JPanel filaIcono = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
			filaIcono.setOpaque(false);
			filaIcono.add(cuadroIcono);

			JLabel titulo = new JLabel("<html><body style='width:" + anchoTexto + "px'>" + panel.getTitulo() + "</body></html>");
			titulo.setFont(Tema.fuente(Font.BOLD, 19f));
			titulo.setForeground(Tema.TINTA);
			JLabel descripcion = new JLabel("<html><body style='width:" + anchoTexto + "px'>" + panel.getDescripcion() + "</body></html>");
			descripcion.setFont(Tema.fuente(Font.PLAIN, 14f));
			descripcion.setForeground(Tema.TEXTO_SUAVE);
			descripcion.setVerticalAlignment(JLabel.TOP);
			JPanel textos = new JPanel(new BorderLayout(0, 8));
			textos.setOpaque(false);
			textos.add(titulo, BorderLayout.NORTH);
			textos.add(descripcion, BorderLayout.CENTER);
			add(filaIcono, BorderLayout.NORTH);
			add(textos, BorderLayout.CENTER);

			addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent evento) {
					ventana.mostrarPanel(panel.getTitulo());
				}

				@Override
				public void mouseEntered(MouseEvent evento) {
					encima = true;
					repaint();
				}

				@Override
				public void mouseExited(MouseEvent evento) {
					encima = false;
					repaint();
				}
			});
		}

		@Override
		protected void paintComponent(Graphics graficos) {
			Graphics2D g2d = (Graphics2D) graficos.create();
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			if (encima) {
				g2d.setColor(new Color(20, 18, 63, 20));
				g2d.fillRoundRect(2, 4, getWidth() - 3, getHeight() - 3, 28, 28);
			}
			g2d.setColor(Tema.FONDO_TARJETA);
			g2d.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 4, 28, 28);
			g2d.setColor(encima ? Tema.AZUL : Tema.LINEA);
			g2d.drawRoundRect(0, 0, getWidth() - 3, getHeight() - 4, 28, 28);
			g2d.dispose();
			super.paintComponent(graficos);
		}
	}
}
