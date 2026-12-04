package InterfazGrafica.administrador;

import java.util.ArrayList;
import java.util.List;

import InterfazGrafica.graficas.PanelGraficaEstadisticas;
import InterfazGrafica.graficas.PanelGraficaOcupacion;
import InterfazGrafica.graficas.PanelGraficaRanking;
import InterfazGrafica.graficas.PanelGraficaResultados;
import InterfazGrafica.principal.PanelConsultarTorneos;
import InterfazGrafica.principal.PanelOpcion;
import InterfazGrafica.principal.VentanaPrincipal;
import NucleoSistema.ClubSeneca;
import Usuarios.Administrador;

@SuppressWarnings("serial")
public class VentanaAdministrador extends VentanaPrincipal {

	public VentanaAdministrador(ClubSeneca club, Administrador administrador) {
		super(club, administrador, "Administrador");
	}

	@Override
	protected List<PanelOpcion> crearPaneles() {
		Administrador administrador = (Administrador) usuario;
		List<PanelOpcion> paneles = new ArrayList<>();
		paneles.add(new PanelRevisarSolicitudesTurno(club, administrador));
		paneles.add(new PanelRegistrarParticipanteExterno(club));
		paneles.add(new PanelCrearTorneo(club));
		paneles.add(new PanelIniciarTorneo(club));
		paneles.add(new PanelRegistrarGanadorTorneo(club));
		paneles.add(new PanelCorregirGanadorTorneo(club));
		paneles.add(new PanelConsultarTorneos(club));
		paneles.add(new PanelGraficaResultados(club));
		paneles.add(new PanelGraficaEstadisticas(club));
		paneles.add(new PanelGraficaRanking(club));
		paneles.add(new PanelGraficaOcupacion(club));
		return paneles;
	}
}
