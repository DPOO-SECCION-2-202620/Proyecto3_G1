package InterfazGrafica.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelTorneo;
import NucleoSistema.ClubSeneca;
import TorneosInternos.Encuentro;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.Torneo;

@SuppressWarnings("serial")
public class PanelIniciarTorneo extends PanelTorneo implements ActionListener {

	private static final String INICIAR = "iniciar";

	private final ListaElementos<Torneo> listaTorneos;
	private final JTextArea areaResultado;

	public PanelIniciarTorneo(ClubSeneca club) {
		super(club);
		listaTorneos = crearListaTorneos();
		areaResultado = crearAreaTexto();

		JButton botonIniciar = new JButton("Iniciar torneo");
		botonIniciar.setActionCommand(INICIAR);
		botonIniciar.addActionListener(this);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonIniciar);

		JPanel centro = new JPanel(new GridLayout(2, 1, 8, 8));
		centro.add(conTitulo(listaTorneos, "Torneos con inscripciones abiertas"));
		centro.add(conTitulo(areaResultado, "Encuentros de la primera ronda"));
		cuerpo.add(centro, BorderLayout.CENTER);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Iniciar torneo";
	}

	@Override
	public String getDescripcion() {
		return "Cierra las inscripciones y arma la primera ronda.";
	}

	@Override
	public String getIcono() {
		return "iniciar";
	}

	@Override
	public void actualizar() {
		listaTorneos.setElementos(torneosEn(EstadoTorneo.INSCRIPCIONES_ABIERTAS));
	}

	private void iniciar() {
		Torneo torneo = listaTorneos.getSeleccionado();
		if (torneo == null) {
			mostrarError("Seleccione un torneo.");
			return;
		}
		if (!confirmar("Inscritos: " + torneo.getInscripciones().size() + " de " + torneo.getCupos() + ".\n¿Iniciar \""
				+ torneo.getNombre() + "\"? Nadie podrá inscribirse ni retirarse.")) {
			return;
		}
		ejecutar(() -> {
			club.iniciarTorneo(torneo);
			StringBuilder texto = new StringBuilder("Torneo \"" + torneo.getNombre() + "\" iniciado.\n");
			for (Encuentro encuentro : torneo.getEncuentrosDeRonda(torneo.getRondaActual())) {
				texto.append("  ").append(encuentro).append("\n");
			}
			areaResultado.setText(texto.toString());
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(INICIAR)) {
			iniciar();
		}
	}
}
