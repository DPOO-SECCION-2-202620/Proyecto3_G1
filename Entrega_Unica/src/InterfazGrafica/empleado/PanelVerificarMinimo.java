package InterfazGrafica.empleado;

import java.awt.GridLayout;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JTextArea;

import DeportesConjunto_Competencias.Equipo;
import DeportesConjunto_Competencias.InscripcionEquipo;
import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelBase;
import NucleoSistema.ClubSeneca;

@SuppressWarnings("serial")
public class PanelVerificarMinimo extends PanelBase {

	private final ListaElementos<Equipo> listaEquipos;
	private final JTextArea areaDisponibilidad;

	public PanelVerificarMinimo(ClubSeneca club) {
		super(club);
		listaEquipos = new ListaElementos<>(equipo -> equipo.getNombre() + " (" + equipo.getDeporte().getNombre()
				+ ", " + equipo.getCategoria() + ") - " + equipo.getInscripciones().size() + " inscritos");
		areaDisponibilidad = crearAreaTexto();
		listaEquipos.alCambiarSeleccion(() -> mostrarDisponibilidad());

		JPanel centro = new JPanel(new GridLayout(2, 1, 8, 8));
		centro.add(conTitulo(listaEquipos, "Equipos"));
		centro.add(conTitulo(areaDisponibilidad, "Disponibilidad"));
		cuerpo.add(centro);
	}

	@Override
	public String getTitulo() {
		return "Verificar mínimo de jugadores";
	}

	@Override
	public String getDescripcion() {
		return "Revisa si un equipo tiene jugadores habilitados suficientes.";
	}

	@Override
	public String getIcono() {
		return "verificar";
	}

	@Override
	public void actualizar() {
		listaEquipos.setElementos(club.getEquipos());
		areaDisponibilidad.setText(listaEquipos.estaVacia() ? "No hay equipos registrados." : "Seleccione un equipo.");
	}

	private void mostrarDisponibilidad() {
		Equipo equipo = listaEquipos.getSeleccionado();
		if (equipo == null) {
			return;
		}
		int habilitados = equipo.contarJugadoresHabilitados();
		int minimo = equipo.getDeporte().getMinimoJugadores();
		StringBuilder texto = new StringBuilder("--- Disponibilidad de " + equipo.getNombre() + " ---\n");
		texto.append("Jugadores habilitados: ").append(habilitados).append(" (mínimo requerido: ").append(minimo)
				.append(")\n");
		if (equipo.puedeJugar()) {
			texto.append("El partido PUEDE disputarse.\n");
		} else {
			texto.append("El partido NO puede jugarse: faltan ").append(minimo - habilitados)
					.append(" jugador(es) habilitado(s).\n");
		}
		List<InscripcionEquipo> noDisponibles = equipo.getInscripcionesSuspendidas();
		if (!noDisponibles.isEmpty()) {
			texto.append("Jugadores no disponibles:\n");
			for (InscripcionEquipo inscripcion : noDisponibles) {
				texto.append("  - ").append(inscripcion.getJugador().getNombre()).append(" (dorsal ")
						.append(inscripcion.getNumeroCamiseta()).append("): suspendido (sanción vigente)\n");
			}
		}
		areaDisponibilidad.setText(texto.toString());
	}
}
