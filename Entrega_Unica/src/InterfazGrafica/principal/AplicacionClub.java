package InterfazGrafica.principal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import NucleoSistema.ClubSeneca;

public class AplicacionClub {

	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		} catch (Exception excepcion) {
			// Si no se puede cambiar el aspecto se usa el que trae Java por defecto
		}
		Tema.instalar();
		ClubSeneca club = new ClubSeneca("Club Seneca");
		club.cargarDatos();
		SwingUtilities.invokeLater(() -> new VentanaLogin(club).setVisible(true));
	}
}
