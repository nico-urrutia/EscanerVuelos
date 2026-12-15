package domain;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Configuracion
{
	private static final Properties props = new Properties();

	static
	{
		try (FileInputStream fis = new FileInputStream("resources/config.properties"))
		{
			props.load(fis);
		}
		catch (IOException e)
		{
			System.err.println("No se pudo leer config.properties: " + e.getMessage());
		}
	}

	// Devuelve null si el fichero o la clave no existen
	public static String getClaveMaestra()
	{
		return props.getProperty("clave.maestra");
	}
}