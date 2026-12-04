package InterfazGrafica.principal;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.Arrays;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.StandardChartTheme;

public class Tema {

	public static final Color AZUL = new Color(0x14123F);
	public static final Color AZUL_HOVER = new Color(0x26245C);
	public static final Color AZUL_BORDE_ENCABEZADO = new Color(0x45437A);
	public static final Color AMARILLO = new Color(0xFFE41E);
	public static final Color ROJO = new Color(0xC62828);
	public static final Color TINTA = new Color(0x1B1A22);
	public static final Color TEXTO_SUAVE = new Color(0x55545F);
	public static final Color TEXTO_ROL = new Color(0xC9C7E8);
	public static final Color LINEA = new Color(0xDEDCD2);
	public static final Color BORDE_CAMPO = new Color(0xB9B7AD);
	public static final Color FONDO = new Color(0xF7F6F1);
	public static final Color FONDO_TARJETA = Color.WHITE;
	public static final Color FONDO_INFO = new Color(0xECEAF6);
	public static final Color FONDO_DESHABILITADO = new Color(0xEDEBE3);
	public static final Color TEXTO_DESHABILITADO = new Color(0x9A988F);
	public static final Color SELECCION = new Color(0xFBF8D4);
	public static final Color FONDO_ALERTA = new Color(0xFDE6D3);
	public static final Color TEXTO_ALERTA = new Color(0x8A3B05);
	public static final Color PUNTO_CONFIRMACION = new Color(0x7BD88F);
	public static final Color PUNTO_ERROR = new Color(0xFF6B6B);

	public static final Color GRAFICA_VICTORIAS = AMARILLO;
	public static final Color GRAFICA_DERROTAS = new Color(0x2C2A6B);
	public static final Color GRAFICA_EMPATES = BORDE_CAMPO;
	public static final Color GRAFICA_SERIE_1 = AZUL;
	public static final Color GRAFICA_SERIE_2 = AMARILLO;
	public static final Color GRAFICA_SERIE_3 = new Color(0x8E8CC7);
	public static final Color GRAFICA_LIBRES = LINEA;

	public static final String FUENTE_TEXTO = "Inter";
	public static final String FUENTE_MARCA = "Archivo Black";
	public static final float TAMANO_TEXTO = 15f;
	public static final float TAMANO_TITULO_PANTALLA = 28f;
	public static final float TAMANO_TITULO_ENCABEZADO = 20f;
	public static final float TAMANO_MARCA = 34f;
	public static final float TAMANO_SUBTITULO_MARCA = 13f;
	public static final int SEPARACION_MARCA = 14;
	public static final float TAMANO_SALUDO = 32f;
	public static final float TAMANO_TITULO_LOGIN = 44f;
	public static final float TAMANO_TEXTO_LOGIN = 19f;

	public static final int ALTO_ENCABEZADO = 76;
	public static final int ALTO_BOTON = 44;
	public static final int ALTO_CAMPO = 40;
	public static final int ALTO_FILA_LISTA = 34;
	public static final int ANCHO_MINIMO_LISTA = 180;
	public static final int RADIO_BOTON = 8;
	public static final int RADIO_TARJETA = 12;
	public static final int MARGEN_CONTENIDO = 28;
	public static final int RELLENO_TARJETA = 22;
	public static final int COLUMNAS_INICIO = 0;
	public static final int TAMANO_ICONO_TARJETA = 34;
	public static final int ANCHO_VENTANA = 1280;
	public static final int ALTO_VENTANA = 820;
	public static final int ANCHO_VENTANA_LOGIN = 1100;
	public static final int ALTO_VENTANA_LOGIN = 700;

	public static final String MARCA = "SÉNECA";
	public static final String SUBTITULO_MARCA = "CLUB DEPORTIVO";
	public static final String TITULO_LOGIN = "Club Deportivo Séneca";
	public static final String TEXTO_LOGIN = "Un solo ingreso para socios, jugadores externos, empleados y administración. "
			+ "El sistema abre la ventana que corresponde a su usuario.";
	public static final String TEXTO_REGISTRO = "Cree su cuenta de jugador externo para inscribirse en los torneos "
			+ "individuales del club. Los socios y empleados ya tienen cuenta.";
	public static final String SALUDO = "¡Bienvenido de vuelta, %s!";
	public static final String SUBTITULO_INICIO = "¿Qué quieres hacer hoy?";
	public static final boolean MOSTRAR_TELEFONO = true;
	public static final String TELEFONO = "Tel: 356-879-6759";

	public static final String BOTON_PRIMARIO = "primario";
	public static final String BOTON_SECUNDARIO = "secundario";
	public static final String BOTON_PELIGRO = "peligro";
	public static final String BOTON_ENLACE = "enlace";
	public static final String BOTON_ENCABEZADO = "encabezado";
	public static final String BOTON_DIA = "dia";

	private static final String PROPIEDAD_TIPO = "tema.tipo";
	private static final String PROPIEDAD_TARJETA = "tema.tarjeta";
	private static final String PROPIEDAD_PROPIO = "tema.propio";

	public static Font fuente(int estilo, float tamano) {
		return new Font(familia(FUENTE_TEXTO), estilo, Math.round(tamano)).deriveFont(tamano);
	}

	public static Font fuenteMarca(float tamano) {
		String familia = familia(FUENTE_MARCA);
		int estilo = familia.equals(FUENTE_MARCA) ? Font.PLAIN : Font.BOLD;
		return new Font(familia, estilo, Math.round(tamano)).deriveFont(tamano);
	}

	private static List<String> familiasInstaladas;

	private static String familia(String deseada) {
		if (familiasInstaladas == null) {
			familiasInstaladas = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
		}
		return familiasInstaladas.contains(deseada) ? deseada : Font.SANS_SERIF;
	}

	public static final String[] ARCHIVOS_FUENTES = { "Inter-Regular.otf", "Inter-Bold.otf", "ArchivoBlack-Regular.ttf" };

	public static void instalar() {
		for (String archivo : ARCHIVOS_FUENTES) {
			try (java.io.InputStream entrada = Tema.class.getResourceAsStream("/InterfazGrafica/fuentes/" + archivo)) {
				if (entrada != null) {
					GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(Font.createFont(Font.TRUETYPE_FONT, entrada));
				}
			} catch (java.io.IOException | java.awt.FontFormatException excepcion) {
			}
		}
		familiasInstaladas = null;
		FontUIResource normal = new FontUIResource(fuente(Font.PLAIN, TAMANO_TEXTO));
		FontUIResource negrilla = new FontUIResource(fuente(Font.BOLD, TAMANO_TEXTO));
		String[] conLetraNormal = { "Label.font", "TextField.font", "PasswordField.font", "TextArea.font", "ComboBox.font",
				"List.font", "Table.font", "CheckBox.font", "RadioButton.font", "Spinner.font", "FormattedTextField.font",
				"OptionPane.messageFont", "ToolTip.font", "TabbedPane.font" };
		for (String clave : conLetraNormal) {
			UIManager.put(clave, normal);
		}
		UIManager.put("Button.font", negrilla);
		UIManager.put("OptionPane.buttonFont", negrilla);
		UIManager.put("TitledBorder.font", negrilla);
		UIManager.put("TableHeader.font", negrilla);
		UIManager.put("Panel.background", FONDO);
		UIManager.put("OptionPane.background", FONDO);
		UIManager.put("Label.foreground", TINTA);
		UIManager.put("List.selectionBackground", SELECCION);
		UIManager.put("List.selectionForeground", TINTA);
		UIManager.put("ComboBox.selectionBackground", SELECCION);
		UIManager.put("ComboBox.selectionForeground", TINTA);
		UIManager.put("ComboBox.background", Color.WHITE);
		String[] campos = { "TextField", "PasswordField", "FormattedTextField" };
		for (String campo : campos) {
			UIManager.put(campo + ".inactiveBackground", new javax.swing.plaf.ColorUIResource(FONDO_DESHABILITADO));
			UIManager.put(campo + ".disabledBackground", new javax.swing.plaf.ColorUIResource(FONDO_DESHABILITADO));
			UIManager.put(campo + ".inactiveForeground", new javax.swing.plaf.ColorUIResource(TEXTO_DESHABILITADO));
		}
		UIManager.put("ComboBox.disabledBackground", new javax.swing.plaf.ColorUIResource(FONDO_DESHABILITADO));
		UIManager.put("ComboBox.disabledForeground", new javax.swing.plaf.ColorUIResource(TEXTO_DESHABILITADO));
		UIManager.put("TabbedPane.selected", AMARILLO);
		UIManager.put("TabbedPane.contentAreaColor", FONDO_TARJETA);
		UIManager.put("TitledBorder.titleColor", TINTA);

		StandardChartTheme temaGraficas = new StandardChartTheme("Seneca");
		temaGraficas.setExtraLargeFont(fuente(Font.BOLD, 18f));
		temaGraficas.setLargeFont(fuente(Font.BOLD, 14f));
		temaGraficas.setRegularFont(fuente(Font.PLAIN, 13f));
		temaGraficas.setSmallFont(fuente(Font.PLAIN, 11f));
		temaGraficas.setTitlePaint(TINTA);
		temaGraficas.setChartBackgroundPaint(FONDO_TARJETA);
		temaGraficas.setPlotBackgroundPaint(FONDO_TARJETA);
		temaGraficas.setLegendBackgroundPaint(FONDO_TARJETA);
		ChartFactory.setChartTheme(temaGraficas);
	}


	public static <T extends AbstractButton> T tipoBoton(T boton, String tipo) {
		boton.putClientProperty(PROPIEDAD_TIPO, tipo);
		return boton;
	}

	public static <T extends JComponent> T propio(T componente) {
		componente.putClientProperty(PROPIEDAD_PROPIO, Boolean.TRUE);
		return componente;
	}


	public static void aplicar(Component componente) {
		aplicar(componente, FONDO);
	}

	public static void aplicar(Component componente, Color fondo) {
		if (componente instanceof JComponent && ((JComponent) componente).getClientProperty(PROPIEDAD_PROPIO) != null) {
			return;
		}
		Color fondoHijos = fondo;
		if (componente instanceof Tarjeta) {
			fondoHijos = componente.getBackground();
		} else if (componente instanceof JButton) {
			estilizarBoton((JButton) componente);
			return;
		} else if (componente instanceof JPanel && ((JPanel) componente).isOpaque()) {
			componente.setBackground(fondo);
		} else if (componente instanceof JCheckBox || componente instanceof JRadioButton) {
			((JComponent) componente).setOpaque(false);
		} else if (componente instanceof JTextField || componente instanceof JSpinner) {
			JComponent campo = (JComponent) componente;
			boolean dentroDeSelector = campo.getParent() != null && campo.getParent().getParent() instanceof JSpinner;
			if (dentroDeSelector) {
				campo.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 4));
				campo.setBackground(new javax.swing.plaf.ColorUIResource(Color.WHITE));
				return;
			}
			campo.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(BORDE_CAMPO, RADIO_BOTON),
					BorderFactory.createEmptyBorder(4, componente instanceof JSpinner ? 2 : 10, 4, componente instanceof JSpinner ? 2 : 10)));
			boolean activo = campo.isEnabled() && (!(campo instanceof JTextField) || ((JTextField) campo).isEditable());
			campo.setBackground(new javax.swing.plaf.ColorUIResource(activo ? Color.WHITE : FONDO_DESHABILITADO));
			Dimension tamano = campo.getPreferredSize();
			campo.setPreferredSize(new Dimension(Math.max(tamano.width, componente instanceof JSpinner ? 90 : 0),
					Math.max(tamano.height, ALTO_CAMPO)));
		} else if (componente instanceof JComboBox) {
			JComboBox<?> combo = (JComboBox<?>) componente;
			if (!(combo.getUI() instanceof ListaDesplegableUI)) {
				combo.setUI(new ListaDesplegableUI());
			}
			combo.setBackground(Color.WHITE);
			combo.setBorder(BorderFactory.createCompoundBorder(new BordeRedondeado(BORDE_CAMPO, RADIO_BOTON),
					BorderFactory.createEmptyBorder(2, 6, 2, 2)));
			combo.setPreferredSize(null);
			Dimension tamano = combo.getPreferredSize();
			combo.setPreferredSize(new Dimension(Math.max(tamano.width + 8, ANCHO_MINIMO_LISTA), Math.max(tamano.height, ALTO_CAMPO)));
			return;
		} else if (componente instanceof JList) {
			((JList<?>) componente).setFixedCellHeight(ALTO_FILA_LISTA);
		} else if (componente instanceof JTextArea) {
			((JTextArea) componente).setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
		} else if (componente instanceof JScrollPane) {
			JScrollPane panel = (JScrollPane) componente;
			panel.setBackground(fondo);
			panel.setOpaque(false);
			if (!(panel.getBorder() instanceof javax.swing.border.TitledBorder)) {
				panel.setBorder(new BordeRedondeado(LINEA, RADIO_BOTON));
			}
			panel.getViewport().setBackground(FONDO_TARJETA);
		} else if (componente instanceof JTabbedPane) {
			componente.setBackground(fondo);
		}
		if (componente instanceof Container) {
			for (Component hijo : ((Container) componente).getComponents()) {
				aplicar(hijo, fondoHijos);
			}
		}
	}

	public static void estilizarBoton(JButton boton) {
		Object marca = boton.getClientProperty(PROPIEDAD_TIPO);
		String tipo = marca == null ? BOTON_PRIMARIO : marca.toString();
		boton.setUI(new BotonUI(tipo));
		boton.setFocusPainted(false);
		boton.setContentAreaFilled(false);
		boton.setOpaque(false);
		boton.setRolloverEnabled(true);
		boton.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
		if (tipo.equals(BOTON_DIA)) {
			boton.setFont(fuente(Font.PLAIN, 13f));
			boton.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
			return;
		}
		boton.setFont(fuente(Font.BOLD, TAMANO_TEXTO));
		if (tipo.equals(BOTON_ENLACE) || tipo.equals(BOTON_ENCABEZADO)) {
			boton.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
		} else {
			boton.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
			Dimension tamano = boton.getPreferredSize();
			boton.setPreferredSize(new Dimension(tamano.width, Math.max(tamano.height, ALTO_BOTON)));
		}
	}


	public static ImageIcon icono(String nombre, int tamano, Color color) {
		try {
			URL recurso = Tema.class.getResource("/InterfazGrafica/iconos/" + nombre + ".png");
			if (recurso == null) {
				return null;
			}
			BufferedImage original = ImageIO.read(recurso);
			BufferedImage tenida = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
			Graphics2D g2d = tenida.createGraphics();
			g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			g2d.drawImage(original, 0, 0, tamano, tamano, null);
			g2d.setComposite(AlphaComposite.SrcIn);
			g2d.setColor(color);
			g2d.fillRect(0, 0, tamano, tamano);
			g2d.dispose();
			return new ImageIcon(tenida);
		} catch (java.io.IOException excepcion) {
			return null;
		}
	}


	@SuppressWarnings("serial")
	public static class Tarjeta extends JPanel {

		private final Color relleno;
		private final Color borde;
		private final int radio;

		public Tarjeta(LayoutManager layout) {
			this(layout, FONDO_TARJETA, LINEA, RADIO_TARJETA);
		}

		public Tarjeta(LayoutManager layout, Color relleno, Color borde, int radio) {
			super(layout);
			this.relleno = relleno;
			this.borde = borde;
			this.radio = radio;
			setOpaque(false);
			setBackground(relleno);
			setBorder(BorderFactory.createEmptyBorder(RELLENO_TARJETA, RELLENO_TARJETA, RELLENO_TARJETA, RELLENO_TARJETA));
		}

		@Override
		protected void paintComponent(Graphics graficos) {
			Graphics2D g2d = (Graphics2D) graficos.create();
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2d.setColor(relleno);
			g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio * 2, radio * 2);
			if (borde != null) {
				g2d.setColor(borde);
				g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio * 2, radio * 2);
			}
			g2d.dispose();
			super.paintComponent(graficos);
		}
	}

	public static class BordeRedondeado implements Border {

		private final Color color;
		private final int radio;

		public BordeRedondeado(Color color, int radio) {
			this.color = color;
			this.radio = radio;
		}

		@Override
		public void paintBorder(Component componente, Graphics graficos, int x, int y, int ancho, int alto) {
			Graphics2D g2d = (Graphics2D) graficos.create();
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			g2d.setColor(color);
			g2d.drawRoundRect(x, y, ancho - 1, alto - 1, radio * 2, radio * 2);
			g2d.dispose();
		}

		@Override
		public Insets getBorderInsets(Component componente) {
			return new Insets(2, 2, 2, 2);
		}

		@Override
		public boolean isBorderOpaque() {
			return false;
		}
	}

	private static class ListaDesplegableUI extends javax.swing.plaf.basic.BasicComboBoxUI {

		@Override
		protected JButton createArrowButton() {
			JButton flecha = new JButton(new javax.swing.Icon() {
				@Override
				public void paintIcon(Component componente, Graphics graficos, int x, int y) {
					Graphics2D g2d = (Graphics2D) graficos.create();
					g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					g2d.setColor(componente.isEnabled() ? AZUL : BORDE_CAMPO);
					g2d.fillPolygon(new int[] { x, x + 10, x + 5 }, new int[] { y, y, y + 6 }, 3);
					g2d.dispose();
				}

				@Override
				public int getIconWidth() {
					return 10;
				}

				@Override
				public int getIconHeight() {
					return 6;
				}
			});
			flecha.setUI(new BasicButtonUI());
			flecha.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 10));
			flecha.setContentAreaFilled(false);
			flecha.setFocusPainted(false);
			return flecha;
		}

		@Override
		public void paintCurrentValueBackground(Graphics graficos, java.awt.Rectangle limites, boolean conFoco) {
			graficos.setColor(comboBox.isEnabled() ? Color.WHITE : FONDO_DESHABILITADO);
			graficos.fillRect(limites.x, limites.y, limites.width, limites.height);
		}
	}

	private static class BotonUI extends BasicButtonUI {

		private final String tipo;

		BotonUI(String tipo) {
			this.tipo = tipo;
		}

		@Override
		public void paint(Graphics graficos, JComponent componente) {
			AbstractButton boton = (AbstractButton) componente;
			boolean encima = boton.getModel().isRollover() && boton.isEnabled();
			boolean marcado = Boolean.TRUE.equals(boton.getClientProperty("tema.marcado"));
			Color relleno = null;
			Color borde = null;
			Color texto;
			if (tipo.equals(BOTON_SECUNDARIO)) {
				relleno = encima ? FONDO_INFO : Color.WHITE;
				borde = AZUL;
				texto = AZUL;
			} else if (tipo.equals(BOTON_ENLACE)) {
				texto = encima ? AZUL_HOVER : AZUL;
			} else if (tipo.equals(BOTON_ENCABEZADO)) {
				texto = encima ? AMARILLO : Color.WHITE;
			} else if (tipo.equals(BOTON_DIA)) {
				relleno = marcado ? AZUL : encima ? FONDO_INFO : null;
				texto = marcado ? Color.WHITE : TINTA;
			} else if (tipo.equals(BOTON_PELIGRO)) {
				relleno = encima ? ROJO : AZUL;
				texto = Color.WHITE;
			} else {
				relleno = encima ? AMARILLO : AZUL;
				texto = encima ? AZUL : Color.WHITE;
			}
			if (!boton.isEnabled() && relleno != null) {
				relleno = new Color(relleno.getRed(), relleno.getGreen(), relleno.getBlue(), 110);
			}
			Graphics2D g2d = (Graphics2D) graficos.create();
			g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			int radio = RADIO_BOTON * 2;
			if (relleno != null && tipo.equals(BOTON_DIA)) {
				int diametro = Math.min(Math.min(boton.getWidth(), boton.getHeight()) - 2, 36);
				g2d.setColor(relleno);
				g2d.fillOval((boton.getWidth() - diametro) / 2, (boton.getHeight() - diametro) / 2, diametro, diametro);
			} else if (relleno != null) {
				g2d.setColor(relleno);
				g2d.fillRoundRect(0, 0, boton.getWidth() - 1, boton.getHeight() - 1, radio, radio);
			}
			if (borde != null) {
				g2d.setColor(borde);
				g2d.setStroke(new BasicStroke(1f));
				g2d.drawRoundRect(0, 0, boton.getWidth() - 1, boton.getHeight() - 1, radio, radio);
			}
			g2d.dispose();
			boton.setForeground(boton.isEnabled() ? texto : TEXTO_SUAVE);
			super.paint(graficos, componente);
		}
	}
}
