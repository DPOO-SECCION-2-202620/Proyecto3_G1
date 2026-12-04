package InterfazGrafica.socio;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import Consola.FormatoTorneo;
import InterfazGrafica.principal.ListaElementos;
import InterfazGrafica.principal.PanelBase;
import InterfazGrafica.principal.Tema;
import NucleoSistema.ClubSeneca;
import Tienda_Cafeteria_Inventario.BonoDescuento;
import Tienda_Cafeteria_Inventario.Producto;
import Tienda_Cafeteria_Inventario.Rubro;
import Tienda_Cafeteria_Inventario.Venta;
import Usuarios.Socio;

@SuppressWarnings("serial")
public class PanelComprarConBono extends PanelBase implements ActionListener {

	private static final String LUGAR = "lugar";
	private static final String AGREGAR = "agregar";
	private static final String QUITAR = "quitar";
	private static final String COMPRAR = "comprar";

	private final Socio socio;
	private final JComboBox<String> comboBono;
	private final JComboBox<String> comboLugar;
	private final ListaElementos<Producto> listaProductos;
	private final ListaElementos<Producto> listaCarrito;
	private final JSpinner campoCantidad;
	private final JSpinner campoPropina;
	private final List<BonoDescuento> bonosDisponibles;
	private final Map<Producto, Integer> carrito;

	public PanelComprarConBono(ClubSeneca club, Socio socio) {
		super(club);
		this.socio = socio;
		this.bonosDisponibles = new ArrayList<>();
		this.carrito = new LinkedHashMap<>();
		comboBono = new JComboBox<>();
		comboLugar = new JComboBox<>(new String[] { "Tienda", "Cafetería" });
		listaProductos = new ListaElementos<>(producto -> producto.getNombre() + " - "
				+ FormatoTorneo.dinero(producto.getPrecio()) + " - disponibles: " + restantes(producto));
		listaCarrito = new ListaElementos<>(producto -> carrito.get(producto) + " x " + producto.getNombre());
		campoCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));
		campoPropina = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 1000000.0, 500.0));

		comboLugar.setActionCommand(LUGAR);
		comboLugar.addActionListener(this);

		JPanel opciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		opciones.add(new JLabel("Bono:"));
		opciones.add(comboBono);
		opciones.add(new JLabel("Dónde compra:"));
		opciones.add(comboLugar);

		JButton botonAgregar = Tema.tipoBoton(new JButton("Agregar al carrito"), Tema.BOTON_SECUNDARIO);
		JButton botonQuitar = Tema.tipoBoton(new JButton("Quitar del carrito"), Tema.BOTON_SECUNDARIO);
		JButton botonComprar = new JButton("Comprar");
		botonAgregar.setActionCommand(AGREGAR);
		botonAgregar.addActionListener(this);
		botonQuitar.setActionCommand(QUITAR);
		botonQuitar.addActionListener(this);
		botonComprar.setActionCommand(COMPRAR);
		botonComprar.addActionListener(this);

		JPanel listas = new JPanel(new GridLayout(1, 2, 8, 8));
		listas.add(conTitulo(listaProductos, "Productos (precio sin impuestos)"));
		listas.add(conTitulo(listaCarrito, "Carrito"));

		JPanel filaCarrito = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filaCarrito.add(new JLabel("Cantidad:"));
		filaCarrito.add(campoCantidad);
		filaCarrito.add(botonAgregar);
		filaCarrito.add(botonQuitar);
		JPanel filaCompra = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaCompra.add(new JLabel("Propina en pesos (solo cafetería):"));
		filaCompra.add(campoPropina);
		filaCompra.add(botonComprar);
		JPanel abajo = new JPanel(new GridLayout(2, 1));
		abajo.add(filaCarrito);
		abajo.add(filaCompra);

		cuerpo.add(opciones, BorderLayout.NORTH);
		cuerpo.add(listas, BorderLayout.CENTER);
		cuerpo.add(abajo, BorderLayout.SOUTH);
	}

	@Override
	public String getTitulo() {
		return "Comprar con bono";
	}

	@Override
	public String getDescripcion() {
		return "Usa un bono en la tienda o la cafetería.";
	}

	@Override
	public String getIcono() {
		return "carrito";
	}

	@Override
	public void actualizar() {
		bonosDisponibles.clear();
		comboBono.removeAllItems();
		for (BonoDescuento bono : socio.getBonos()) {
			if (!bono.estaUsado()) {
				bonosDisponibles.add(bono);
				comboBono.addItem(porcentaje(bono) + "% de descuento - torneo \"" + bono.getTorneoOrigen() + "\"");
			}
		}
		if (bonosDisponibles.isEmpty()) {
			comboBono.addItem("No tiene bonos de descuento disponibles");
		}
		carrito.clear();
		cargarProductos();
	}

	private Rubro rubroElegido() {
		if (comboLugar.getSelectedIndex() == 0) {
			return Rubro.TIENDA;
		}
		return Rubro.CAFETERIA;
	}

	private void cambiarLugar() {
		carrito.clear();
		cargarProductos();
	}

	private void cargarProductos() {
		listaProductos.setElementos(club.getProductosDisponibles(rubroElegido()));
		listaCarrito.setElementos(new ArrayList<>(carrito.keySet()));
		campoPropina.setEnabled(rubroElegido() == Rubro.CAFETERIA);
		if (rubroElegido() == Rubro.TIENDA) {
			campoPropina.setValue(0.0);
		}
	}

	private int restantes(Producto producto) {
		int enElCarrito = 0;
		if (carrito.containsKey(producto)) {
			enElCarrito = carrito.get(producto);
		}
		return producto.getCantidad() - enElCarrito;
	}

	private void agregar() {
		Producto producto = listaProductos.getSeleccionado();
		if (producto == null) {
			mostrarError("Seleccione un producto.");
			return;
		}
		int cantidad = (Integer) campoCantidad.getValue();
		if (cantidad > restantes(producto)) {
			mostrarError("Solo quedan " + restantes(producto) + " unidades disponibles de ese producto.");
			return;
		}
		if (carrito.containsKey(producto)) {
			carrito.put(producto, carrito.get(producto) + cantidad);
		} else {
			carrito.put(producto, cantidad);
		}
		cargarProductos();
	}

	private void quitar() {
		Producto producto = listaCarrito.getSeleccionado();
		if (producto != null) {
			carrito.remove(producto);
			cargarProductos();
		}
	}

	private void comprar() {
		if (bonosDisponibles.isEmpty()) {
			mostrarError("No tiene bonos de descuento disponibles.");
			return;
		}
		if (carrito.isEmpty()) {
			mostrarError("No eligió ningún producto.");
			return;
		}
		BonoDescuento bono = bonosDisponibles.get(comboBono.getSelectedIndex());
		Rubro rubro = rubroElegido();
		double propina = (Double) campoPropina.getValue();
		StringBuilder resumen = new StringBuilder("Resumen de la compra:\n");
		for (Map.Entry<Producto, Integer> linea : carrito.entrySet()) {
			resumen.append("  ").append(linea.getValue()).append(" x ").append(linea.getKey().getNombre()).append("\n");
		}
		resumen.append("\n¿Confirma la compra con el bono del ").append(porcentaje(bono)).append("%?");
		if (!confirmar(resumen.toString())) {
			return;
		}
		Map<Producto, Integer> productos = new LinkedHashMap<>(carrito);
		ejecutar(() -> {
			Venta venta = club.registrarVentaConBono(socio, productos, rubro, null, bono, propina);
			mostrarMensaje("Compra registrada. El bono del " + porcentaje(bono) + "% quedó usado.\nTotal pagado (con impuestos"
					+ (propina > 0 ? " y propina" : "") + "): " + FormatoTorneo.dinero(venta.getTotal())
					+ "\nPuntos de fidelidad ganados: " + venta.getPuntosGenerados());
		});
	}

	private long porcentaje(BonoDescuento bono) {
		return Math.round(bono.getPorcentaje() * 100);
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(LUGAR)) {
			cambiarLugar();
		} else if (comando.equals(AGREGAR)) {
			agregar();
		} else if (comando.equals(QUITAR)) {
			quitar();
		} else if (comando.equals(COMPRAR)) {
			comprar();
		}
	}
}
