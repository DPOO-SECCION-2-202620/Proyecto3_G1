package InterfazGrafica.empleado;

import java.util.ArrayList;
import java.util.List;

import InterfazGrafica.principal.PanelConsultarTorneos;
import InterfazGrafica.principal.PanelBase;
import InterfazGrafica.principal.VentanaPrincipal;
import InterfazGrafica.socio.PanelComprarConBono;
import InterfazGrafica.socio.PanelInscribirTorneo;
import InterfazGrafica.socio.PanelRetirarTorneo;
import InterfazGrafica.socio.PanelMisBonos;
import NucleoSistema.ClubSeneca;
import Usuarios.Empleado;
import Usuarios.Entrenador;

@SuppressWarnings("serial")
public class VentanaEmpleado extends VentanaPrincipal {

	public VentanaEmpleado(ClubSeneca club, Empleado empleado) {
		super(club, empleado, empleado instanceof Entrenador ? "Entrenador" : "Empleado");
	}

	@Override
	protected List<PanelBase> crearPaneles() {
		Empleado empleado = (Empleado) usuario;
		List<PanelBase> paneles = new ArrayList<>();
		if (empleado instanceof Entrenador) {
			paneles.add(new PanelVerificarMinimo(club));
			paneles.add(new PanelInscribirEquipoTorneo(club));
			paneles.add(new PanelRetirarEquipoTorneo(club));
		}
		paneles.add(new PanelInscribirTorneo(club, empleado));
		paneles.add(new PanelRetirarTorneo(club, empleado));
		paneles.add(new PanelConsultarTorneos(club));
		paneles.add(new PanelMisBonos(empleado));
		paneles.add(new PanelComprarConBono(club, empleado));
		return paneles;
	}
}
