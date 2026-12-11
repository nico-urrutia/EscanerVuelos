package gui;

import java.util.ArrayList;

import db.GestorBD;
import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.EstadoVuelo;
import domain.Vuelo;

public class BuscaEscalasAlgoritmo
{
	private ArrayList<Vuelo> vuelos;
	ArrayList<ArrayList<Vuelo>> escalas;
	
	public ArrayList<ArrayList<Vuelo>> getEscalas()
	{
		return escalas;
	}

	public BuscaEscalasAlgoritmo(Aeropuerto destino, Aeropuerto origen)
	{
		GestorBD gestorBD = new GestorBD();
		ArrayList<Aerolinea> aerolineas = new ArrayList<>();
		gestorBD.cargarAerolineas(aerolineas);		
		
		ArrayList<Avion> aviones = new ArrayList<>();
		gestorBD.cargarAviones(aviones);
	
		ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();
		gestorBD.cargarAeropuertos(aeropuertos);
	
		vuelos = new ArrayList<>();	
		escalas = new ArrayList<>();	
		gestorBD.cargarVuelos(vuelos, aeropuertos, aerolineas, aviones);
		ArrayList<Vuelo> escala = new ArrayList<Vuelo>();
		ArrayList<Aeropuerto> visitados = new ArrayList<Aeropuerto>();
		BuscaEscalasAlgoritmoRec(destino, origen, escalas, escala, visitados);
			
	}
	
	//Busca las escalas con <=4 aeropuertos.
	private void BuscaEscalasAlgoritmoRec(Aeropuerto destino, Aeropuerto origen, ArrayList<ArrayList<Vuelo>> escalas , ArrayList<Vuelo> escala, ArrayList<Aeropuerto> visitados)
	{
		if(origen.equals(destino))
		{
			if(!escala.isEmpty())
			{
			escalas.add(new ArrayList<Vuelo>(escala));
			}
			return;
		}
		if(escala.size()>=3)
		{
			return;
		}
		for(Vuelo v : vuelos)
		{
			if(v.getAeropuertoOrigen().equals(origen) 
					&& !(visitados.contains(v.getAeropuertoDestino()))
					&& !(v.getEstado().equals(EstadoVuelo.CANCELADO))
					&&(escala.isEmpty()
					|| escala.getLast().getHoraLlegada().isBefore(v.getHoraSalida())))
			{
				escala.add(v);
				visitados.add(v.getAeropuertoOrigen());
				BuscaEscalasAlgoritmoRec(destino, v.getAeropuertoDestino(), escalas, escala, visitados);
				visitados.removeLast();
				escala.removeLast();
								
			}
		}
		return;
		
		
	}
	

}
