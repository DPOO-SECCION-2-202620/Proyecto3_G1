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
import javax.swing.JTextArea;

import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelTorneo;
import InterfazGrafica.principal.TextoTorneo;
import NucleoSistema.ClubSeneca;
import TorneosInternos.Encuentro;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.InscripcionTorneo;
import TorneosInternos.Torneo;

@SuppressWarnings("serial")
public class PanelRegistrarGanadorTorneo extends PanelTorneo implements ActionListener {

	private static final String GANA_A = "gana-a";
	private static final String GANA_B = "gana-b";

	private final ListaElementos<Torneo> listaTorneos;
	private final ListaElementos<Encuentro> listaEncuentros;
	private final JButton botonGanaA;
	private final JButton botonGanaB;
	private final JTextArea areaResultado;

	public PanelRegistrarGanadorTorneo(ClubSeneca club) {
		super(club);
		listaTorneos = crearListaTorneos();
		listaEncuentros = new ListaElementos<>(encuentro -> encuentro.toString());
		areaResultado = crearAreaTexto();
		botonGanaA = new JButton("Ganó el participante A");
		botonGanaB = new JButton("Ganó el participante B");

		listaTorneos.alCambiarSeleccion(() -> cargarEncuentros());
		listaEncuentros.alCambiarSeleccion(() -> actualizarBotones());
		botonGanaA.setActionCommand(GANA_A);
		botonGanaA.addActionListener(this);
		botonGanaB.setActionCommand(GANA_B);
		botonGanaB.addActionListener(this);

		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonGanaA);
		botones.add(botonGanaB);

		JPanel centro = new JPanel(new GridLayout(3, 1, 8, 8));
		centro.add(conTitulo(listaTorneos, "Torneos en curso"));
		centro.add(conTitulo(listaEncuentros, "Encuentros pendientes de la ronda actual"));
		centro.add(conTitulo(areaResultado, "Resultado"));
		cuerpo.add(centro, BorderLayout.CENTER);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Registrar el ganador de un encuentro";
	}

	@Override
	public void refrescar() {
		listaTorneos.setElementos(torneosEn(EstadoTorneo.EN_CURSO));
		cargarEncuentros();
	}

	private void cargarEncuentros() {
		Torneo torneo = listaTorneos.getSeleccionado();
		List<Encuentro> pendientes = new ArrayList<>();
		if (torneo != null) {
			for (Encuentro encuentro : torneo.getEncuentrosDeRonda(torneo.getRondaActual())) {
				if (!encuentro.tieneGanador()) {
					pendientes.add(encuentro);
				}
			}
		}
		listaEncuentros.setElementos(pendientes);
		actualizarBotones();
	}

	private void actualizarBotones() {
		Encuentro encuentro = listaEncuentros.getSeleccionado();
		botonGanaA.setEnabled(encuentro != null);
		botonGanaB.setEnabled(encuentro != null);
		if (encuentro != null) {
			botonGanaA.setText("Ganó " + encuentro.getParticipanteA().getNombre());
			botonGanaB.setText("Ganó " + encuentro.getParticipanteB().getNombre());
		} else {
			botonGanaA.setText("Ganó el participante A");
			botonGanaB.setText("Ganó el participante B");
		}
	}

	private void registrar(boolean ganaA) {
		Torneo torneo = listaTorneos.getSeleccionado();
		Encuentro encuentro = listaEncuentros.getSeleccionado();
		if (torneo == null || encuentro == null) {
			mostrarError("Seleccione el torneo y el encuentro.");
			return;
		}
		InscripcionTorneo ganador = encuentro.getParticipanteB();
		if (ganaA) {
			ganador = encuentro.getParticipanteA();
		}
		InscripcionTorneo ganadorFinal = ganador;
		ejecutar(() -> {
			int rondaAntes = torneo.getRondaActual();
			club.registrarGanadorTorneo(torneo, encuentro, ganadorFinal);
			StringBuilder texto = new StringBuilder("Ganador registrado: " + ganadorFinal.getNombre() + "\n");
			if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
				texto.append("\nEl torneo terminó. Campeón: ").append(ganadorFinal.getNombre()).append("\n");
				texto.append(TextoTorneo.premios(torneo));
			} else if (torneo.getRondaActual() > rondaAntes) {
				texto.append("Ronda completa. Encuentros de la ronda ").append(torneo.getRondaActual()).append(":\n");
				for (Encuentro siguiente : torneo.getEncuentrosDeRonda(torneo.getRondaActual())) {
					texto.append("  ").append(siguiente).append("\n");
				}
			}
			areaResultado.setText(texto.toString());
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(GANA_A)) {
			registrar(true);
		} else if (comando.equals(GANA_B)) {
			registrar(false);
		}
	}
}
