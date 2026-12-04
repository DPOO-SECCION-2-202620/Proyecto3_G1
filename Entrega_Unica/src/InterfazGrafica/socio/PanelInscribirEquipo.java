package InterfazGrafica.socio;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import Consola.PosicionesDeporte;
import DeportesConjunto_Competencias.Equipo;
import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelBase;
import NucleoSistema.ClubSeneca;
import Usuarios.Socio;

@SuppressWarnings("serial")
public class PanelInscribirEquipo extends PanelBase implements ActionListener {

	private static final String INSCRIBIRME = "inscribirme";

	private final Socio socio;
	private final ListaElementos<Equipo> listaEquipos;
	private final JComboBox<String> comboPosicion;
	private final JSpinner campoDorsal;

	public PanelInscribirEquipo(ClubSeneca club, Socio socio) {
		super(club);
		this.socio = socio;
		listaEquipos = new ListaElementos<>(equipo -> equipo.getNombre() + " (" + equipo.getDeporte().getNombre()
				+ ", " + equipo.getCategoria() + ") - cupos libres: "
				+ (equipo.getCupoMaximo() - equipo.getInscripciones().size()));
		comboPosicion = new JComboBox<>();
		campoDorsal = new JSpinner(new SpinnerNumberModel(10, 1, 99, 1));
		listaEquipos.alCambiarSeleccion(() -> cargarPosiciones());

		JButton botonInscribirme = new JButton("Inscribirme");
		botonInscribirme.setActionCommand(INSCRIBIRME);
		botonInscribirme.addActionListener(this);
		JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		abajo.add(new JLabel("Posición:"));
		abajo.add(comboPosicion);
		abajo.add(new JLabel("Número de camiseta:"));
		abajo.add(campoDorsal);
		abajo.add(botonInscribirme);

		cuerpo.add(conTitulo(listaEquipos, "Equipos"), BorderLayout.CENTER);
		cuerpo.add(abajo, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Inscribirme en un equipo";
	}

	@Override
	public String getDescripcion() {
		return "Únete a un equipo de fútbol, baloncesto o voleibol de tu categoría.";
	}

	@Override
	public String getIcono() {
		return "equipo";
	}

	@Override
	public void actualizar() {
		listaEquipos.setElementos(club.getEquipos());
		cargarPosiciones();
	}

	private void cargarPosiciones() {
		comboPosicion.removeAllItems();
		Equipo equipo = listaEquipos.getSeleccionado();
		if (equipo == null) {
			return;
		}
		List<String> posiciones = PosicionesDeporte.de(equipo.getDeporte().getNombre());
		comboPosicion.setEditable(posiciones.isEmpty());
		for (String posicion : posiciones) {
			comboPosicion.addItem(posicion);
		}
	}

	private void inscribirme() {
		Equipo equipo = listaEquipos.getSeleccionado();
		if (equipo == null) {
			mostrarError("Seleccione un equipo.");
			return;
		}
		Object elegida = comboPosicion.getSelectedItem();
		if (elegida == null || elegida.toString().isBlank()) {
			mostrarError("Indique la posición.");
			return;
		}
		String posicion = elegida.toString().trim();
		int dorsal = (Integer) campoDorsal.getValue();
		ejecutar(() -> {
			club.inscribirJugador(socio, equipo, posicion, dorsal);
			int cuposLibres = equipo.getCupoMaximo() - equipo.getInscripciones().size();
			mostrarMensaje("Inscripción registrada: " + socio.getNombre() + " en " + equipo.getNombre() + " como "
					+ posicion + ", camiseta " + dorsal + ".\nCupos libres que quedan: " + cuposLibres);
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(INSCRIBIRME)) {
			inscribirme();
		}
	}
}
