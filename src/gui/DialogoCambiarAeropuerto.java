package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import domain.Aeropuerto;

public class DialogoCambiarAeropuerto extends JDialog
{
	private static final long serialVersionUID = 1L;

	//COLORES SELECCIONADOS CON (IA) ----- Estética general de proyecto
	private static final Color COLOR_FONDO = new Color(235, 241, 248);
	private static final Color COLOR_NAVY = new Color(16, 42, 67);
	private static final Color COLOR_BOTON = new Color(20, 75, 140);

	private Aeropuerto seleccionado = null;
	private final ArrayList<Aeropuerto> aeropuertos;
	private JTextField txtBuscar;
	private DefaultListModel<Aeropuerto> modelo;
	private JList<Aeropuerto> lista;

	public static Aeropuerto pedirAeropuerto(JFrame padre, ArrayList<Aeropuerto> aeropuertos, Aeropuerto actual)
	{
		DialogoCambiarAeropuerto dialogo = new DialogoCambiarAeropuerto(padre, aeropuertos, actual);
		dialogo.setVisible(true);
		return dialogo.seleccionado;
	}

	private DialogoCambiarAeropuerto(JFrame padre, ArrayList<Aeropuerto> aeropuertos, Aeropuerto actual)
	{
		super(padre, "Cambiar aeropuerto", true);
		this.aeropuertos = aeropuertos;

		setLayout(new BorderLayout(0, 10));
		getContentPane().setBackground(COLOR_FONDO);

		// Cabecera
		JPanel panelCabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
		panelCabecera.setBackground(COLOR_NAVY);
		JLabel lblTitulo = new JLabel("CAMBIAR AEROPUERTO");
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		lblTitulo.setForeground(Color.WHITE);
		panelCabecera.add(lblTitulo);

		// Centro: buscador + lista
		JPanel panelCentro = new JPanel(new BorderLayout(0, 8));
		panelCentro.setBackground(COLOR_FONDO);
		panelCentro.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));

		txtBuscar = new JTextField();
		txtBuscar.setPreferredSize(new Dimension(0, 30));

		JPanel panelBuscar = new JPanel(new BorderLayout(8, 0));
		panelBuscar.setBackground(COLOR_FONDO);
		panelBuscar.add(new JLabel("Buscar:"), BorderLayout.WEST);
		panelBuscar.add(txtBuscar, BorderLayout.CENTER);

		modelo = new DefaultListModel<>();
		lista = new JList<>(modelo);
		lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		lista.setFont(new Font("SansSerif", Font.PLAIN, 13));

		panelCentro.add(panelBuscar, BorderLayout.NORTH);
		panelCentro.add(new JScrollPane(lista), BorderLayout.CENTER);

		// Pie: botones
		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
		panelBotones.setBackground(COLOR_FONDO);

		JButton btnCancelar = new JButton("Cancelar");
		JButton btnAceptar = new JButton("Cambiar");
		btnAceptar.setBackground(COLOR_BOTON);
		btnAceptar.setForeground(Color.WHITE);
		btnAceptar.setOpaque(true);
		btnAceptar.setBorderPainted(false);

		panelBotones.add(btnCancelar);
		panelBotones.add(btnAceptar);

		add(panelCabecera, BorderLayout.NORTH);
		add(panelCentro, BorderLayout.CENTER);
		add(panelBotones, BorderLayout.SOUTH);

		// Filtrado interactivo al escribir
		txtBuscar.getDocument().addDocumentListener(new DocumentListener()
		{
			@Override
			public void insertUpdate(DocumentEvent e) { filtrar(); }
			@Override
			public void removeUpdate(DocumentEvent e) { filtrar(); }
			@Override
			public void changedUpdate(DocumentEvent e) { filtrar(); }
		});

		// Enter o doble clic para confirmar rápido
		txtBuscar.addActionListener(e -> confirmar());
		lista.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				if (e.getClickCount() == 2)
				{
					confirmar();
				}
			}
		});

		btnCancelar.addActionListener(e -> dispose());
		btnAceptar.addActionListener(e -> confirmar());

		filtrar();
		lista.setSelectedValue(actual, true);

		setSize(420, 360);
		setLocationRelativeTo(padre);
	}

	private void filtrar()
	{
		String texto = txtBuscar.getText().trim().toLowerCase();
		modelo.clear();

		for (Aeropuerto a : aeropuertos)
		{
			if (texto.isEmpty()
					|| a.getCodigoIATA().toLowerCase().contains(texto)
					|| a.getNombre().toLowerCase().contains(texto)
					|| a.getCiudad().toLowerCase().contains(texto)
					|| a.getPais().toLowerCase().contains(texto))
			{
				modelo.addElement(a);
			}
		}

		if (!modelo.isEmpty())
		{
			lista.setSelectedIndex(0);
		}
	}

	private void confirmar()
	{
		Aeropuerto sel = lista.getSelectedValue();
		if (sel != null)
		{
			seleccionado = sel;
			dispose();
		}
	}
}