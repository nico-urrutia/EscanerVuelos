package main;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;

import db.GestorBD;
import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.EstadoVuelo;
import domain.Vuelo;
import gui.TrackerVuelo;
import gui.VentanaControlador;
import gui.VentanaInicial;

public class MainEscanerVuelos {

	public static void main(String[] args) {
		GestorBD gestorBD = new GestorBD();

		Avion a1 = new Avion("EC-LMN", "Airbus A320", null, null, true, new ArrayList<>(), 0.25);     // En vuelo
		Avion a2 = new Avion("N737AA", "Boeing 737", null, null, false, new ArrayList<>(), 0.22);     // En tierra
		Avion a3 = new Avion("F-GZNP", "Airbus A350", null, null, true, new ArrayList<>(), 0.35);     // En vuelo
		Avion a4 = new Avion("G-ZBJB", "Boeing 787", null, null, false, new ArrayList<>(), 0.32);     // En tierra
		Avion a5 = new Avion("D-AIKQ", "Airbus A330", null, null, true, new ArrayList<>(), 0.28);     // En vuelo
		Avion a6 = new Avion("JA891A", "Boeing 777", null, null, false, new ArrayList<>(), 0.36);     // En tierra
		Avion a7 = new Avion("A6-EEU", "Airbus A380", null, null, true, new ArrayList<>(), 0.38);     // En vuelo
		Avion a8 = new Avion("CC-BGG", "Boeing 787-9", null, null, false, new ArrayList<>(), 0.33);   // En tierra
		Avion a9 = new Avion("9V-SKA", "Airbus A350-900", null, null, true, new ArrayList<>(), 0.37); // En vuelo
		Avion a10 = new Avion("VH-OQA", "Boeing 747-8", null, null, false, new ArrayList<>(), 0.34);  // En tierra



		
		Aerolinea ib = new Aerolinea("Iberia", "ES", "IB", new ArrayList<>(), new ArrayList<>());
		Aerolinea vy = new Aerolinea("Vueling", "ES", "VY", new ArrayList<>(), new ArrayList<>());
		Aerolinea ba = new Aerolinea("British Airways", "GB", "BA", new ArrayList<>(), new ArrayList<>());
		Aerolinea af = new Aerolinea("Air France", "FR", "AF", new ArrayList<>(), new ArrayList<>());
		Aerolinea lh = new Aerolinea("Lufthansa", "DE", "LH", new ArrayList<>(), new ArrayList<>());
		Aerolinea kl = new Aerolinea("KLM", "NL", "KL", new ArrayList<>(), new ArrayList<>());
		Aerolinea az = new Aerolinea("ITA Airways", "IT", "AZ", new ArrayList<>(), new ArrayList<>());
		Aerolinea tk = new Aerolinea("Turkish Airlines", "TR", "TK", new ArrayList<>(), new ArrayList<>());
		Aerolinea dl = new Aerolinea("Delta Air Lines", "US", "DL", new ArrayList<>(), new ArrayList<>());
		Aerolinea aa = new Aerolinea("American Airlines", "US", "AA", new ArrayList<>(), new ArrayList<>());
		Aerolinea ac = new Aerolinea("Air Canada", "CA", "AC", new ArrayList<>(), new ArrayList<>());
		Aerolinea am = new Aerolinea("Aeroméxico", "MX", "AM", new ArrayList<>(), new ArrayList<>());
		Aerolinea av = new Aerolinea("Avianca", "CO", "AV", new ArrayList<>(), new ArrayList<>());
		Aerolinea la = new Aerolinea("LATAM Airlines", "CL", "LA", new ArrayList<>(), new ArrayList<>());
		Aerolinea ar = new Aerolinea("Aerolíneas Argentinas", "AR", "AR", new ArrayList<>(), new ArrayList<>());
		Aerolinea at = new Aerolinea("Royal Air Maroc", "MA", "AT", new ArrayList<>(), new ArrayList<>());
		Aerolinea ms = new Aerolinea("EgyptAir", "EG", "MS", new ArrayList<>(), new ArrayList<>());
		Aerolinea ek = new Aerolinea("Emirates", "AE", "EK", new ArrayList<>(), new ArrayList<>());
		Aerolinea ai = new Aerolinea("Air India", "IN", "AI", new ArrayList<>(), new ArrayList<>());
		Aerolinea sq = new Aerolinea("Singapore Airlines", "SG", "SQ", new ArrayList<>(), new ArrayList<>());
		Aerolinea ca = new Aerolinea("Air China", "CN", "CA", new ArrayList<>(), new ArrayList<>());
		Aerolinea ke = new Aerolinea("Korean Air", "KR", "KE", new ArrayList<>(), new ArrayList<>());
		Aerolinea nh = new Aerolinea("All Nippon Airways", "JP", "NH", new ArrayList<>(), new ArrayList<>());
		Aerolinea qf = new Aerolinea("Qantas", "AU", "QF", new ArrayList<>(), new ArrayList<>());

		
	    ArrayList<Avion> aviones = new ArrayList<>(Arrays.asList(a1, a2, a3, a4, a5, a6, a7, a8, a9, a10));//arrays temporales harcodeados de aviones y aerolineas para pruebas
	    //, se pueden cargar desde la base de datos descomentando las lineas correspondientes
	    ArrayList<Aerolinea> aerolineas = new ArrayList<>(Arrays.asList(ib, vy, ba, af, lh, kl, az, tk, dl, aa, ac,
	    am, av, la, ar, at, ms, ek, ai, sq, ca, ke, nh, qf));
	    
		//ArrayList<Aerolinea> aerolineas = new ArrayList<>(); Descomentar esta linea para usar la carga de aerolineas desde la base de datos
		gestorBD.cargarAerolineas(aerolineas);		
		
		//ArrayList<Avion> aviones = new ArrayList<>(); Descomentar esta linea para usar la carga de aviones desde la base de datos
		gestorBD.cargarAviones(aviones);
	
		ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();
		gestorBD.cargarAeropuertos(aeropuertos);
		
		ArrayList<Vuelo> vuelos = new ArrayList<>();		
		gestorBD.cargarVuelos(vuelos, aeropuertos, aerolineas, aviones);

		new VentanaInicial(aeropuertos, vuelos);
	}
}