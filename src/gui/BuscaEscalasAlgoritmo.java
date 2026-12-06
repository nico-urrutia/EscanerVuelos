package gui;

import java.util.ArrayList;

import db.GestorBD;
import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.Vuelo;

public class BuscaEscalasAlgoritmo {
	private ArrayList<Vuelo> vuelos;
	
	public BuscaEscalasAlgoritmo(Aeropuerto destino, Aeropuerto origen, ArrayList<ArrayList<Vuelo>> escalas) {
		GestorBD gestorBD = new GestorBD();
		ArrayList<Aerolinea> aerolineas = new ArrayList<>();
		gestorBD.cargarAerolineas(aerolineas);		
		
		ArrayList<Avion> aviones = new ArrayList<>();
		gestorBD.cargarAviones(aviones);
	
		ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();
		gestorBD.cargarAeropuertos(aeropuertos);
	
		vuelos = new ArrayList<>();		
		gestorBD.cargarVuelos(vuelos, aeropuertos, aerolineas, aviones);
		Aeropuerto actual = origen;
		ArrayList<Vuelo> escala = new ArrayList<Vuelo>();
		BuscaEscalasAlgoritmoRec(destino, origen, escalas, actual, escala);
			
	}
	
	//Busca la escala de menor duracion, y con menos de 4 aeropuertos.
	private ArrayList<ArrayList<Vuelo>> BuscaEscalasAlgoritmoRec(Aeropuerto destino, Aeropuerto origen, ArrayList<ArrayList<Vuelo>> escalas, Aeropuerto actual, ArrayList<Vuelo> escala) {
		if(actual.equals(destino)) {
			escalas.add(new ArrayList<Vuelo>(escala));
			return escalas;
		}
		if(escala.size()>=3) {
			return null;
		}
		for(Vuelo v : vuelos) {
			if(v.getAeropuertoOrigen().equals(actual)) {
								
			}
		}
		
		
		
		
		return null;
		
		
	}
	

}
