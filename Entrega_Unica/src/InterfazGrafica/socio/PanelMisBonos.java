package InterfazGrafica.socio;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import InterfazGrafica.principal.PanelBase;
import Tienda_Cafeteria_Inventario.BonoDescuento;
import TorneosInternos.JugadorTorneo;

@SuppressWarnings("serial")
public class PanelMisBonos extends PanelBase {

	private final JugadorTorneo jugador;
	private final DefaultTableModel modeloTabla;
	private final JLabel etiquetaVacio;

	public PanelMisBonos(JugadorTorneo jugador) {
		super(null);
		this.jugador = jugador;
		modeloTabla = new DefaultTableModel(new String[] { "Descuento", "Torneo de origen", "Estado" }, 0) {
			@Override
			public boolean isCellEditable(int fila, int columna) {
				return false;
			}
		};
		JTable tabla = new JTable(modeloTabla);
		etiquetaVacio = new JLabel("Redimibles en la tienda o la cafetería; no acumulables con otros descuentos.");
		cuerpo.add(etiquetaVacio, BorderLayout.NORTH);
		cuerpo.add(new JScrollPane(tabla), BorderLayout.CENTER);
	}

	@Override
	public String getTitulo() {
		return "Mis bonos";
	}

	@Override
	public String getDescripcion() {
		return "Bonos de descuento que ganaste en torneos recreativos.";
	}

	@Override
	public String getIcono() {
		return "bono";
	}

	@Override
	public void actualizar() {
		modeloTabla.setRowCount(0);
		List<BonoDescuento> bonos = jugador.getBonos();
		for (BonoDescuento bono : bonos) {
			modeloTabla.addRow(new Object[] { Math.round(bono.getPorcentaje() * 100) + "%", bono.getTorneoOrigen(),
					bono.estaUsado() ? "Usado" : "Disponible" });
		}
		if (bonos.isEmpty()) {
			etiquetaVacio.setText("Todavía no ha ganado bonos de descuento.");
		} else {
			etiquetaVacio.setText("Redimibles en la tienda o la cafetería; no acumulables con otros descuentos.");
		}
	}
}
