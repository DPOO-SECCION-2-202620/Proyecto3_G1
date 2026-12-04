package InterfazGrafica.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;

import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelTorneo;
import NucleoSistema.ClubSeneca;
import TorneosInternos.Encuentro;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.InscripcionTorneo;
import TorneosInternos.Torneo;

@SuppressWarnings("serial")
public class PanelCorregirGanadorTorneo extends PanelTorneo implements ActionListener {

	private static final String CORREGIR = "corregir";

	private final ListaElementos<Torneo> listaTorneos;
	private final ListaElementos<Encuentro> listaJugados;

	public PanelCorregirGanadorTorneo(ClubSeneca club) {
		super(club);
		listaTorneos = crearListaTorneos();
		listaJugados = new ListaElementos<>(encuentro -> encuentro.toString());
		listaTorneos.alCambiarSeleccion(() -> cargarJugados());

		JButton botonCorregir = new JButton("Cambiar el ganador");
		botonCorregir.setActionCommand(CORREGIR);
		botonCorregir.addActionListener(this);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonCorregir);

		JPanel centro = new JPanel(new GridLayout(2, 1, 8, 8));
		centro.add(conTitulo(listaTorneos, "Torneos en curso"));
		centro.add(conTitulo(listaJugados, "Encuentros jugados"));
		cuerpo.add(centro, BorderLayout.CENTER);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Corregir el ganador de un encuentro";
	}

	@Override
	public void refrescar() {
		listaTorneos.setElementos(torneosEn(EstadoTorneo.EN_CURSO));
		cargarJugados();
	}

	private void cargarJugados() {
		Torneo torneo = listaTorneos.getSeleccionado();
		List<Encuentro> jugados = new ArrayList<>();
		if (torneo != null) {
			jugados = torneo.getEncuentrosJugados();
		}
		listaJugados.setElementos(jugados);
	}

	private void corregir() {
		Torneo torneo = listaTorneos.getSeleccionado();
		Encuentro encuentro = listaJugados.getSeleccionado();
		if (torneo == null || encuentro == null) {
			mostrarError("Seleccione el torneo y el encuentro a corregir.");
			return;
		}
		InscripcionTorneo nuevoGanador = encuentro.getPerdedor();
		if (!confirmar("¿Cambiar el ganador de " + encuentro.getGanador().getNombre() + " a "
				+ nuevoGanador.getNombre() + "?")) {
			return;
		}
		ejecutar(() -> {
			club.corregirGanadorTorneo(torneo, encuentro, nuevoGanador);
			mostrarMensaje("Ganador corregido: " + nuevoGanador.getNombre()
					+ ". Si ya estaba en la ronda siguiente, ocupa el lugar del ganador anterior.");
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(CORREGIR)) {
			corregir();
		}
	}
}
