package InterfazGrafica.principal;

import java.util.ArrayList;
import java.util.List;

import Consola.FormatoTorneo;
import NucleoSistema.ClubSeneca;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.Torneo;

@SuppressWarnings("serial")
public abstract class PanelTorneo extends PanelOpcion {

	protected PanelTorneo(ClubSeneca club) {
		super(club);
	}

	protected List<Torneo> torneosEn(EstadoTorneo estado) {
		List<Torneo> resultado = new ArrayList<>();
		for (Torneo torneo : club.getTorneos()) {
			if (torneo.getEstado() == estado) {
				resultado.add(torneo);
			}
		}
		return resultado;
	}

	protected static ListaElementos<Torneo> crearListaTorneos() {
		return new ListaElementos<>(torneo -> FormatoTorneo.linea(torneo));
	}
}
