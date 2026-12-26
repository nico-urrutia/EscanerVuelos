package domain;

public class SesionUsuario
{
	public enum Rol { USUARIO, CONTROLADOR }

	private static String usuario = null;
	private static Rol rol = null;
	private static String ultimoAeropuerto = null;


	private SesionUsuario() { }

	public static String getUltimoAeropuerto() { return ultimoAeropuerto; }
	public static void setUltimoAeropuerto(String codigo) { ultimoAeropuerto = codigo; }
	
	public static void iniciar(String nombre, Rol nuevoRol)
	{
		usuario = nombre;
		rol = nuevoRol;
	}

	public static void cerrar()
	{
		usuario = null;
		rol = null;
		ultimoAeropuerto = null;
	}

	public static boolean haIniciadoSesion() { return usuario != null; }
	public static boolean esControlador() { return rol == Rol.CONTROLADOR; }
	public static String getUsuario() { return usuario; }
	public static Rol getRol() { return rol; }
}