package logger;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Log
{
    public static final Logger LOG = Logger.getLogger("SkyPort");

    // Este bloque se ejecuta solo una vez, la primera vez que se usa Log
    static
    {
        try
        {
        	// Crea el fichero donde se guardan los mensajes del logger (eventos y errores)
            FileHandler archivo = new FileHandler("skyport.log", true);
            archivo.setFormatter(new SimpleFormatter());
            LOG.addHandler(archivo);
        }
        catch (IOException e)
        {
            LOG.warning("No se pudo crear el archivo de log");
        }
    }
}