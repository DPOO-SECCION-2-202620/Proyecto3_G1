package InterfazGrafica.principal;

import java.util.List;

import Consola.FormatoTorneo;
import Tienda_Cafeteria_Inventario.BonoDescuento;
import TorneosInternos.EstadoTorneo;
import TorneosInternos.InscripcionTorneo;
import TorneosInternos.PremiacionCompetitiva;
import TorneosInternos.PremioEntregado;
import TorneosInternos.Torneo;

public final class TextoTorneo {

	private TextoTorneo() {
	}

	public static String detalle(Torneo torneo) {
		StringBuilder texto = new StringBuilder();
		texto.append("=== ").append(torneo.getNombre()).append(" ===\n");
		texto.append("Deporte/disciplina: ").append(torneo.getDescripcion()).append("\n");
		if (torneo.esCompetitivo()) {
			double tarifa = ((PremiacionCompetitiva) torneo.getPremiacion()).getTarifaBase();
			texto.append("Tipo: Competitivo (tarifa por jugador: ").append(FormatoTorneo.dinero(tarifa))
					.append(", premio en efectivo)\n");
			texto.append("Total recaudado: ").append(FormatoTorneo.dinero(torneo.getRecaudado())).append("\n");
		} else {
			texto.append("Tipo: Recreativo (sin costo, premio: bono de descuento)\n");
		}
		texto.append("Estado: ").append(FormatoTorneo.estado(torneo.getEstado())).append("\n");
		texto.append("Fecha de inicio: ").append(torneo.getFechaInicio()).append(" | límite cupos preferenciales: ")
				.append(torneo.getFechaLimitePreferencial()).append("\n");
		texto.append("Cupos: ").append(torneo.getInscripciones().size()).append(" ocupados de ")
				.append(torneo.getCupos()).append(" (preferenciales libres: ")
				.append(torneo.getCuposPreferencialesLibres()).append(" de ").append(torneo.getCuposPreferenciales())
				.append(")\n");

		texto.append("\nParticipantes:\n");
		if (torneo.getInscripciones().isEmpty()) {
			texto.append("  (ninguno)\n");
		}
		int numero = 1;
		for (InscripcionTorneo inscripcion : torneo.getInscripciones()) {
			texto.append("  ").append(numero).append(". ").append(inscripcion.getNombre());
			if (inscripcion.esPreferencial()) {
				texto.append(" [cupo preferencial]");
			}
			if (torneo.esCompetitivo()) {
				texto.append(" - inscripción: ").append(FormatoTorneo.dinero(inscripcion.getMontoPagado()));
			}
			texto.append("\n");
			numero++;
		}

		texto.append("\nEncuentros:\n");
		texto.append(encuentros(torneo));

		if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
			texto.append("\nPosiciones finales:\n");
			List<InscripcionTorneo> posiciones = torneo.getPosiciones();
			for (int i = 0; i < posiciones.size(); i++) {
				texto.append("  ").append(i + 1).append(". ").append(posiciones.get(i).getNombre()).append("\n");
			}
			texto.append("\n").append(premios(torneo));
		}
		return texto.toString();
	}

	public static String encuentros(Torneo torneo) {
		if (torneo.getEncuentros().isEmpty()) {
			return "  (aún no se han programado)\n";
		}
		StringBuilder texto = new StringBuilder();
		for (Object encuentro : torneo.getEncuentros()) {
			texto.append("  ").append(encuentro).append("\n");
		}
		return texto.toString();
	}

	public static String premios(Torneo torneo) {
		StringBuilder texto = new StringBuilder("Premios entregados:\n");
		for (PremioEntregado premio : torneo.getPremios()) {
			String detalle;
			BonoDescuento bono = premio.getBono();
			if (bono != null) {
				detalle = "bono de descuento del " + Math.round(bono.getPorcentaje() * 100) + "%";
			} else if (premio.getJugador().esEmpleado()) {
				detalle = "sin premio en efectivo (empleado)";
			} else {
				detalle = FormatoTorneo.dinero(premio.getMontoEfectivo()) + " en efectivo";
			}
			texto.append("  Puesto ").append(premio.getPuesto()).append(": ").append(premio.getJugador().getNombre())
					.append(" - ").append(detalle).append("\n");
		}
		return texto.toString();
	}
}
