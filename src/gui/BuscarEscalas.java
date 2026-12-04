package gui;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import db.GestorBD;
import domain.Aeropuerto;

public class BuscarEscalas extends JFrame {
	private static final long serialVersionUID = 1L;

	public ArrayList<Aeropuerto> aeropuertos;
	private Aeropuerto aeropuertoOrigen;
	private Aeropuerto aeropuertoDestino;


	public BuscarEscalas(ArrayList<Aeropuerto> aeropuertos) {
		this.aeropuertos = aeropuertos;
		int tamaño = aeropuertos.size();
		int i = 0;
		setLayout(new BorderLayout());
		String[] aeropuertosOpciones = new String[tamaño];
		for(Aeropuerto a : aeropuertos) {
			aeropuertosOpciones[i] = a.getCodigoIATA()+" "+a.getNombre();
			i++;
		}
		JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
		JComboBox<String> origen = new JComboBox<>(aeropuertosOpciones);
		JComboBox<String> destino = new JComboBox<>(aeropuertosOpciones);

		panelBusqueda.add(new JLabel("Origen:"));
		panelBusqueda.add(origen);
		panelBusqueda.add(new JLabel("Destino:"));
		panelBusqueda.add(destino);

		JPanel panelBoton = new JPanel();
		JButton botonBuscar = new JButton("Buscar escalas");
		panelBoton.add(botonBuscar);
		
		add(panelBusqueda, BorderLayout.NORTH);
		add(panelBoton, BorderLayout.CENTER);

		setTitle("Buscador de escalas");
		setSize(1000, 600);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		ImageIcon imagen = new ImageIcon(getClass().getResource("/recursos/logo.png"));
		setIconImage(imagen.getImage());
		setVisible(true);
		
	}
	
    public static void main(String[] args) {
        ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();
        GestorBD gestorBD = new GestorBD();
        gestorBD.cargarAeropuertos(aeropuertos);
        new BuscarEscalas(aeropuertos);
    }


}
