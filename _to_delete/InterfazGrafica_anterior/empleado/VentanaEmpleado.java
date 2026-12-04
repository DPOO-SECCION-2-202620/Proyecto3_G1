package InterfazGrafica.empleado;

import java.util.ArrayList;
import java.util.List;

import InterfazGrafica.principal.PanelConsultarTorneos;
import InterfazGrafica.principal.PanelOpcion;
import InterfazGrafica.principal.VentanaPrincipal;
import InterfazGrafica.socio.PanelComprarConBono;
import InterfazGrafica.socio.PanelInscribirseTorneo;
import InterfazGrafica.socio.PanelRetirarseTorneo;
import InterfazGrafica.socio.PanelVerBonos;
import NucleoSistema.ClubSeneca;
import Usuarios.Empleado;
import Usuarios.Entrenador;

@SuppressWarnings("serial")
public class VentanaEmpleado extends VentanaPrincipal {

	public VentanaEmpleado(ClubSeneca club, Empleado empleado) {
		super(club, empleado, empleado instanceof Entrenador ? "Entrenador" : "Empleado");
	}

	@Override
	protected List<PanelOpcion> crearPaneles() {
		Empleado empleado = (Empleado) usuario;
		List<PanelOpcion> paneles = new ArrayList<>();
		if (empleado instanceof Entrenador) {
			paneles.add(new PanelVerificarMinimoJugadores(club));
			paneles.add(new PanelInscribirEquipoTorneo(club));
			paneles.add(new PanelRetirarEquipoTorneo(club));
		}
		paneles.add(new PanelInscribirseTorneo(club, empleado));
		paneles.add(new PanelRetirarseTorneo(club, empleado));
		paneles.add(new PanelConsultarTorneos(club));
		paneles.add(new PanelVerBonos(empleado));
		paneles.add(new PanelComprarConBono(club, empleado));
		return paneles;
	}
}
