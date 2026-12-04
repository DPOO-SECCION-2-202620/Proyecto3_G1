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

import DeportesConjunto_Competencias.Equipo;
import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelTorneo;
import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.InscripcionTorneo;
import TorneosInternos.InscripcionTorneoEquipo;
import TorneosInternos.Torneo;
import TorneosInternos.TorneoConjunto;

@SuppressWarnings("serial")
public class PanelRetirarEquipoTorneo extends PanelTorneo implements ActionListener {

	private static final String RETIRAR = "retirar";

	private final ListaElementos<Torneo> listaTorneos;
	private final ListaElementos<Equipo> listaInscritos;

	public PanelRetirarEquipoTorneo(ClubSeneca club) {
		super(club);
		listaTorneos = crearListaTorneos();
		listaInscritos = new ListaElementos<>(equipo -> equipo.getNombre());
		listaTorneos.alCambiarSeleccion(() -> cargarInscritos());

		JButton botonRetirar = Tema.tipoBoton(new JButton("Retirar equipo"), Tema.BOTON_PELIGRO);
		botonRetirar.setActionCommand(RETIRAR);
		botonRetirar.addActionListener(this);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonRetirar);

		JPanel centro = new JPanel(new GridLayout(2, 1, 8, 8));
		centro.add(conTitulo(listaTorneos, "Torneos de conjunto con equipos inscritos"));
		centro.add(conTitulo(listaInscritos, "Equipos inscritos"));
		cuerpo.add(centro, BorderLayout.CENTER);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Retirar equipo de torneo";
	}

	@Override
	public String getDescripcion() {
		return "Saca un equipo antes de que el torneo inicie.";
	}

	@Override
	public String getIcono() {
		return "bandera_quitar";
	}

	@Override
	public void actualizar() {
		List<Torneo> candidatos = new ArrayList<>();
		for (Torneo torneo : torneosEn(EstadoTorneo.INSCRIPCIONES_ABIERTAS)) {
			if (torneo instanceof TorneoConjunto && !torneo.getInscripciones().isEmpty()) {
				candidatos.add(torneo);
			}
		}
		listaTorneos.setElementos(candidatos);
		cargarInscritos();
	}

	private void cargarInscritos() {
		List<Equipo> inscritos = new ArrayList<>();
		Torneo torneo = listaTorneos.getSeleccionado();
		if (torneo != null) {
			for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
				inscritos.add(((InscripcionTorneoEquipo) inscripcion).getEquipo());
			}
		}
		listaInscritos.setElementos(inscritos);
	}

	private void retirar() {
		Torneo torneo = listaTorneos.getSeleccionado();
		Equipo equipo = listaInscritos.getSeleccionado();
		if (torneo == null || equipo == null) {
			mostrarError("Seleccione el torneo y el equipo a retirar.");
			return;
		}
		if (!confirmar("¿Retirar a " + equipo.getNombre() + " de \"" + torneo.getNombre() + "\"?")) {
			return;
		}
		ejecutar(() -> {
			club.retirarEquipoDeTorneo(torneo, equipo);
			mostrarMensaje("Equipo " + equipo.getNombre() + " retirado de \"" + torneo.getNombre()
					+ "\". Los cupos quedaron liberados.");
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(RETIRAR)) {
			retirar();
		}
	}
}
