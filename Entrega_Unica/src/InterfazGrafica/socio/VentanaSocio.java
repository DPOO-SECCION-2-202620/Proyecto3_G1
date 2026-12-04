package InterfazGrafica.socio;

import java.util.ArrayList;
import java.util.List;

import InterfazGrafica.principal.PanelConsultarTorneos;
import InterfazGrafica.principal.PanelBase;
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
	protected List<PanelBase> crearPaneles() {
		List<PanelBase> paneles = new ArrayList<>();
		if (usuario instanceof ParticipanteExterno) {
			ParticipanteExterno externo = (ParticipanteExterno) usuario;
			paneles.add(new PanelInscribirTorneo(club, externo));
			paneles.add(new PanelRetirarTorneo(club, externo));
			paneles.add(new PanelConsultarTorneos(club));
			paneles.add(new PanelMisBonos(externo));
			return paneles;
		}
		Socio socio = (Socio) usuario;
		paneles.add(new PanelInscribirEquipo(club, socio));
		paneles.add(new PanelInscribirTorneo(club, socio));
		paneles.add(new PanelRetirarTorneo(club, socio));
		paneles.add(new PanelConsultarTorneos(club));
		paneles.add(new PanelMisBonos(socio));
		paneles.add(new PanelComprarConBono(club, socio));
		return paneles;
	}
}
