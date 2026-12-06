package gui;

import java.util.ArrayList;

import db.GestorBD;
import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.Vuelo;

public class BuscaEscalasAlgoritmo {
	
	public BuscaEscalasAlgoritmo(Aeropuerto destino, Aeropuerto origen, ArrayList<ArrayList<Vuelo>> escalas) {
		GestorBD gestorBD = new GestorBD();
		ArrayList<Aerolinea> aerolineas = new ArrayList<>();
		gestorBD.cargarAerolineas(aerolineas);		
		
		ArrayList<Avion> aviones = new ArrayList<>();
		gestorBD.cargarAviones(aviones);
	
		ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();
		gestorBD.cargarAeropuertos(aeropuertos);
	
		ArrayList<Vuelo> vuelos = new ArrayList<>();		
		gestorBD.cargarVuelos(vuelos, aeropuertos, aerolineas, aviones);
	
		BuscaEscalasAlgoritmoRec(destino, origen, escalas);
			
	}
	
	//Busca la escala de menor duracion, y con menos de 4 aeropuertos.
	private ArrayList<ArrayList<Vuelo>> BuscaEscalasAlgoritmoRec(Aeropuerto destino, Aeropuerto origen, ArrayList<ArrayList<Vuelo>> escalas) {
		return escalas;		
	}
	

}
