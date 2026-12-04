package InterfazGrafica.socio;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import Consola.FormatoTorneo;
import Excepciones.ReglaNegocioException;
import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelTorneo;
import NucleoSistema.ClubSeneca;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.InscripcionTorneoIndividual;
import TorneosInternos.JugadorTorneo;
import TorneosInternos.Torneo;
import TorneosInternos.TorneoIndividual;

@SuppressWarnings("serial")
public class PanelInscribirTorneo extends PanelTorneo implements ActionListener {

	private static final String INSCRIBIRME = "inscribirme";

	private final JugadorTorneo jugador;
	private final ListaElementos<Torneo> listaTorneos;
	private final JTextField campoCompanero;

	public PanelInscribirTorneo(ClubSeneca club, JugadorTorneo jugador) {
		super(club);
		this.jugador = jugador;
		listaTorneos = crearListaTorneos();
		campoCompanero = new JTextField(15);
		listaTorneos.alCambiarSeleccion(() -> actualizarCompanero());

		JButton botonInscribirme = new JButton("Inscribirme");
		botonInscribirme.setActionCommand(INSCRIBIRME);
		botonInscribirme.addActionListener(this);
		JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		abajo.add(new JLabel("Usuario de su compañero (solo dobles):"));
		abajo.add(campoCompanero);
		abajo.add(botonInscribirme);

		cuerpo.add(conTitulo(listaTorneos, "Torneos individuales con inscripciones abiertas"), BorderLayout.CENTER);
		cuerpo.add(abajo, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Inscribirme en un torneo";
	}

	@Override
	public String getDescripcion() {
		return "Torneos internos individuales o de dobles con inscripciones abiertas.";
	}

	@Override
	public String getIcono() {
		return "trofeo";
	}

	@Override
	public void actualizar() {
		List<Torneo> candidatos = new ArrayList<>();
		for (Torneo torneo : torneosEn(EstadoTorneo.INSCRIPCIONES_ABIERTAS)) {
			if (torneo instanceof TorneoIndividual) {
				candidatos.add(torneo);
			}
		}
		listaTorneos.setElementos(candidatos);
		actualizarCompanero();
	}

	private void actualizarCompanero() {
		Torneo torneo = listaTorneos.getSeleccionado();
		boolean dobles = torneo != null && ((TorneoIndividual) torneo).esDobles();
		campoCompanero.setEnabled(dobles);
		campoCompanero.setToolTipText(dobles ? null : "Se habilita al elegir un torneo de dobles.");
		if (!dobles) {
			campoCompanero.setText("");
		}
	}

	private void inscribirme() {
		Torneo elegido = listaTorneos.getSeleccionado();
		if (elegido == null) {
			mostrarError("Seleccione un torneo.");
			return;
		}
		TorneoIndividual torneo = (TorneoIndividual) elegido;
		ejecutar(() -> {
			JugadorTorneo companero = null;
			if (torneo.esDobles()) {
				String login = campoCompanero.getText().trim();
				companero = club.buscarJugadorTorneo(login);
				if (companero == null) {
					throw new ReglaNegocioException("No existe un jugador con el usuario " + login);
				}
				if (companero.getLogin().equals(jugador.getLogin())) {
					throw new ReglaNegocioException("No puede ser su propio compañero");
				}
			}
			InscripcionTorneoIndividual inscripcion = new InscripcionTorneoIndividual(jugador, companero);
			club.inscribirEnTorneo(torneo, inscripcion);
			String mensaje = "Inscripción registrada en \"" + torneo.getNombre() + "\": " + inscripcion.getNombre() + ".";
			if (inscripcion.esPreferencial()) {
				mensaje = mensaje + "\nOcupó un cupo preferencial por su ranking.";
			}
			if (torneo.esCompetitivo()) {
				mensaje = mensaje + "\nValor de la inscripción: " + FormatoTorneo.dinero(inscripcion.getMontoPagado())
						+ " (el pago se gestiona por un medio externo).";
			}
			mostrarMensaje(mensaje);
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(INSCRIBIRME)) {
			inscribirme();
		}
	}
}
