package main;

import java.util.ArrayList;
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
		
        try
        {
            //Apariencia mas parecida pa la del sistema operativo.
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
		new MenuPrincipal(aeropuertos, vuelos);
	}
}