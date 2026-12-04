package InterfazGrafica.principal;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.ListSelectionModel;

@SuppressWarnings("serial")
public class ListaElementos<T> extends JList<String> {

	private final Function<T, String> descripcion;
	private final DefaultListModel<String> modelo;
	private List<T> elementos;

	public ListaElementos(Function<T, String> descripcion) {
		this.descripcion = descripcion;
		this.modelo = new DefaultListModel<>();
		this.elementos = new ArrayList<>();
		setModel(modelo);
		setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
	}

	public void setElementos(List<T> nuevos) {
		T seleccionado = getSeleccionado();
		elementos = new ArrayList<>(nuevos);
		modelo.clear();
		for (T elemento : elementos) {
			modelo.addElement(descripcion.apply(elemento));
		}
		if (seleccionado != null && elementos.contains(seleccionado)) {
			setSelectedIndex(elementos.indexOf(seleccionado));
		}
	}

	public T getSeleccionado() {
		int indice = getSelectedIndex();
		if (indice < 0 || indice >= elementos.size()) {
			return null;
		}
		return elementos.get(indice);
	}

	public boolean estaVacia() {
		return elementos.isEmpty();
	}

	public void alCambiarSeleccion(Runnable accion) {
		addListSelectionListener(evento -> {
			if (!evento.getValueIsAdjusting()) {
				accion.run();
			}
		});
	}
}
