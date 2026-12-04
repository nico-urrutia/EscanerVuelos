package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import db.GestorBD;
import domain.Aeropuerto;

public class BuscarEscalas extends JFrame {
	private static final long serialVersionUID = 1L;

	private static final Color COLOR_FONDO = new Color(235, 241, 248);
	private static final Color COLOR_NAVY = new Color(16, 42, 67);
	private static final Color COLOR_BOTON = new Color(20, 75, 140);
	private static final Color COLOR_TEXTO = new Color(30, 41, 59);
	private static final Color COLOR_BORDE = new Color(215, 222, 235);

	public ArrayList<Aeropuerto> aeropuertos;
	private Aeropuerto aeropuertoOrigen;
	private Aeropuerto aeropuertoDestino;

	public BuscarEscalas(ArrayList<Aeropuerto> aeropuertos) {
		this.aeropuertos = aeropuertos;

		String[] aeropuertosOpciones = new String[aeropuertos.size()];
		int i = 0;
		for (Aeropuerto a : aeropuertos) {
			aeropuertosOpciones[i] = a.getCodigoIATA() + " - " + a.getNombre();
			i++;
		}

		setLayout(new BorderLayout(0, 12));
		getContentPane().setBackground(COLOR_FONDO);

		JPanel panelCabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 14));
		panelCabecera.setBackground(COLOR_NAVY);

		ImageIcon imagen = new ImageIcon(getClass().getResource("/recursos/logo.png"));
		Image img = imagen.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
		panelCabecera.add(new JLabel(new ImageIcon(img)));

		JPanel panelTitulos = new JPanel(new BorderLayout(0, 2));
		panelTitulos.setOpaque(false);
		JLabel titulo = new JLabel("BUSCADOR DE ESCALAS");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
		titulo.setForeground(Color.WHITE);
		JLabel subtitulo = new JLabel("Selecciona aeropuerto de origen y destino");
		subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
		subtitulo.setForeground(new Color(200, 215, 235));
		panelTitulos.add(titulo, BorderLayout.NORTH);
		panelTitulos.add(subtitulo, BorderLayout.SOUTH);
		panelCabecera.add(panelTitulos);

		// Tarjeta de búsqueda
		JPanel contenedorCentro = new JPanel(new BorderLayout(0, 15));
		contenedorCentro.setBackground(COLOR_FONDO);
		contenedorCentro.setBorder(BorderFactory.createEmptyBorder(10, 24, 24, 24));

		JPanel panelBusqueda = new JPanel(new GridBagLayout());
		panelBusqueda.setBackground(Color.WHITE);
		panelBusqueda.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(COLOR_BORDE, 1),
				BorderFactory.createEmptyBorder(18, 22, 18, 22)));

		JLabel lblOrigen = new JLabel("Origen");
		lblOrigen.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblOrigen.setForeground(COLOR_TEXTO);

		JLabel lblDestino = new JLabel("Destino");
		lblDestino.setFont(new Font("SansSerif", Font.BOLD, 13));
		lblDestino.setForeground(COLOR_TEXTO);

		JComboBox<String> origen = new JComboBox<>(aeropuertosOpciones);
		origen.setPreferredSize(new Dimension(280, 34));
		origen.setBackground(Color.WHITE);
		origen.setFont(new Font("SansSerif", Font.PLAIN, 13));

		JComboBox<String> destino = new JComboBox<>(aeropuertosOpciones);
		destino.setPreferredSize(new Dimension(280, 34));
		destino.setBackground(Color.WHITE);
		destino.setFont(new Font("SansSerif", Font.PLAIN, 13));

		JLabel lblFlecha = new JLabel("→");
		lblFlecha.setFont(new Font("SansSerif", Font.BOLD, 20));
		lblFlecha.setForeground(COLOR_BOTON);

		JButton botonBuscar = new JButton("Buscar escalas");
		botonBuscar.setPreferredSize(new Dimension(160, 34));
		botonBuscar.setBackground(COLOR_BOTON);
		botonBuscar.setForeground(Color.WHITE);
		botonBuscar.setFont(new Font("SansSerif", Font.BOLD, 13));
		botonBuscar.setFocusPainted(false);
		botonBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));

		GridBagConstraints gbc = new GridBagConstraints();
		gbc.insets = new Insets(2, 8, 2, 8);
		gbc.anchor = GridBagConstraints.WEST;

		gbc.gridx = 0;
		gbc.gridy = 0;
		panelBusqueda.add(lblOrigen, gbc);

		gbc.gridx = 2;
		panelBusqueda.add(lblDestino, gbc);

		gbc.gridy = 1;
		gbc.gridx = 0;
		panelBusqueda.add(origen, gbc);

		gbc.gridx = 1;
		gbc.insets = new Insets(2, 6, 2, 6);
		panelBusqueda.add(lblFlecha, gbc);

		gbc.gridx = 2;
		gbc.insets = new Insets(2, 8, 2, 8);
		panelBusqueda.add(destino, gbc);

		gbc.gridx = 3;
		gbc.insets = new Insets(2, 16, 2, 0);
		panelBusqueda.add(botonBuscar, gbc);

		// Tabla de resultados vacía (preparada con el mismo estilo que VentanaControlador)
		String[] columnas = { "Ruta", "Vuelo 1", "Escala en", "Vuelo 2", "Salida", "Llegada", "Duración total" };
		JTable tablaResultados = new JTable(new DefaultTableModel(columnas, 0));
		tablaResultados.setRowHeight(36);
		tablaResultados.setShowVerticalLines(false);
		tablaResultados.setGridColor(COLOR_BORDE);
		tablaResultados.getTableHeader().setDefaultRenderer((table, value, isSelected, hasFocus, row, column) -> {
			JLabel cabecera = new JLabel(value.toString(), JLabel.CENTER);
			cabecera.setOpaque(true);
			cabecera.setBackground(COLOR_NAVY);
			cabecera.setForeground(Color.WHITE);
			cabecera.setFont(cabecera.getFont().deriveFont(Font.BOLD));
			cabecera.setPreferredSize(new Dimension(0, 34));
			return cabecera;
		});

		JScrollPane scrollTabla = new JScrollPane(tablaResultados);
		scrollTabla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE, 1));
		scrollTabla.getViewport().setBackground(Color.WHITE);

		contenedorCentro.add(panelBusqueda, BorderLayout.NORTH);
		contenedorCentro.add(scrollTabla, BorderLayout.CENTER);

		add(panelCabecera, BorderLayout.NORTH);
		add(contenedorCentro, BorderLayout.CENTER);

		setTitle("Buscador de escalas");
		setSize(1000, 600);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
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
