package InterfazGrafica.principal;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.YearMonth;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Calendario pequeño para elegir una fecha con clics en lugar de escribirla.
@SuppressWarnings("serial")
public class SelectorFecha extends JPanel implements ActionListener {

	private static final String ANTERIOR = "anterior";
	private static final String SIGUIENTE = "siguiente";
	private static final String DIA = "dia";
	private static final String[] MESES = { "enero", "febrero", "marzo", "abril", "mayo", "junio", "julio", "agosto",
			"septiembre", "octubre", "noviembre", "diciembre" };
	private static final String[] DIAS_SEMANA = { "L", "M", "X", "J", "V", "S", "D" };

	private YearMonth mesActual;
	private LocalDate fechaElegida;
	private final JLabel lblMes;
	private final JPanel panelDias;

	public SelectorFecha(LocalDate fechaInicial) {
		super(new BorderLayout(2, 2));
		this.fechaElegida = fechaInicial;
		this.mesActual = YearMonth.from(fechaInicial);
		JButton btnAnterior = new JButton("<");
		JButton btnSiguiente = new JButton(">");
		Tema.estilizarBoton(Tema.tipoBoton(btnAnterior, Tema.BOTON_ENLACE));
		Tema.estilizarBoton(Tema.tipoBoton(btnSiguiente, Tema.BOTON_ENLACE));
		btnAnterior.setText("‹");
		btnSiguiente.setText("›");
		btnAnterior.setActionCommand(ANTERIOR);
		btnAnterior.addActionListener(this);
		btnSiguiente.setActionCommand(SIGUIENTE);
		btnSiguiente.addActionListener(this);
		lblMes = new JLabel("", SwingConstants.CENTER);
		lblMes.setFont(Tema.fuente(Font.BOLD, 14f));
		JPanel cabecera = new JPanel(new BorderLayout());
		cabecera.add(btnAnterior, BorderLayout.WEST);
		cabecera.add(lblMes, BorderLayout.CENTER);
		cabecera.add(btnSiguiente, BorderLayout.EAST);
		panelDias = new JPanel(new GridLayout(0, 7, 1, 1));
		add(cabecera, BorderLayout.NORTH);
		add(panelDias, BorderLayout.CENTER);
		mostrarMes(mesActual);
	}

	public void mostrarMes(YearMonth mes) {
		mesActual = mes;
		lblMes.setText(MESES[mes.getMonthValue() - 1] + " " + mes.getYear());
		panelDias.removeAll();
		for (String dia : DIAS_SEMANA) {
			JLabel lblDia = new JLabel(dia, SwingConstants.CENTER);
			lblDia.setFont(Tema.fuente(Font.BOLD, 12f));
			lblDia.setForeground(Tema.TEXTO_SUAVE);
			panelDias.add(lblDia);
		}
		int espacios = mes.atDay(1).getDayOfWeek().getValue() - 1;
		for (int i = 0; i < espacios; i++) {
			panelDias.add(new JLabel(""));
		}
		for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
			JButton btnDia = new JButton(String.valueOf(dia));
			btnDia.setActionCommand(DIA);
			btnDia.addActionListener(this);
			btnDia.putClientProperty("tema.marcado", mes.atDay(dia).equals(fechaElegida));
			Tema.estilizarBoton(Tema.tipoBoton(btnDia, Tema.BOTON_DIA));
			panelDias.add(btnDia);
		}
		panelDias.revalidate();
		panelDias.repaint();
	}

	public LocalDate getFecha() {
		return fechaElegida;
	}

	public void setFecha(LocalDate fecha) {
		fechaElegida = fecha;
		mostrarMes(YearMonth.from(fecha));
	}

	@Override
	public void actionPerformed(ActionEvent evento) {
		String comando = evento.getActionCommand();
		if (comando.equals(ANTERIOR)) {
			mostrarMes(mesActual.minusMonths(1));
		} else if (comando.equals(SIGUIENTE)) {
			mostrarMes(mesActual.plusMonths(1));
		} else if (comando.equals(DIA)) {
			int dia = Integer.parseInt(((JButton) evento.getSource()).getText());
			fechaElegida = mesActual.atDay(dia);
			mostrarMes(mesActual);
		}
	}
}
