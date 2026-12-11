package domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.swing.ImageIcon;

public class Aeropuerto
{

	private String codigoIATA;
	private String nombre;
	private String ciudad;
	private String pais;
	private double x;
	private double y;
	private int numPistas;
	private ArrayList<Vuelo> salidas;
	private ArrayList<Vuelo> llegadas;
	private ArrayList<Avion> avionesEnTierra;
	private ImageIcon imagen;
	private List<String> puertas;
	private Map<String, Vuelo> puertasAsignadas;

	public Aeropuerto(String codigoIATA, String nombre, String ciudad, String pais, double x, double y, int numPistas)
	{
		this.codigoIATA = codigoIATA;
		this.nombre = nombre;
		this.ciudad = ciudad;
		this.pais = pais;
		this.x = x;
		this.y = y;
		this.numPistas = numPistas;
		this.salidas = new ArrayList<>();
		this.llegadas = new ArrayList<>();
		this.avionesEnTierra = new ArrayList<>();
		this.puertas = new ArrayList<>();
		this.puertasAsignadas = new HashMap<>();
		generarPuertas("A",10);
	}
	
	public ImageIcon getImagen()
	{
	    String ruta = "resources/aeropuertos/" + codigoIATA + ".jpg";
	    ImageIcon imagen = new ImageIcon(ruta);
	    return imagen;
	}

	public String getCodigoIATA()
	{
		return codigoIATA;
	}

	public void setCodigoIATA(String codigoIATA)
	{
		this.codigoIATA = codigoIATA;
	}

	public String getNombre()
	{
		return nombre;
	}

	public void setNombre(String nombre)
	{
		this.nombre = nombre;
	}

	public String getCiudad()
	{
		return ciudad;
	}

	public void setCiudad(String ciudad)
	{
		this.ciudad = ciudad;
	}

	public String getPais()
	{
		return pais;
	}

	public void setPais(String pais)
	{
		this.pais = pais;
	}

	public double getX()
	{
		return x;
	}

	public void setX(double x)
	{
		this.x = x;
	}

	public double getY()
	{
		return y;
	}

	public void setY(double y)
	{
		this.y = y;
	}

	public int getNumPistas()
	{
		return numPistas;
	}

	public void setNumPistas(int numPistas)
	{
		this.numPistas = numPistas;
	}

	public ArrayList<Vuelo> getSalidas()
	{
		return salidas;
	}

	public void setSalidas(ArrayList<Vuelo> salidas)
	{
		this.salidas = salidas;
	}

	public ArrayList<Vuelo> getLlegadas()
	{
		return llegadas;
	}

	public void setLlegadas(ArrayList<Vuelo> llegadas)
	{
		this.llegadas = llegadas;
	}

	public ArrayList<Avion> getAvionesEnTierra()
	{
		return avionesEnTierra;
	}

	public void setAvionesEnTierra(ArrayList<Avion> avionesEnTierra)
	{
		this.avionesEnTierra = avionesEnTierra;
	}

	public List<String> getPuertas()
	{
		return puertas;
	}
	public void setPuertas(List<String> puertas)
	{
		this.puertas = puertas;
		this.puertasAsignadas.clear();
	}
	
	public void generarPuertas(String letra, int numero)
	{
		this.puertas = new ArrayList<>();
		this.puertasAsignadas.clear();
		for (int i = 1; i <= numero; i++)
		{
			puertas.add(letra + i);
		}
	}
	
	public String asignarPuerta(Vuelo vuelo)
	{
		if(vuelo.getPuertaEmbarque() != null)
		{
			return vuelo.getPuertaEmbarque();
		}
		for (String puerta : puertas)
		{
			if(!puertasAsignadas.containsKey(puerta))
			{
				puertasAsignadas.put(puerta, vuelo);
				vuelo.setPuertaEmbarque(puerta);
				return puerta;
			}
		}
		return null;
	}
	
	public String asignarPuertaLlegada(Vuelo vuelo)
	{
		if (vuelo.getPuertaLlegada() != null)
		{
			return vuelo.getPuertaLlegada();
		}
		for (String puerta : puertas)
		{
			if (!puertasAsignadas.containsKey(puerta))
			{
				puertasAsignadas.put(puerta, vuelo);
				vuelo.setPuertaLlegada(puerta);
				return puerta;
			}
		}
		return null;
	}
	
	public void liberarPuerta(Vuelo vuelo)
	{
		if (vuelo.getPuertaEmbarque() != null)
		{
			puertasAsignadas.remove(vuelo.getPuertaEmbarque());
			vuelo.setPuertaEmbarque(null);
		}
	}
	
	public void liberarPuertaLlegada(Vuelo vuelo)
	{
	    if (vuelo.getPuertaLlegada() != null)
	    {
	        puertasAsignadas.remove(vuelo.getPuertaLlegada());
	        vuelo.setPuertaLlegada(null);
	    }
	}
	
	@Override
	public int hashCode()
	{
		return Objects.hash(codigoIATA);
	}

	@Override
	public boolean equals(Object obj)
	{
		if (this == obj)
		{
			return true;
		}
		if (obj == null)
		{
			return false;
		}
		if (getClass() != obj.getClass())
		{
			return false;
		}
		Aeropuerto other = (Aeropuerto) obj;
		return Objects.equals(codigoIATA, other.codigoIATA);
	}

	@Override
	public String toString()
	{
		return "Aeropuerto [codigoIATA="
				+ codigoIATA
				+ ", nombre="
				+ nombre
				+ ", ciudad="
				+ ciudad
				+ ", pais="
				+ pais
				+ ", x="
				+ x
				+ ", y="
				+ y
				+ ", numPistas="
				+ numPistas
				+ ", salidas="
				+ salidas.size()
				+ ", llegadas="
				+ llegadas.size() + ", avionesEnTierra=" + avionesEnTierra.size() + "]";
	}
	
	
	
	
	
}
