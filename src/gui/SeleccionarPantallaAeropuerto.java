package gui;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import domain.Aeropuerto;
import domain.SesionUsuario;
import logger.Log;

public class SeleccionarPantallaAeropuerto
{
	// Posiciones de las opciones en el array del diálogo
	private static final int OPCION_USUARIO = 0;
	private static final int OPCION_CONTROLADOR = 1;

	private SeleccionarPantallaAeropuerto() { }

	public static void mostrar(JFrame padre, Aeropuerto aeropuerto)
	{
		if (aeropuerto == null)
		{
			return;
		}

		// Caso 1: ya hay sesión de controlador, entra directo sin preguntar nada
		
		
		boolean haIniciadoSesion = SesionUsuario.haIniciadoSesion();
		boolean esControlador = SesionUsuario.esControlador();

		if (haIniciadoSesion && esControlador)
		{
			abrirComoControlador(aeropuerto);
			return;
		}

		// Caso 2: no hay sesión, se pregunta cómo quiere acceder
		int eleccion = preguntarTipoAcceso(padre);

		if (eleccion == OPCION_USUARIO)
		{
			abrirComoUsuario(aeropuerto);
		}
		else if (eleccion == OPCION_CONTROLADOR)
		{
			// Pide login y solo entra si las credenciales son correctas
			
			boolean loginCorrecto = DialogoLogin.pedirLogin(padre);

			if (loginCorrecto)
			{
				abrirComoControlador(aeropuerto);
			}
		}
		// Si cierra el diálogo con la X (devuelve -1) o cancela el login, no se hace nada
	}

	private static int preguntarTipoAcceso(JFrame padre)
	{
		String[] opciones = { "Usuario", "Controlador aéreo" };

		return JOptionPane.showOptionDialog(
				padre,
				"¿Cómo deseas acceder al aeropuerto?",
				"Tipo de Acceso",
				JOptionPane.DEFAULT_OPTION,
				JOptionPane.QUESTION_MESSAGE,
				null,
				opciones,
				opciones[0]);
	}

	private static void abrirComoControlador(Aeropuerto aeropuerto)
	{
		
		String codigo = aeropuerto.getCodigoIATA();
		Log.LOG.info("Abriendo pantalla de controlador: " + codigo);

		// El constructor ya muestra la ventana
		new VentanaControlador(aeropuerto);
	}

	
	
	private static void abrirComoUsuario(Aeropuerto aeropuerto)
	{
		String codigo = aeropuerto.getCodigoIATA();
		Log.LOG.info("Abriendo pantalla de usuario: " + codigo);

		// El constructor ya muestra la ventana
		new VentanaAeropuerto(aeropuerto);
	}
}











