package InterfazGrafica.principal;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import TorneosInternos.Encuentro;
import TorneosInternos.Torneo;

// Dibuja el cuadro del torneo (una columna por ronda) y deja seleccionar un encuentro con un clic.
@SuppressWarnings("serial")
public class PanelCuadro extends JPanel {

	private static final int ANCHO_CAJA = 220;
	private static final int ALTO_CAJA = 76;
	private static final int SEPARACION_X = 40;
	private static final int MARGEN = 20;

	private Torneo torneo;
	private Encuentro encuentroSeleccionado;
	private final Map<Encuentro, Rectangle> posiciones;
	private final List<Runnable> alSeleccionar;

	public PanelCuadro() {
		setBackground(Tema.FONDO_TARJETA);
		posiciones = new LinkedHashMap<>();
		alSeleccionar = new ArrayList<>();
		addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent evento) {
				for (Map.Entry<Encuentro, Rectangle> posicion : posiciones.entrySet()) {
					if (posicion.getValue().contains(evento.getPoint())) {
						seleccionar(posicion.getKey());
						for (Runnable accion : alSeleccionar) {
							accion.run();
						}
					}
				}
			}
		});
	}

	public void setTorneo(Torneo torneo) {
		this.torneo = torneo;
		this.encuentroSeleccionado = null;
		repaint();
	}

	public void seleccionar(Encuentro encuentro) {
		encuentroSeleccionado = encuentro;
		repaint();
	}

	public Encuentro getSeleccionado() {
		return encuentroSeleccionado;
	}

	public void alSeleccionarEncuentro(Runnable accion) {
		alSeleccionar.add(accion);
	}

	@Override
	protected void paintComponent(Graphics graficos) {
		super.paintComponent(graficos);
		Graphics2D g2d = (Graphics2D) graficos;
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		posiciones.clear();
		if (torneo == null || torneo.getEncuentros().isEmpty()) {
			g2d.setColor(Tema.TEXTO_SUAVE);
			g2d.drawString("El torneo todavía no tiene encuentros.", MARGEN, MARGEN + 10);
			return;
		}
		int rondas = 0;
		for (Encuentro encuentro : torneo.getEncuentros()) {
			rondas = Math.max(rondas, encuentro.getRonda());
		}
		int primerosEncuentros = 0;
		for (Encuentro encuentro : torneo.getEncuentros()) {
			if (encuentro.getRonda() == 1) {
				primerosEncuentros++;
			}
		}
		int espacioVertical = ALTO_CAJA + 20;
		int altoTotal = primerosEncuentros * espacioVertical;
		for (int ronda = 1; ronda <= rondas; ronda++) {
			List<Encuentro> deLaRonda = new ArrayList<>();
			for (Encuentro encuentro : torneo.getEncuentros()) {
				if (encuentro.getRonda() == ronda) {
					deLaRonda.add(encuentro);
				}
			}
			int x = MARGEN + (ronda - 1) * (ANCHO_CAJA + SEPARACION_X);
			g2d.setColor(Tema.TEXTO_SUAVE);
			g2d.setFont(Tema.fuente(Font.BOLD, 13f));
			g2d.drawString(nombreRonda(ronda, rondas).toUpperCase(), x, MARGEN);
			double paso = (double) altoTotal / Math.max(1, deLaRonda.size());
			for (int i = 0; i < deLaRonda.size(); i++) {
				Encuentro encuentro = deLaRonda.get(i);
				int y = MARGEN + 12 + (int) (paso * i + (paso - ALTO_CAJA) / 2);
				Rectangle caja = new Rectangle(x, y, ANCHO_CAJA, ALTO_CAJA);
				posiciones.put(encuentro, caja);
				dibujarEncuentro(g2d, encuentro, caja);
				if (ronda < rondas) {
					g2d.setColor(Tema.LINEA);
					g2d.drawLine(x + ANCHO_CAJA, y + ALTO_CAJA / 2, x + ANCHO_CAJA + SEPARACION_X / 2, y + ALTO_CAJA / 2);
				}
			}
		}
		setPreferredSize(new Dimension(MARGEN * 2 + rondas * (ANCHO_CAJA + SEPARACION_X), altoTotal + MARGEN * 2 + 12));
		revalidate();
	}

	private String nombreRonda(int ronda, int rondas) {
		if (ronda == rondas) {
			return "Final";
		}
		if (ronda == rondas - 1) {
			return "Semifinal";
		}
		return "Ronda " + ronda;
	}

	private void dibujarEncuentro(Graphics2D g2d, Encuentro encuentro, Rectangle caja) {
		boolean seleccionado = encuentro == encuentroSeleccionado;
		java.awt.Shape forma = new java.awt.geom.RoundRectangle2D.Double(caja.x, caja.y, caja.width, caja.height, 14, 14);
		g2d.setColor(Tema.FONDO_TARJETA);
		g2d.fill(forma);
		java.awt.Shape anterior = g2d.getClip();
		g2d.clip(forma);
		int mitad = caja.height / 2;
		boolean ganoA = encuentro.tieneGanador() && encuentro.getGanador() == encuentro.getParticipanteA();
		boolean ganoB = encuentro.tieneGanador() && encuentro.getGanador() == encuentro.getParticipanteB();
		g2d.setColor(Tema.AMARILLO);
		if (ganoA) {
			g2d.fillRect(caja.x, caja.y, caja.width, mitad);
		}
		if (ganoB) {
			g2d.fillRect(caja.x, caja.y + mitad, caja.width, caja.height - mitad);
		}
		g2d.setClip(anterior);
		g2d.setColor(Tema.LINEA);
		g2d.drawLine(caja.x, caja.y + mitad, caja.x + caja.width, caja.y + mitad);
		g2d.setStroke(new BasicStroke(seleccionado ? 2f : 1f));
		g2d.setColor(seleccionado ? Tema.AZUL : Tema.LINEA);
		g2d.draw(forma);
		g2d.setStroke(new BasicStroke(1f));
		dibujarParticipante(g2d, encuentro.getParticipanteA() == null ? null : encuentro.getParticipanteA().getNombre(),
				ganoA, caja.x + 12, caja.y + mitad / 2 + 5);
		dibujarParticipante(g2d, encuentro.getParticipanteB() == null ? null : encuentro.getParticipanteB().getNombre(),
				ganoB, caja.x + 12, caja.y + mitad + mitad / 2 + 5);
	}

	private void dibujarParticipante(Graphics2D g2d, String nombre, boolean gano, int x, int y) {
		g2d.setFont(Tema.fuente(gano ? Font.BOLD : Font.PLAIN, 14f));
		g2d.setColor(nombre == null ? Tema.TEXTO_SUAVE : Tema.TINTA);
		String texto = nombre == null ? "Por definir" : nombre.length() > 24 ? nombre.substring(0, 23) + "…" : nombre;
		g2d.drawString(texto, x, y);
	}
}
