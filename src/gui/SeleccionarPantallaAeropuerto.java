package gui;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import domain.Aeropuerto;
import domain.SesionUsuario;

public class SeleccionarPantallaAeropuerto
{
	private SeleccionarPantallaAeropuerto() { }

	public static void mostrar(JFrame padre, Aeropuerto aeropuerto)
	{
		String[] opciones = { "Usuario", "Controlador aéreo" };
		int seleccion = JOptionPane.showOptionDialog(  // Con ayuda de la IA
				padre,
				"¿Cómo deseas acceder al aeropuerto?",
				"Tipo de Acceso",
				JOptionPane.DEFAULT_OPTION,
				JOptionPane.QUESTION_MESSAGE,
				null,
				opciones,
				opciones[0]);

		if (seleccion == 0)
		{
			new VentanaAeropuerto(aeropuerto);
		}
		else if (seleccion == 1)
		{
			// Si ya hay sesión de controlador, entra directo; si no, pide login
			if (SesionUsuario.esControlador() || DialogoLogin.pedirLogin(padre))
			{
				new VentanaControlador(aeropuerto);
			}
		}
	}
}