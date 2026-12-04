package InterfazGrafica.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;

import InterfazGrafica.principal.PanelCuadro;
import InterfazGrafica.principal.PanelTorneo;
import InterfazGrafica.principal.TextoTorneo;
import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;
import TorneosInternos.Encuentro;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.InscripcionTorneo;
import TorneosInternos.Torneo;

// Registra o corrige el ganador de un encuentro eligiéndolo en el cuadro del torneo.
@SuppressWarnings("serial")
public class PanelRegistrarGanador extends PanelTorneo implements ActionListener {

	private static final String TORNEO = "torneo";
	private static final String REGISTRAR = "registrar";
	private static final String CORREGIR = "corregir";

	private final JComboBox<String> cmbTorneo;
	private final PanelCuadro cuadro;
	private final JComboBox<String> cmbGanador;
	private final JButton btnRegistrar;
	private final JButton btnCorregir;
	private final JTextArea areaResultado;
	private final List<Torneo> torneosEnCurso;
	private final List<InscripcionTorneo> candidatos;

	public PanelRegistrarGanador(ClubSeneca club) {
		super(club);
		torneosEnCurso = new ArrayList<>();
		candidatos = new ArrayList<>();
		cmbTorneo = new JComboBox<>();
		cuadro = new PanelCuadro();
		cmbGanador = new JComboBox<>();
		btnRegistrar = new JButton("Registrar ganador");
		btnCorregir = Tema.tipoBoton(new JButton("Corregir ganador"), Tema.BOTON_SECUNDARIO);
		areaResultado = crearAreaTexto();
		cmbTorneo.setActionCommand(TORNEO);
		cmbTorneo.addActionListener(this);
		btnRegistrar.setActionCommand(REGISTRAR);
		btnRegistrar.addActionListener(this);
		btnCorregir.setActionCommand(CORREGIR);
		btnCorregir.addActionListener(this);
		cuadro.alSeleccionarEncuentro(() -> seleccionarEncuentro(cuadro.getSeleccionado()));

		JPanel arriba = new JPanel(new FlowLayout(FlowLayout.LEFT));
		arriba.add(new JLabel("Torneo en curso:"));
		arriba.add(cmbTorneo);
		JPanel abajo = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		abajo.add(new JLabel("Ganador:"));
		abajo.add(cmbGanador);
		abajo.add(btnRegistrar);
		abajo.add(btnCorregir);

		JSplitPane division = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
				conTitulo(cuadro, "Cuadro del torneo (haga clic en un encuentro)"), new JScrollPane(areaResultado));
		division.setResizeWeight(0.75);
		cuerpo.add(arriba, BorderLayout.NORTH);
		cuerpo.add(division, BorderLayout.CENTER);
		cuerpo.add(abajo, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Registrar o corregir ganador";
	}

	@Override
	public String getDescripcion() {
		return "Cuadro del torneo con sus encuentros.";
	}

	@Override
	public String getIcono() {
		return "cuadro";
	}

	@Override
	public void actualizar() {
		cargarTorneosEnCurso();
	}

	public void cargarTorneosEnCurso() {
		Torneo anterior = torneoElegido();
		torneosEnCurso.clear();
		torneosEnCurso.addAll(torneosEn(EstadoTorneo.EN_CURSO));
		cmbTorneo.removeAllItems();
		for (Torneo torneo : torneosEnCurso) {
			cmbTorneo.addItem(torneo.getNombre());
		}
		if (anterior != null && torneosEnCurso.contains(anterior)) {
			cmbTorneo.setSelectedIndex(torneosEnCurso.indexOf(anterior));
		}
		cuadro.setTorneo(torneoElegido());
		seleccionarEncuentro(null);
	}

	private Torneo torneoElegido() {
		int indice = cmbTorneo.getSelectedIndex();
		if (indice < 0 || indice >= torneosEnCurso.size()) {
			return null;
		}
		return torneosEnCurso.get(indice);
	}

	public void seleccionarEncuentro(Encuentro encuentro) {
		cuadro.seleccionar(encuentro);
		candidatos.clear();
		cmbGanador.removeAllItems();
		boolean completo = encuentro != null && encuentro.getParticipanteA() != null
				&& encuentro.getParticipanteB() != null;
		if (completo) {
			candidatos.add(encuentro.getParticipanteA());
			candidatos.add(encuentro.getParticipanteB());
			cmbGanador.addItem(encuentro.getParticipanteA().getNombre());
			cmbGanador.addItem(encuentro.getParticipanteB().getNombre());
		}
		btnRegistrar.setEnabled(completo && !encuentro.tieneGanador());
		cmbGanador.setEnabled(completo && !encuentro.tieneGanador());
		btnCorregir.setEnabled(completo && encuentro.tieneGanador());
	}

	private void registrar() {
		Torneo torneo = torneoElegido();
		Encuentro encuentro = cuadro.getSeleccionado();
		if (torneo == null || encuentro == null || cmbGanador.getSelectedIndex() < 0) {
			mostrarError("Seleccione el torneo, el encuentro y el ganador.");
			return;
		}
		InscripcionTorneo ganador = candidatos.get(cmbGanador.getSelectedIndex());
		ejecutar(() -> {
			int rondaAntes = torneo.getRondaActual();
			club.registrarGanadorTorneo(torneo, encuentro, ganador);
			StringBuilder texto = new StringBuilder("Ganador registrado: " + ganador.getNombre() + "\n");
			if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
				texto.append("\nEl torneo terminó. Campeón: ").append(ganador.getNombre()).append("\n");
				texto.append(TextoTorneo.premios(torneo));
			} else if (torneo.getRondaActual() > rondaAntes) {
				texto.append("Ronda completa. Empieza la ronda ").append(torneo.getRondaActual()).append(".\n");
			}
			areaResultado.setText(texto.toString());
			mostrarMensaje("Ganador registrado: " + ganador.getNombre());
		});
	}

	private void corregir() {
		Torneo torneo = torneoElegido();
		Encuentro encuentro = cuadro.getSeleccionado();
		if (torneo == null || encuentro == null || !encuentro.tieneGanador()) {
			mostrarError("Seleccione un encuentro que ya tenga ganador.");
			return;
		}
		InscripcionTorneo nuevoGanador = encuentro.getPerdedor();
		if (!confirmar("¿Cambiar el ganador de " + encuentro.getGanador().getNombre() + " a "
				+ nuevoGanador.getNombre() + "?")) {
			return;
		}
		ejecutar(() -> {
			club.corregirGanadorTorneo(torneo, encuentro, nuevoGanador);
			mostrarMensaje("Ganador corregido: " + nuevoGanador.getNombre()
					+ ". Si ya estaba en la ronda siguiente, ocupa el lugar del ganador anterior.");
		});
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(TORNEO)) {
			cuadro.setTorneo(torneoElegido());
			seleccionarEncuentro(null);
		} else if (comando.equals(REGISTRAR)) {
			registrar();
		} else if (comando.equals(CORREGIR)) {
			corregir();
		}
	}
}
