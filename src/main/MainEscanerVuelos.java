package main;

import java.util.ArrayList;
import java.util.Arrays;

import javax.swing.UIManager;

import db.GestorBD;
import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.Vuelo;
import gui.VentanaInicial;

public class MainEscanerVuelos {

	public static void main(String[] args) {
		GestorBD gestorBD = new GestorBD();
		gestorBD.manejoUsuariosControladores();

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

		
	    //, se pueden cargar desde la base de datos descomentando las lineas correspondientes
	    ArrayList<Aerolinea> aerolineas = new ArrayList<>(Arrays.asList(ib, vy, ba, af, lh, kl, az, tk, dl, aa, ac,
	    am, av, la, ar, at, ms, ek, ai, sq, ca, ke, nh, qf));
	    
		//ArrayList<Aerolinea> aerolineas = new ArrayList<>(); Descomentar esta linea para usar la carga de aerolineas desde la base de datos
		gestorBD.cargarAerolineas(aerolineas);		
		
		ArrayList<Avion> aviones = new ArrayList<>();
		gestorBD.cargarAviones(aviones);
	
		ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();
		gestorBD.cargarAeropuertos(aeropuertos);
		
		ArrayList<Vuelo> vuelos = new ArrayList<>();		
		gestorBD.cargarVuelos(vuelos, aeropuertos, aerolineas, aviones);
		
        try {//Apariencia mas parecida a la del sistema operativo.
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
		new VentanaInicial(aeropuertos, vuelos);
	}
}