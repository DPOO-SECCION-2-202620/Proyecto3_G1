package InterfazGrafica.administrador;

import java.util.ArrayList;
import java.util.List;

import InterfazGrafica.principal.PanelBase;
import InterfazGrafica.principal.PanelConsultarTorneos;
import InterfazGrafica.principal.VentanaPrincipal;
import NucleoSistema.ClubSeneca;
import Usuarios.Administrador;

@SuppressWarnings("serial")
public class VentanaAdministrador extends VentanaPrincipal {

	public VentanaAdministrador(ClubSeneca club, Administrador administrador) {
		super(club, administrador, "Administrador");
	}

	@Override
	protected List<PanelBase> crearPaneles() {
		Administrador administrador = (Administrador) usuario;
		List<PanelBase> paneles = new ArrayList<>();
		paneles.add(new PanelSolicitudesTurno(club, administrador));
		paneles.add(new PanelRegistrarExterno(club));
		paneles.add(new PanelCrearTorneo(club));
		paneles.add(new PanelIniciarTorneo(club));
		paneles.add(new PanelRegistrarGanador(club));
		paneles.add(new PanelConsultarTorneos(club));
		paneles.add(new PanelGraficas(club));
		return paneles;
	}
}
