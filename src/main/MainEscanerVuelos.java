package main;

import java.util.ArrayList;


import com.formdev.flatlaf.FlatLightLaf;

import java.util.Arrays;

import javax.swing.UIManager;

import db.GestorBD;
import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.Vuelo;
import gui.MenuPrincipal;
import gui.VentanaInicial;

public class MainEscanerVuelos
{

	public static void main(String[] args)
	{
		GestorBD gestorBD = new GestorBD();
		gestorBD.manejoUsuariosControladores();
		

	    ArrayList<Aerolinea> aerolineas = new ArrayList<>();
		gestorBD.cargarAerolineas(aerolineas);		
		
		ArrayList<Avion> aviones = new ArrayList<>();
		gestorBD.cargarAviones(aviones);
	
		ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();
		gestorBD.cargarAeropuertos(aeropuertos);
		
		ArrayList<Vuelo> vuelos = new ArrayList<>();		
		gestorBD.cargarVuelos(vuelos, aeropuertos, aerolineas, aviones);
		
		new GestorBD().crearTablaBilletes();
		
	    FlatLightLaf.setup();//Mejora la apariencia.
	    UIManager.put("Button.arc", 12);
	    UIManager.put("Component.arc", 10);

		new MenuPrincipal(aeropuertos, vuelos);
	}
}