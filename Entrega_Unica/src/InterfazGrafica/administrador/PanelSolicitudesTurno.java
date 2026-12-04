package InterfazGrafica.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JPanel;

import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelBase;
import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;
import TurnosEmpleados.SolicitudCambioTurno;
import TurnosEmpleados.Turno;
import Usuarios.Administrador;
import Usuarios.Entrenador;

@SuppressWarnings("serial")
public class PanelSolicitudesTurno extends PanelBase implements ActionListener {

	private static final String APROBAR = "aprobar";
	private static final String RECHAZAR = "rechazar";

	private final Administrador administrador;
	private final ListaElementos<SolicitudCambioTurno> listaSolicitudes;

	public PanelSolicitudesTurno(ClubSeneca club, Administrador administrador) {
		super(club);
		this.administrador = administrador;
		listaSolicitudes = new ListaElementos<>(solicitud -> describir(solicitud));

		JButton botonAprobar = new JButton("Aprobar");
		JButton botonRechazar = Tema.tipoBoton(new JButton("Rechazar"), Tema.BOTON_SECUNDARIO);
		botonAprobar.setActionCommand(APROBAR);
		botonAprobar.addActionListener(this);
		botonRechazar.setActionCommand(RECHAZAR);
		botonRechazar.addActionListener(this);
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		botones.add(botonAprobar);
		botones.add(botonRechazar);

		cuerpo.add(conTitulo(listaSolicitudes, "Solicitudes pendientes"), BorderLayout.CENTER);
		cuerpo.add(botones, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Solicitudes de cambio de turno";
	}

	@Override
	public String getDescripcion() {
		return "Aprueba o rechaza cambios de turno de los empleados.";
	}

	@Override
	public String getIcono() {
		return "cambio";
	}

	@Override
	public void actualizar() {
		listaSolicitudes.setElementos(club.getSolicitudesPendientes());
	}

	private void resolver(boolean aprobar) {
		SolicitudCambioTurno solicitud = listaSolicitudes.getSeleccionado();
		if (solicitud == null) {
			mostrarError("Seleccione una solicitud.");
			return;
		}
		ejecutar(() -> {
			administrador.resolverSolicitudTurno(solicitud, aprobar);
			if (aprobar) {
				mostrarMensaje("Solicitud aprobada. " + solicitud.getSolicitante().getNombre() + " pasa de "
						+ describirTurno(solicitud.getTurnoActual()) + " a " + describirTurno(solicitud.getTurnoNuevo())
						+ ".");
			} else {
				mostrarMensaje("Solicitud rechazada.");
			}
		});
	}

	private String describir(SolicitudCambioTurno solicitud) {
		String cargo = "Fisioterapeuta";
		if (solicitud.getSolicitante() instanceof Entrenador) {
			cargo = "Entrenador";
		}
		return solicitud.getSolicitante().getNombre() + " (" + cargo + "): "
				+ describirTurno(solicitud.getTurnoActual()) + " -> " + describirTurno(solicitud.getTurnoNuevo());
	}

	private String describirTurno(Turno turno) {
		return turno.getDiaSemana() + " " + turno.getHoraInicio() + "-" + turno.getHoraFinal();
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(APROBAR)) {
			resolver(true);
		} else if (comando.equals(RECHAZAR)) {
			resolver(false);
		}
	}
}
