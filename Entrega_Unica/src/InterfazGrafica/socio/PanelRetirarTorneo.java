package InterfazGrafica.socio;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;

import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelTorneo;
import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.JugadorTorneo;
import TorneosInternos.Torneo;

@SuppressWarnings("serial")
public class PanelRetirarTorneo extends PanelTorneo implements ActionListener {

	private static final String RETIRARME = "retirarme";

	private final JugadorTorneo jugador;
	private final ListaElementos<Torneo> listaTorneos;

	public PanelRetirarTorneo(ClubSeneca club, JugadorTorneo jugador) {
		super(club);
		this.jugador = jugador;
		listaTorneos = crearListaTorneos();

		JButton botonRetirarme = Tema.tipoBoton(new JButton("Retirarme"), Tema.BOTON_PELIGRO);
		botonRetirarme.setActionCommand(RETIRARME);
		botonRetirarme.addActionListener(this);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonRetirarme);

		cuerpo.add(conTitulo(listaTorneos, "Torneos en los que está inscrito (aún no inician)"), BorderLayout.CENTER);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Retirarme de un torneo";
	}

	@Override
	public String getDescripcion() {
		return "Libera tu cupo antes de que el torneo empiece.";
	}

	@Override
	public String getIcono() {
		return "salir";
	}

	@Override
	public void actualizar() {
		List<Torneo> inscritos = new ArrayList<>();
		for (Torneo torneo : torneosEn(EstadoTorneo.INSCRIPCIONES_ABIERTAS)) {
			if (torneo.buscarInscripcion(jugador) != null) {
				inscritos.add(torneo);
			}
		}
		listaTorneos.setElementos(inscritos);
	}

	private void retirarme() {
		Torneo torneo = listaTorneos.getSeleccionado();
		if (torneo == null) {
			mostrarError("Seleccione un torneo.");
			return;
		}
		if (!confirmar("¿Retirarse de \"" + torneo.getNombre() + "\"? (en dobles se retira toda la pareja)")) {
			return;
		}
		ejecutar(() -> {
			club.retirarJugadorDeTorneo(torneo, jugador);
			mostrarMensaje("Se retiró de \"" + torneo.getNombre() + "\". Los cupos quedaron liberados.");
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(RETIRARME)) {
			retirarme();
		}
	}
}
