package db;

import java.util.ArrayList;
import java.util.logging.Level;

import observer.*;

import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.EstadoVuelo;
import domain.Vuelo;
import logger.Log;

//Imports para la base de datos
import java.io.File;
import java.sql.Connection;
import java.time.LocalTime;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public class GestorBD
{
	//base de datos creada con Gemini 4 Neon
	private static final String SQLITE_FILE = "resources/db/skyport.db";
    protected static final String CONNECTION_STRING = "jdbc:sqlite:" + SQLITE_FILE;


	public boolean cargarAeropuertos(ArrayList<Aeropuerto> aeropuertos)
	{
	
		String sqlSelect="SELECT * FROM aeropuerto";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
	             PreparedStatement pst = con.prepareStatement(sqlSelect))
		{
			
			ResultSet rs=pst.executeQuery();
			Aeropuerto aeropuerto;
			while(rs.next())
			{
				aeropuerto=new Aeropuerto(rs.getString("codigoIATA"),
				rs.getString("nombre"),
				rs.getString("ciudad"),
				rs.getString("pais"),
				rs.getDouble("x"),
				rs.getDouble("y"),
				rs.getInt("numPistas"));
				
				aeropuertos.add(aeropuerto);
			}
			rs.close();
		}
		catch (Exception e)
		{
			System.out.println("Ha habido un error en la carga de aeropuertos:"
					+e.getLocalizedMessage());
			return false;
			
		}
		return true;
	}

	public boolean cargarVuelos(ArrayList<Vuelo> vuelos, ArrayList<Aeropuerto> aeropuertos, ArrayList<Aerolinea> aerolineas, ArrayList<Avion> aviones)
	{
		//NICO
		String sqlSelect = "SELECT * FROM vuelo";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
	             PreparedStatement pst = con.prepareStatement(sqlSelect))
		{
			ResultSet rs=pst.executeQuery();
			Vuelo vuelo;
			while(rs.next())
			{
				String codVuelo = rs.getString("codVuelo");
				String codigoAerolinea = rs.getString("codigoAerolinea");
				String matriculaAvion = rs.getString("matriculaAvion");
				String origenIATA = rs.getString("origenIATA");
				String destinoIATA = rs.getString("destinoIATA");
				LocalTime horaSalida = LocalTime.parse(rs.getString("horaSalida"));
				LocalTime horaLlegada = LocalTime.parse(rs.getString("horaLlegada"));
				EstadoVuelo estado = EstadoVuelo.valueOf(rs.getString("estado"));

				Aeropuerto origen = null;
				Aeropuerto destino = null;
				for (Aeropuerto a : aeropuertos)
				{
					if (a.getCodigoIATA().equals(origenIATA))
					{
						origen = a;
					}
					if (a.getCodigoIATA().equals(destinoIATA))
					{
						destino = a;
					}
				}

				Aerolinea aerolinea = null;
				for (Aerolinea al : aerolineas)
				{
					if (al.getCodigoIATA().equals(codigoAerolinea))
					{
						aerolinea = al;
						break;
					}
				}

				Avion avion = null;
				for (Avion av : aviones)
				{
					if (av.getMatricula().equals(matriculaAvion))
					{
						avion = av;
						break;
					}
				}

				if (origen != null
						&& destino != null
						&& aerolinea != null
						&& avion != null)
				{
					//comprobar que no son nulos antes de crear el vuelo
					//la direccion del vuelo se calcula en el constructor de Vuelo, asi que de momento le paso 0f
					vuelo = new Vuelo(codVuelo, origen.getX(), origen.getY(), 0f,
							aerolinea, avion, new ArrayList<>(), origen, destino,
							horaSalida, horaLlegada, estado);
					vuelos.add(vuelo);
				}
			}
			rs.close();
		}
		catch (Exception e)
		{
			System.out.println("Ha habido un error en la carga de vuelos");
			e.printStackTrace();
			return false;
		}

		for (Vuelo v : vuelos)
		{
			//Esto antes iba en el main, pero ahora tiene que estar despues de leer los datos de la BD
		    v.getAerolinea().getVuelos().add(v);
		    v.getAeropuertoOrigen().getSalidas().add(v);
		    v.getAeropuertoDestino().getLlegadas().add(v);
		}
		return true;
	}
	

	public boolean cargarAerolineas(ArrayList<Aerolinea> aerolineas)
	{

	    String sqlSelect = "SELECT * FROM aerolinea";

	    try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
	    		
	         PreparedStatement pst = con.prepareStatement(sqlSelect);
	    		
	         ResultSet rs = pst.executeQuery())
	    {

	        while (rs.next())
	        {

	            String nombre = rs.getString("nombre");
	            
	            String pais = rs.getString("pais");
	            
	            String codigoIATA = rs.getString("codigoIATA");

	            Aerolinea aerolinea = new Aerolinea(
	                nombre,
	                pais,
	                codigoIATA,
	                new ArrayList<>(),
	                new ArrayList<>()
	            );

	            aerolineas.add(aerolinea);
	        }

	    }
	    catch (Exception e)
	    {
	        System.out.println("Ha habido un error en la carga de aerolineas");
	        e.printStackTrace();
	        return false;
	    }

	    return true;
	}
	
	
	public boolean cargarAviones(ArrayList<Avion> aviones)
	{
		String sqlSelect = "SELECT * FROM avion";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				
				PreparedStatement pst = con.prepareStatement(sqlSelect))
		{
			ResultSet rs = pst.executeQuery();
			
			while(rs.next())
			{
				String matricula = rs.getString("matricula");
				
				String modelo = rs.getString("modelo");
				
				boolean enVuelo = rs.getBoolean("enVuelo");
				
				double speed = rs.getDouble("speed");
				
				Avion avion = new Avion(matricula, modelo, null, null, enVuelo, new ArrayList<>(), speed);
				
				aviones.add(avion);
			}
			
			rs.close();
		}
		catch (Exception e)
		{
			System.out.println("Ha ocurrido un error en la carga de aviones");
			e.printStackTrace();
			return false;
		}
		return true;
	}
	
	public boolean manejoUsuariosControladores ()
	{
		String sqlCrear = """
		    CREATE TABLE IF NOT EXISTS usuarios_controladores (
	        usuario TEXT PRIMARY KEY,
	        password TEXT NOT NULL
	    )
	    """;

	String sqlInsertar = """
	    INSERT OR IGNORE INTO usuarios_controladores
	    (usuario, password)
	    VALUES (?, ?)
	    """;

	try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
			  PreparedStatement pstCrear = con.prepareStatement(sqlCrear);
		    PreparedStatement pstInsertar = con.prepareStatement(sqlInsertar);
)
	{

	  
	    pstCrear.executeUpdate();

	    pstInsertar.setString(1, "admin");
	    pstInsertar.setString(2, "12345");
	    pstInsertar.executeUpdate();

	}
	catch (Exception e)
	{
	    System.out.println("Ha habido un error en la carga de usuarios");
	    e.printStackTrace();
	    return false;
	}

	return true;}
	
	//Comprobador del login
	
	public static boolean comprobarLogin(String usuario, String password)
	{

	    String sql = """
	        SELECT *
	        FROM usuarios_controladores
	        WHERE usuario = ?
	        AND password = ?
	        """;

	    try (
	        Connection con = DriverManager.getConnection(CONNECTION_STRING);
	        PreparedStatement ps = con.prepareStatement(sql)
	    )
	    {

	        ps.setString(1, usuario);
	        ps.setString(2, password);

	        ResultSet rs = ps.executeQuery();

	        return rs.next();

	    }
	    catch (SQLException e)
	    {
	        e.printStackTrace();
	        return false;
	    }
	}
	
	public boolean cambiarEstadoVuelo(Vuelo vuelo, EstadoVuelo nuevoEstado)
	{
		String sqlUpdate = "UPDATE vuelo SET estado = ? WHERE codVuelo = ?";
		
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				
			PreparedStatement pst = con.prepareStatement(sqlUpdate))
		{	
			
			pst.setString(1, nuevoEstado.name());
			
			pst.setString(2, vuelo.getCodVuelo());
			
			int filasCambiadas = pst.executeUpdate();
			
			if(filasCambiadas == 0)
			{
				return false;
			}
			vuelo.setEstado(nuevoEstado);
			GestorEventos.getInstance().notificarCambioVuelo(vuelo);
		}
		catch (Exception e)
		{
		    Log.LOG.log(Level.SEVERE, "Error al cambiar el estado del vuelo", e);
		    return false;
		}
		return true;
	}

	public static boolean registrarControlador(String usuario, String password)
	{

	    String sql = """
	        INSERT INTO usuarios_controladores (usuario, password)
	        VALUES (?, ?)
	        """;

	    try (
	        Connection con = DriverManager.getConnection(CONNECTION_STRING);
	        PreparedStatement ps = con.prepareStatement(sql)
	    )
	    {

	        ps.setString(1, usuario);
	        ps.setString(2, password);

	        int filasAfectadas = ps.executeUpdate();
	        return filasAfectadas > 0;

	    }
	    catch (SQLException e)
	    {
	        System.out.println("Ha ocurrido un error al registrar el controlador (posible usuario duplicado)");
	        e.printStackTrace();
	        return false;
	    }
	}
	
}


