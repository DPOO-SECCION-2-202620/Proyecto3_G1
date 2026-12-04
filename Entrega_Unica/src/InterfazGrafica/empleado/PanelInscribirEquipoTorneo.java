package InterfazGrafica.empleado;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JPanel;

import Consola.FormatoTorneo;
import DeportesConjunto_Competencias.Equipo;
import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelTorneo;
import NucleoSistema.ClubSeneca;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.InscripcionTorneoEquipo;
import TorneosInternos.Torneo;
import TorneosInternos.TorneoConjunto;

@SuppressWarnings("serial")
public class PanelInscribirEquipoTorneo extends PanelTorneo implements ActionListener {

	private static final String INSCRIBIR = "inscribir";

	private final ListaElementos<Torneo> listaTorneos;
	private final ListaElementos<Equipo> listaEquipos;

	public PanelInscribirEquipoTorneo(ClubSeneca club) {
		super(club);
		listaTorneos = crearListaTorneos();
		listaEquipos = new ListaElementos<>(equipo -> equipo.getNombre() + " - habilitados: "
				+ equipo.contarJugadoresHabilitados() + " (mínimo " + equipo.getDeporte().getMinimoJugadores() + ")");
		listaTorneos.alCambiarSeleccion(() -> cargarEquipos());

		JButton botonInscribir = new JButton("Inscribir equipo");
		botonInscribir.setActionCommand(INSCRIBIR);
		botonInscribir.addActionListener(this);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonInscribir);

		JPanel centro = new JPanel(new GridLayout(2, 1, 8, 8));
		centro.add(conTitulo(listaTorneos, "Torneos de conjunto con inscripciones abiertas"));
		centro.add(conTitulo(listaEquipos, "Equipos compatibles (mismo deporte y categoría)"));
		cuerpo.add(centro, BorderLayout.CENTER);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Inscribir equipo en torneo";
	}

	@Override
	public String getDescripcion() {
		return "Inscribe un equipo del club en un torneo de conjunto.";
	}

	@Override
	public String getIcono() {
		return "bandera";
	}

	@Override
	public void actualizar() {
		List<Torneo> candidatos = new ArrayList<>();
		for (Torneo torneo : torneosEn(EstadoTorneo.INSCRIPCIONES_ABIERTAS)) {
			if (torneo instanceof TorneoConjunto) {
				candidatos.add(torneo);
			}
		}
		listaTorneos.setElementos(candidatos);
		cargarEquipos();
	}

	private void cargarEquipos() {
		List<Equipo> compatibles = new ArrayList<>();
		Torneo elegido = listaTorneos.getSeleccionado();
		if (elegido != null) {
			TorneoConjunto torneo = (TorneoConjunto) elegido;
			for (Equipo equipo : club.getEquipos()) {
				boolean mismoDeporte = equipo.getDeporte().getNombre().equals(torneo.getDeporte().getNombre());
				if (mismoDeporte && equipo.getCategoria() == torneo.getCategoria()) {
					compatibles.add(equipo);
				}
			}
		}
		listaEquipos.setElementos(compatibles);
	}

	private void inscribir() {
		Torneo torneo = listaTorneos.getSeleccionado();
		Equipo equipo = listaEquipos.getSeleccionado();
		if (torneo == null || equipo == null) {
			mostrarError("Seleccione el torneo y el equipo.");
			return;
		}
		ejecutar(() -> {
			InscripcionTorneoEquipo inscripcion = new InscripcionTorneoEquipo(equipo);
			club.inscribirEnTorneo(torneo, inscripcion);
			String mensaje = "Equipo " + equipo.getNombre() + " inscrito en \"" + torneo.getNombre() + "\".";
			if (inscripcion.esPreferencial()) {
				mensaje = mensaje + "\nOcupó un cupo preferencial por su desempeño.";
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
		if (comando.equals(INSCRIBIR)) {
			inscribir();
		}
	}
}
