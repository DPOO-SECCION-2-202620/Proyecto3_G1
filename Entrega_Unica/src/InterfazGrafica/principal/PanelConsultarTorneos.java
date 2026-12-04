package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;

import NucleoSistema.ClubSeneca;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.Torneo;

@SuppressWarnings("serial")
public class PanelConsultarTorneos extends PanelTorneo implements ActionListener {

	private static final String FILTRO = "filtro";

	private static final String[] FILTROS = { "Todos", "Inscripciones abiertas", "En curso", "Finalizados" };

	private final JComboBox<String> comboFiltro;
	private final ListaElementos<Torneo> listaTorneos;
	private final JTextArea areaDetalle;

	public PanelConsultarTorneos(ClubSeneca club) {
		super(club);
		comboFiltro = new JComboBox<>(FILTROS);
		listaTorneos = crearListaTorneos();
		areaDetalle = crearAreaTexto();

		comboFiltro.setActionCommand(FILTRO);
		comboFiltro.addActionListener(this);
		listaTorneos.alCambiarSeleccion(() -> mostrarDetalle());

		JPanel filtro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filtro.add(new JLabel("Mostrar:"));
		filtro.add(comboFiltro);

		JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT, conTitulo(listaTorneos, "Torneos"),
				conTitulo(areaDetalle, "Estado e historial"));
		division.setResizeWeight(0.35);
		cuerpo.add(filtro, BorderLayout.NORTH);
		cuerpo.add(division, BorderLayout.CENTER);
	}

	@Override
	public String getTitulo() {
		return "Consultar torneos";
	}

	@Override
	public String getDescripcion() {
		return "Estado, cuadro, resultados y premios de cada torneo.";
	}

	@Override
	public String getIcono() {
		return "lista";
	}

	@Override
	public void actualizar() {
		EstadoTorneo filtro = null;
		switch (comboFiltro.getSelectedIndex()) {
		case 1:
			filtro = EstadoTorneo.INSCRIPCIONES_ABIERTAS;
			break;
		case 2:
			filtro = EstadoTorneo.EN_CURSO;
			break;
		case 3:
			filtro = EstadoTorneo.FINALIZADO;
			break;
		default:
			filtro = null;
		}
		List<Torneo> torneos = new ArrayList<>();
		for (Torneo torneo : club.getTorneos()) {
			if (filtro == null || torneo.getEstado() == filtro) {
				torneos.add(torneo);
			}
		}
		listaTorneos.setElementos(torneos);
		if (torneos.isEmpty()) {
			areaDetalle.setText("No hay torneos con ese estado.");
		} else {
			areaDetalle.setText("Seleccione un torneo para ver su historial.");
		}
	}

	private void mostrarDetalle() {
		Torneo torneo = listaTorneos.getSeleccionado();
		if (torneo != null) {
			areaDetalle.setText(TextoTorneo.detalle(torneo));
			areaDetalle.setCaretPosition(0);
		}
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(FILTRO)) {
			actualizar();
		}
	}
}
