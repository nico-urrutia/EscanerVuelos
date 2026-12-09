package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import domain.Aeropuerto;
import domain.Vuelo;

public class MenuPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	private static final Color AZUL_OSCURO = new Color(16, 42, 67);
	private static final Color GRIS_FONDO = new Color(244, 247, 251);
	private static final Color VERDE_CLARO = new Color(185, 242, 220);
	private static final Color COLOR_AEROPUERTOS = new Color(176, 58, 72); // Rojo vino (como tabla Aeropuertos)
	private static final Color COLOR_VUELOS = new Color(55, 90, 180);      // Azul intenso (como tabla Vuelos)


	public MenuPrincipal(ArrayList<Aeropuerto> aeropuertos, ArrayList<Vuelo> vuelos) {

		JPanel principal = new JPanel(new BorderLayout(0, 30));
		principal.setBackground(GRIS_FONDO);

		// ---------- Cabecera: logo + título ----------
		JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 18));
		cabecera.setBackground(AZUL_OSCURO);

		File archivoLogo = new File("resources/logo.png");
		if (archivoLogo.exists()) {
			Image img = new ImageIcon(archivoLogo.getPath()).getImage()
					.getScaledInstance(64, 64, Image.SCALE_SMOOTH);
			cabecera.add(new JLabel(new ImageIcon(img)));
		}

		JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
		textos.setOpaque(false);

		JLabel titulo = new JLabel("SKYPORT OPERATIONS");
		titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
		titulo.setForeground(Color.WHITE);

		JLabel subtitulo = new JLabel("Gestión de aeropuertos, vuelos y escalas");
		subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
		subtitulo.setForeground(new Color(200, 215, 235));

		textos.add(titulo);
		textos.add(subtitulo);
		cabecera.add(textos);

		principal.add(cabecera, BorderLayout.NORTH);

		// ---------- Tarjetas ----------
		JPanel tarjetas = new JPanel(new GridLayout(1, 3, 25, 0));
		tarjetas.setOpaque(false);
		tarjetas.setBorder(new EmptyBorder(10, 30, 30, 30));

		// En el constructor, cambia las llamadas así:
		tarjetas.add(crearTarjeta("AEROPUERTOS", "Llegadas y salidas",
				"resources/location.png", "Ver  aeropuertos", COLOR_AEROPUERTOS,
				e -> new VentanaInicial(aeropuertos, vuelos, "Aeropuertos")));

		tarjetas.add(crearTarjeta("VUELOS", "Seguimiento en el mapa",
				"resources/avion.png", "Ver  vuelos", COLOR_VUELOS,
				e -> new VentanaInicial(aeropuertos, vuelos, "Vuelos")));

		tarjetas.add(crearTarjeta("BUSCAR ESCALAS", "Rutas entre dos aeropuertos",
				"resources/volando.png", "Calcular ruta", VERDE_CLARO,
				e -> new BuscarEscalas(aeropuertos)));

		principal.add(tarjetas, BorderLayout.CENTER);

		// ---------- Ventana ----------
		setContentPane(principal);
		setTitle("Skyport Operations");
		setSize(950, 470);
		setResizable(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // El menú es el que cierra la aplicación
		setLocationRelativeTo(null);
		setIconImage(new ImageIcon("resources/logo.png").getImage());
		setVisible(true);
	}


	private JPanel crearTarjeta(String texto, String descripcion, String rutaIcono, String textoBoton, Color color, ActionListener accion) {
		JPanel tarjeta = new JPanel(new BorderLayout(0, 12));
		tarjeta.setBackground(Color.WHITE);
		tarjeta.setBorder(BorderFactory.createCompoundBorder(		//Ayuda de la IA
				new LineBorder(new Color(210, 220, 230), 1, true),
				new EmptyBorder(22, 18, 22, 18)));

		// Icono arriba
		Image img = new ImageIcon(rutaIcono).getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH);
		JLabel icono = new JLabel(new ImageIcon(img), SwingConstants.CENTER);
		tarjeta.add(icono, BorderLayout.NORTH);

		// Título y descripción en el centro
		JPanel centro = new JPanel(new GridLayout(2, 1, 0, 4));
		centro.setOpaque(false);

		JLabel lblTitulo = new JLabel(texto, SwingConstants.CENTER);
		lblTitulo.setFont(new Font("Arial", Font.BOLD, 20));
		lblTitulo.setForeground(AZUL_OSCURO);

		JLabel lblDescripcion = new JLabel(descripcion, SwingConstants.CENTER);
		lblDescripcion.setFont(new Font("Arial", Font.PLAIN, 13));
		lblDescripcion.setForeground(new Color(100, 116, 139));

		centro.add(lblTitulo);
		centro.add(lblDescripcion);
		tarjeta.add(centro, BorderLayout.CENTER);

		// Botón abajo
		JButton boton = new JButton(textoBoton);
		boton.setFont(new Font("Arial", Font.BOLD, 14));
		boton.setForeground(Color.WHITE);
		boton.setBackground(color);
		boton.setOpaque(true);
		boton.setBorderPainted(false);
		boton.setBorder(new EmptyBorder(10, 15, 10, 15));
		boton.setFocusPainted(false);
		boton.addActionListener(accion);
		tarjeta.add(boton, BorderLayout.SOUTH);

		return tarjeta;
	}
}