package InterfazGrafica.socio;

import java.util.ArrayList;
import java.util.List;

import InterfazGrafica.principal.PanelConsultarTorneos;
import InterfazGrafica.principal.PanelOpcion;
import InterfazGrafica.principal.VentanaPrincipal;
import NucleoSistema.ClubSeneca;
import Usuarios.ParticipanteExterno;
import Usuarios.Socio;
import Usuarios.Usuario;

@SuppressWarnings("serial")
public class VentanaSocio extends VentanaPrincipal {

	public VentanaSocio(ClubSeneca club, Usuario usuario) {
		super(club, usuario, usuario instanceof ParticipanteExterno ? "Jugador externo" : "Socio");
	}

	@Override
	protected List<PanelOpcion> crearPaneles() {
		List<PanelOpcion> paneles = new ArrayList<>();
		if (usuario instanceof ParticipanteExterno) {
			ParticipanteExterno externo = (ParticipanteExterno) usuario;
			paneles.add(new PanelInscribirseTorneo(club, externo));
			paneles.add(new PanelRetirarseTorneo(club, externo));
			paneles.add(new PanelConsultarTorneos(club));
			paneles.add(new PanelVerBonos(externo));
			return paneles;
		}
		Socio socio = (Socio) usuario;
		paneles.add(new PanelInscribirseEnEquipo(club, socio));
		paneles.add(new PanelInscribirseTorneo(club, socio));
		paneles.add(new PanelRetirarseTorneo(club, socio));
		paneles.add(new PanelConsultarTorneos(club));
		paneles.add(new PanelVerBonos(socio));
		paneles.add(new PanelComprarConBono(club, socio));
		return paneles;
	}
}
