package db;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;

import observer.*;

import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Asiento;
import domain.Avion;
import domain.EstadoVuelo;
import domain.Vuelo;
import logger.Log;

//Imports para la base de datos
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

	/**
	 * carga aeropuertos desde bd
	 * @param aeropuertos
	 * @return
	 */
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
			Log.LOG.log(Level.SEVERE, "Error al cargar los aeropuertos", e);
			return false;

		}
		return true;
	}

	/**
	 * carga vuelos desde bd
	 * @param vuelos
	 * @param aeropuertos
	 * @param aerolineas
	 * @param aviones
	 * @return
	 */
	public boolean cargarVuelos(ArrayList<Vuelo> vuelos, ArrayList<Aeropuerto> aeropuertos, ArrayList<Aerolinea> aerolineas, ArrayList<Avion> aviones)
	{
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
					//la direccion del vuelo se calcula en el constructor de Vuelo, asi que de momento pasamos 0f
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
			Log.LOG.log(Level.SEVERE, "Error al cargar los vuelos", e);
			return false;
		}

		for (Vuelo v : vuelos)
		{
			v.getAerolinea().getVuelos().add(v);
			v.getAeropuertoOrigen().getSalidas().add(v);
			v.getAeropuertoDestino().getLlegadas().add(v);
		}
		return true;
	}

	/**
	 * carga aerolíneas desde bd
	 * @param aerolineas
	 * @return
	 */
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
			Log.LOG.log(Level.SEVERE, "Error al cargar las aerolíneas", e);
			return false;
		}

		return true;
	}

	/**
	 * carga de aviones desde bd
	 * @param aviones
	 * @return
	 */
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

				Avion avion = new Avion(matricula, modelo, null, null, enVuelo, generarAsientosPorDefecto(), speed);

				aviones.add(avion);
			}

			rs.close();
		}
		catch (Exception e)
		{
			Log.LOG.log(Level.SEVERE, "Error al cargar los aviones", e);
			return false;
		}
		return true;
	}
	/**
	 * crea la tabla de controladores y añade un usuario por defecto
	 * @return
	 */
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
		        PreparedStatement pstCrear = con.prepareStatement(sqlCrear))
		{
		    pstCrear.executeUpdate();

		    try (PreparedStatement pstInsertar = con.prepareStatement(sqlInsertar))
		    {
		        pstInsertar.setString(1, "admin");
		        pstInsertar.setString(2, "12345");
		        pstInsertar.executeUpdate();
		    }
		}
		catch (Exception e)
		{
			Log.LOG.log(Level.SEVERE, "Error al preparar los usuarios", e);
			return false;
		}

		return true;}

	/**
	 * Comprobador del login
	 * @param usuario
	 * @param password
	 * @return
	 */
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
			Log.LOG.log(Level.SEVERE, "Error al comprobar el login", e);
			return false;
		}
	}
	/**
	 * cambia estado vuelo
	 * @param vuelo
	 * @param nuevoEstado
	 * @return
	 */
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

	/**
	 * Registra un nuevo controlador
	 * @param usuario
	 * @param password
	 * @return
	 */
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
			Log.LOG.log(Level.WARNING, "No se pudo registrar al usuario " + usuario, e);
			return false;
		}
	}

	/**
	 * Asegura que exista la columna ultimo_aeropuerto
	 * @param connection
	 * @throws SQLException
	 */
	private static void asegurarColumnaUltimoAeropuerto(Connection con) throws SQLException
	{
		boolean existe = false;

		try (Statement st = con.createStatement();
				ResultSet rs = st.executeQuery("PRAGMA table_info(usuarios_controladores)"))
		{
			while (rs.next())
			{
				if ("ultimo_aeropuerto".equals(rs.getString("name")))
				{
					existe = true;
				}
			}
		}

		if (!existe)
		{
			try (Statement st = con.createStatement())
			{
				st.executeUpdate("ALTER TABLE usuarios_controladores ADD COLUMN ultimo_aeropuerto TEXT");
			}
		}
	}

	/**
	 * Guarda el ultimo aeropuerto
	 * @param usuario
	 * @param codigoIATA
	 * @return
	 */
	public static boolean guardarUltimoAeropuerto(String usuario, String codigoIATA)
	{
		String sql = "UPDATE usuarios_controladores SET ultimo_aeropuerto = ? WHERE usuario = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING))
		{
			asegurarColumnaUltimoAeropuerto(con);

			try (PreparedStatement ps = con.prepareStatement(sql))
			{
				ps.setString(1, codigoIATA);
				ps.setString(2, usuario);
				return ps.executeUpdate() > 0;
			}
		}
		catch (SQLException e)
		{
			System.out.println("Ha habido un error al guardar el último aeropuerto");
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * Devuelve el código IATA, o null si el controlador aún no ha visitado ninguno
	 * @param usuario
	 * @return
	 */
	public static String obtenerUltimoAeropuerto(String usuario)
	{
		String sql = "SELECT ultimo_aeropuerto FROM usuarios_controladores WHERE usuario = ?";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING))
		{
			asegurarColumnaUltimoAeropuerto(con);

			try (PreparedStatement ps = con.prepareStatement(sql))
			{
				ps.setString(1, usuario);

				try (ResultSet rs = ps.executeQuery())
				{
					if (rs.next())
					{
						return rs.getString("ultimo_aeropuerto");
					}
				}
			}
		}
		catch (SQLException e)
		{
			System.out.println("Ha habido un error al leer el último aeropuerto");
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * Crea si no existe la tabla asientos_ocupados
	 * @param connection
	 * @throws SQLException
	 */
	private static void tablaAsientosOcupados(Connection con) throws SQLException
	{
		String sqlCrear = """
				CREATE TABLE IF NOT EXISTS asientos_ocupados (
					codVuelo TEXT NOT NULL,
					fila INTEGER NOT NULL,
					letra TEXT NOT NULL,
					PRIMARY KEY (codVuelo, fila, letra)
				)
				""";

		try (Statement st = con.createStatement())
		{
			st.executeUpdate(sqlCrear);
		}
	}

	/**
	 * registra como ocupado el aiento proporcionado
	 * @param codVuelo
	 * @param asiento
	 * @return
	 */
	public static boolean ocuparAsiento(String codVuelo, Asiento asiento)
	{
		String sqlInsert = """
				INSERT OR IGNORE INTO asientos_ocupados (codVuelo, fila, letra)
				VALUES (?, ?, ?)
				""";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING))
		{
			tablaAsientosOcupados(con);
			try (PreparedStatement ps = con.prepareStatement(sqlInsert))
			{
				ps.setString(1, codVuelo);
				ps.setInt(2, asiento.getFila());
				ps.setString(3, asiento.getLetra().name());
				return ps.executeUpdate() > 0;
			}
		}
		catch (SQLException e)
		{
			Log.LOG.log(Level.SEVERE, "Error al guardar el asiento ocupado", e);
			return false;
		}
	}
	/**
	 * Registra como ocupados aquellos asientos que lo estén
	 * @param vuelos con estados de asientos actualizados
	 */
	public static void cargarAsientosOcupados(ArrayList<Vuelo> vuelos)
	{
		String sqlSelect = "SELECT codVuelo, fila, letra FROM asientos_ocupados";
		try (Connection con = DriverManager.getConnection(CONNECTION_STRING))
		{
			tablaAsientosOcupados(con);
			try (PreparedStatement ps = con.prepareStatement(sqlSelect);
					ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					String codVuelo = rs.getString("codVuelo");
					int fila = rs.getInt("fila");
					String letra = rs.getString("letra");

					for (Vuelo v : vuelos)
					{
						if (v.getCodVuelo().equals(codVuelo))
						{
							for (Asiento a : v.getAvion().getAsientos())
							{
								if (a.getFila() == fila && a.getLetra().name().equals(letra))
								{
									a.setOcupado(true);
									break;
								}
							}
							break;
						}
					}
				}
			}
		}
		catch (SQLException e)
		{
			Log.LOG.log(Level.SEVERE, "Error al cargar los asientos ocupados", e);
		}
	}

	/**
	 * Genera asientos por defecto para los aviones
	 * @return asientos
	 */
	private ArrayList<Asiento> generarAsientosPorDefecto()
	{
		ArrayList<Asiento> asientos = new ArrayList<>();
		Asiento.EnumLetras[] letras = Asiento.EnumLetras.values();

		for (int fila = 1; fila <= 20; fila++)
		{
			Asiento.EnumAsiento tipo;
			if (fila <= 2)
			{
				tipo = Asiento.EnumAsiento.PRIMERA_CLASE;
			}
			else if (fila <= 5)
			{
				tipo = Asiento.EnumAsiento.BUSINESS;
			}
			else if (fila <= 9)
			{
				tipo = Asiento.EnumAsiento.ECONOMY_PLUS;
			}
			else
			{
				tipo = Asiento.EnumAsiento.ECONOMY;
			}

			for (Asiento.EnumLetras letra : letras)
			{
				asientos.add(new Asiento(tipo, letra, fila, false));
			}
		}
		return asientos;
	}

	// GESTION PARA ALMACENAR LA COMPRAVENTA DE BILLETES

	public void crearTablaBilletes() {

		String sqlCrear="""
					 CREATE TABLE IF NOT EXISTS billetes (
				    localizador TEXT PRIMARY KEY,
				    codVuelo TEXT NOT NULL,
				    fila INT NOT NULL ,
				    letra TEXT NOT NULL,
				    DNI TEXT NOT NULL,
				    nombre TEXT NOT NULL,
				    precio DOUBLE NOT NULL,
				    estado TEXT DEFAULT 'ACTIVO' NOT NULL
				)
				""";

		String sqlIndice = """
				CREATE UNIQUE INDEX IF NOT EXISTS idx_asiento_activo
				ON billetes(codVuelo, fila, letra)
				WHERE estado = 'ACTIVO'
				""";

		try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstCrear = con.prepareStatement(sqlCrear))
		{
			pstCrear.executeUpdate(); // la tabla ya existe

			try (PreparedStatement pstIndice = con.prepareStatement(sqlIndice))
			{
				pstIndice.executeUpdate();
			}
		}
		catch (SQLException e)
		{
			Log.LOG.log(Level.SEVERE, "Error al preparar los billetes", e);
		}
	}

	public static Set<String> asientosOcupados(String codVuelo){

		HashSet<String> setAsientos=new HashSet<String>();
		String sqlSelect="""
					SELECT * FROM billetes
					WHERE codVuelo=? AND estado=?
				""";

		try(Connection con=DriverManager.getConnection(CONNECTION_STRING);
				PreparedStatement pstSelect=con.prepareStatement(sqlSelect)){

			pstSelect.setString(1, codVuelo);
			pstSelect.setString(2, "ACTIVO");
			ResultSet rs=pstSelect.executeQuery();

			while(rs.next()) {
				int fila=rs.getInt("fila");
				String letra=rs.getString("letra");
				setAsientos.add(fila+letra);
			}

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			Log.LOG.log(Level.SEVERE, "Error, ha fallado al consulta", e);
		}

		return setAsientos;

	}

	public static List<String> comprar(String codVuelo, List<Asiento> asientos,
	        String dni, String nombre, double precio) {

	    List<String> listaCompras = new ArrayList<String>();
	    String sqlInsert = "INSERT INTO billetes(localizador, codVuelo, fila, letra, DNI, nombre, precio) VALUES (?,?,?,?,?,?,?)";

	    try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
	            PreparedStatement pstInsert = con.prepareStatement(sqlInsert)) {

	        con.setAutoCommit(false); // no guardar nada todavía

	        try {
	            for (Asiento a : asientos) {
	                String loc = UUID.randomUUID().toString().substring(0, 8).toUpperCase();

	                pstInsert.setString(1, loc);
	                pstInsert.setString(2, codVuelo);
	                pstInsert.setInt(3, a.getFila());
	                pstInsert.setString(4, a.getLetra().name());
	                pstInsert.setString(5, dni);
	                pstInsert.setString(6, nombre);
	                pstInsert.setDouble(7, precio);
	                
	                pstInsert.executeUpdate();

	                listaCompras.add(loc);
	            }
	            con.commit(); // todo ha ido bien: guardar
	        } catch (SQLException e) {
	            con.rollback(); // algo ha fallado: deshacer
	            throw e;        // lo registra el catch de fuera
	        }

	    } catch (SQLException e) {
	        Log.LOG.log(Level.SEVERE, "Error, no se ha podido comprar el billete", e);
	        return null;
	    }

	    return listaCompras;
	}
	
	public static boolean anular(String localizador, String dni) {
		boolean anulado=false;
		
		String sqlUpdate="UPDATE billetes SET estado=? WHERE localizador=? AND DNI=? AND estado=?";
		
		  try (Connection con = DriverManager.getConnection(CONNECTION_STRING);
		            PreparedStatement pstUpdate = con.prepareStatement(sqlUpdate)) {
			  
			
			  pstUpdate.setString(1, "ANULADO");
			  pstUpdate.setString(2, localizador);
			  pstUpdate.setString(3, dni);
		      pstUpdate.setString(4, "ACTIVO");
			  
			  int filas=pstUpdate.executeUpdate();
			  
			  if(filas>0) anulado=true;
			  
			  
		  } catch (SQLException e) {
			// TODO Auto-generated catch block
			  Log.LOG.log(Level.SEVERE, "Error, no se ha anulado el billete", e);
			  }
		
		return anulado;
		
	}
}


