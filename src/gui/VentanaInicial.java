package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

import domain.Aeropuerto;
import domain.SesionUsuario;
import domain.Vuelo;
import logger.Log;
import observer.GestorEventos;
import observer.IObserverVuelos;


public class VentanaInicial extends JFrame implements IObserverVuelos
{

	private static final long serialVersionUID = 1L;
	private ArrayList<Aeropuerto> aeropuertos;
	private ArrayList<Vuelo> vuelos;
	private JTable tabla = new JTable();
	private JComboBox<String> comboPais;
	private JTextField campoCiudad;
	private TableCellRenderer rendererAeropuerto;
	private JComboBox<String> comboOrigen;
	private JComboBox<String> comboDestino;
	private TableCellRenderer rendererVuelos;
	private JButton btnLogin;
	private JButton btnRegistro;
	private JPanel panelUsuario;
	private JPanel cabecera;
	private int columnaOver = -1;  

	public VentanaInicial(ArrayList<Aeropuerto> aeropuertos, ArrayList<Vuelo> vuelos)
	{
		this(aeropuertos, vuelos, "Aeropuertos");
	}

	// Constructor nuevo: modoInicial puede ser "Aeropuertos" o "Vuelos"
	public VentanaInicial(ArrayList<Aeropuerto> aeropuertos, ArrayList<Vuelo> vuelos, String modoInicial)
	{
		this.aeropuertos = aeropuertos;
		this.vuelos = vuelos;
		JPanel panelPrincipal = new JPanel(new BorderLayout());

		// NORTH: cabecera con logo y título
		JPanel panelTitulo = new JPanel(new FlowLayout(FlowLayout.CENTER));
		File archivoLogo = new File("resources/logo.png");
		if (archivoLogo.exists())
		{
			ImageIcon icono = new ImageIcon(archivoLogo.getPath());
			// Imagen escalada a 80x80 píxeles con IA
			Image img = icono.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
			panelTitulo.add(new JLabel(new ImageIcon(img)));
		}
		else
		{
			Log.LOG.warning("No se encuentra la imagen resources/logo.png");
		}
		JLabel titulo = new JLabel("SKYPORT OPERATIONS", JLabel.CENTER);
		titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
		panelTitulo.add(titulo);
		
		// Botones de usuario
		btnLogin = new JButton("Iniciar sesión");
		btnLogin.setFont(new Font("SansSerif", Font.BOLD, 12));
		btnLogin.setFocusPainted(false);

		btnRegistro = new JButton("Crear usuario");
		btnRegistro.setFont(new Font("SansSerif", Font.BOLD, 12));
		btnRegistro.setFocusPainted(false);

		// Panel que agrupa los dos botones
		panelUsuario = new JPanel();
		panelUsuario.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 30));
		panelUsuario.add(btnLogin);
		panelUsuario.add(btnRegistro);

		// Cabecera completa: título centrado + botones a la derecha
		cabecera = new JPanel();
		cabecera.setLayout(new BorderLayout());
		cabecera.add(panelTitulo, BorderLayout.CENTER);
		cabecera.add(panelUsuario, BorderLayout.EAST);

		panelPrincipal.add(cabecera, BorderLayout.NORTH);

		// Listener del botón de login 
		btnLogin.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				if (SesionUsuario.haIniciadoSesion())
				{
					SesionUsuario.cerrar();
					actualizarCabecera();
				}
				else
				{
					abrirLogin();
				}
			}
		});

		// Listener del botón de registro
		btnRegistro.addActionListener(new ActionListener()
		{
			@Override
			public void actionPerformed(ActionEvent e)
			{
				abrirRegistro();
			}
		});
		
		// CENTER: búsqueda arriba, tabla abajo
		JPanel panelCentro = new JPanel(new BorderLayout());

		// PARTE DE ARRIBA: búsqueda
		String[] opcionesBusqueda = { "Aeropuertos", "Vuelos" };
		JComboBox<String> comboBoxBusqueda = new JComboBox<>(opcionesBusqueda);
		JPanel panelBusqueda = new JPanel();
		panelBusqueda.add(new JLabel("Buscar por:"));
		panelBusqueda.add(comboBoxBusqueda);
		
		// Uso de CardLayout para cambiar entre filtros de aeropuertos y vuelos con IA
		CardLayout cartas = new CardLayout();
		JPanel panelFiltros = new JPanel(cartas);

		// Obtener lista de países únicos
		
		Set<String> paises = new TreeSet<>();
		for (Aeropuerto aeropuerto : aeropuertos)
		{
			paises.add(aeropuerto.getPais());
		}

		// Obtener lista de códigos de aeropuerto
		
		Set<String> codigos = new TreeSet<>();
		for (Aeropuerto aeropuerto : aeropuertos)
		{
			codigos.add(aeropuerto.getCodigoIATA());
		}

		// Filtros para aeropuertos
		
		JPanel filtrosAeropuerto = new JPanel();
		comboPais = new JComboBox<>();
		agregarDatos(comboPais, paises);
		campoCiudad = new JTextField(15);
		filtrosAeropuerto.add(new JLabel("País:"));
		filtrosAeropuerto.add(comboPais);
		filtrosAeropuerto.add(new JLabel("Ciudad:"));
		filtrosAeropuerto.add(campoCiudad);

		// Filtros para vuelos

		JPanel filtrosVuelo = new JPanel();
		comboOrigen = new JComboBox<>();
		agregarDatos(comboOrigen, codigos);
		comboDestino = new JComboBox<>();
		agregarDatos(comboDestino, codigos);
		filtrosVuelo.add(new JLabel("Origen:"));
		filtrosVuelo.add(comboOrigen);
		filtrosVuelo.add(new JLabel("Destino:"));
		filtrosVuelo.add(comboDestino);
		panelFiltros.add(filtrosAeropuerto, "Aeropuertos");
		panelFiltros.add(filtrosVuelo, "Vuelos");
		JPanel panelNorte = new JPanel(new BorderLayout());
		panelNorte.add(panelFiltros, BorderLayout.CENTER);
		panelNorte.add(panelBusqueda, BorderLayout.NORTH);
		panelCentro.add(panelNorte, BorderLayout.NORTH);

		// PARTE ABAJO: tabla

		tabla = new JTable(new ModeloAeropuerto(aeropuertos));
		panelCentro.add(new JScrollPane(tabla), BorderLayout.CENTER);
		tabla.setGridColor(new Color(215, 222, 235));
		tabla.setRowHeight(34);

		// RENDERERS

		TableCellRenderer rendererCabecera = new TableCellRenderer()
		{
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
			{
				
				JLabel label = new JLabel(value.toString());
				label.setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
				label.setHorizontalAlignment(JLabel.CENTER);
				label.setPreferredSize(new Dimension(0, 32));
				label.setOpaque(true);
				if (table.getModel() instanceof ModeloVuelo)
				{
					label.setBackground(new Color(55, 90, 180));
				}
				else
				{
					label.setBackground(new Color(176, 58, 72));
				}
				
				label.setForeground(column == columnaOver ? Color.BLACK : Color.WHITE);
				
				return label;
			}
		};

		this.tabla.getTableHeader().setDefaultRenderer(rendererCabecera);

		JTableHeader cabeceraTabla = this.tabla.getTableHeader();

		MouseAdapter hover = new MouseAdapter()
		{
			@Override
			public void mouseMoved(MouseEvent e)
			{
				columnaOver = cabeceraTabla.columnAtPoint(e.getPoint());
				cabeceraTabla.repaint();
			}

			@Override
			public void mouseExited(MouseEvent e)
			{
				columnaOver = -1;
				cabeceraTabla.repaint();
			}
		};
		
		cabeceraTabla.addMouseMotionListener(hover);
		cabeceraTabla.addMouseListener(hover);
		
		
		rendererAeropuerto = (table, value, isSelected, hasFocus, row, column) ->
		{
			JLabel label = new JLabel(value.toString());
			label.setHorizontalAlignment(JLabel.CENTER);
			label.setOpaque(true);
			label.setForeground(new Color(30, 41, 59));
			if (row % 2 == 0)
			{
				label.setBackground(Color.WHITE);
			}
			else
			{
				label.setBackground(new Color(251, 238, 238));
			}
			if (isSelected)
			{
				label.setBackground(new Color(176, 58, 72));
				label.setForeground(Color.WHITE);
			}
			return label;
		};

		rendererVuelos = (JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) ->
		{
			JLabel label = new JLabel();
			label.setHorizontalAlignment(JLabel.CENTER);
			label.setOpaque(true);
			label.setText(value != null ? value.toString() : "");
			label.setForeground(new Color(30, 41, 59));
			if (table.getModel() instanceof ModeloVuelo)
			{
				if (row % 2 == 0)
				{
					label.setBackground(Color.WHITE);
				}
				else
				{
					label.setBackground(new Color(236, 241, 252));
				}

				if (isSelected)
				{
					label.setBackground(new Color(55, 90, 180));
					label.setForeground(Color.WHITE);
				}


				if (column == 0)
				{
					String ruta = "resources/logos_aerolineas/"
							+ value.toString()
							+ ".png";

					if (new File(ruta).exists())
					{
						Image img = new ImageIcon(ruta).getImage().getScaledInstance(24, 24,
								Image.SCALE_SMOOTH);
						label.setIcon(new ImageIcon(img));
						label.setText("");
					}
				}

				if (column == 6)
				{
					if (Boolean.FALSE.equals(value))
					{
						label.setIcon(new ImageIcon("resources/enPista.png"));
						label.setText("");
						label.setToolTipText("EN PISTA");
					}
					else
					{
						label.setIcon(new ImageIcon("resources/volando.png"));
						label.setText("");
						label.setToolTipText("VOLANDO");
					}
				}
			}
			return label;
		};

		// Evento de ratón (Doble clic en filas)

		tabla.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent evt)
			{
				if (evt.getClickCount() == 2)
				{
					int fila = tabla.rowAtPoint(evt.getPoint());
					if (fila != -1)
					{
						if (tabla.getModel() instanceof ModeloVuelo)
						{
							
							ModeloVuelo filaSeleccionada = (ModeloVuelo) tabla.getModel();
							new TrackerVuelo(filaSeleccionada.getVuelo(fila));
							
						}
						else if (tabla.getModel() instanceof ModeloAeropuerto)
						{
							
							ModeloAeropuerto filaSeleccionada = (ModeloAeropuerto) tabla.getModel();
							Aeropuerto aeropuerto = filaSeleccionada.getAeropuerto(fila);
							SeleccionarPantallaAeropuerto.mostrar(VentanaInicial.this, aeropuerto);
							actualizarCabecera();
							
							}
					}
				}
			}
		});

		
		
		tabla.setDefaultRenderer(Object.class, rendererAeropuerto);

		//Filtrado aeropuertos y vuelos según la selección de los combos de búsqueda y los campos de texto

		
		comboPais.addActionListener(e -> aplicarFiltrosAeropuertos());
		campoCiudad.addKeyListener(new KeyAdapter()
		{
			@Override
			public void keyReleased(KeyEvent e)
			{
				aplicarFiltrosAeropuertos();
			}
		});
		comboOrigen.addActionListener(e -> aplicarFiltrosVuelos());
		comboDestino.addActionListener(e -> aplicarFiltrosVuelos());
		comboBoxBusqueda.addActionListener(e ->
		{
			cartas.show(panelFiltros, (String) comboBoxBusqueda.getSelectedItem());
			
			if ("Aeropuertos".equals(comboBoxBusqueda.getSelectedItem()))
			{
				aplicarFiltrosAeropuertos();
			}
			else
			{
				aplicarFiltrosVuelos();
			}
		});
		
		// Para evitar que se renderize distinto al principio
		
		aplicarFiltrosAeropuertos();
		
		// Si viene "Vuelos", ejecuta el listener y cambia de modo
		
		comboBoxBusqueda.setSelectedItem(modoInicial);
		tabla.setShowVerticalLines(false);
		panelPrincipal.add(panelCentro, BorderLayout.CENTER);

		//Ventana 

		this.setResizable(true);
		setContentPane(panelPrincipal);
		setTitle("Skyport Operations");
		setSize(950, 600);
		
		// Ahora quien cierra la aplicación es el MenuPrincipal
		
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setLocationRelativeTo(null);
		ImageIcon imagen = new ImageIcon("resources/logo.png");
		setIconImage(imagen.getImage());
		actualizarCabecera();
		setVisible(true);

	    GestorEventos.getInstance().suscribir(this);//suscribirlo, y al cerrar, desuscribir

	    addWindowListener(new WindowAdapter()
	    {
	        @Override
	        public void windowClosed(WindowEvent e)
	        {
	            GestorEventos.getInstance().desuscribir(VentanaInicial.this);
	        }
	    });
	}

	private void aplicarFiltrosAeropuertos()
	{
		
		String pais = (String) comboPais.getSelectedItem();
		String ciudad = campoCiudad.getText().trim().toLowerCase();
		ArrayList<Aeropuerto> listaAeropuertos = new ArrayList<>();
		for (Aeropuerto a : this.aeropuertos)
		{
			boolean cumplePais = "Todos".equals(pais)
					|| a.getPais().equals(pais);
			boolean cumpleCiudad = a.getCiudad().toLowerCase().contains(ciudad);
			if (cumplePais && cumpleCiudad)
			{
				listaAeropuertos.add(a);
			}
		}

		tabla.setModel(new ModeloAeropuerto(listaAeropuertos));
		
		tabla.setDefaultRenderer(Object.class, rendererAeropuerto);
		
		tabla.getColumnModel().getColumn(1).setPreferredWidth(200);
	}

	private void aplicarFiltrosVuelos()
	{
		String origen = (String) comboOrigen.getSelectedItem();
		
		String destino = (String) comboDestino.getSelectedItem();
		
		ArrayList<Vuelo> listaVuelos = new ArrayList<>();
		
		for (Vuelo v : this.vuelos)
		{
			boolean cumpleOrigen = "Todos".equals(origen)
					|| v.getAeropuertoOrigen().getCodigoIATA().equals(origen);
			boolean cumpleDestino = "Todos".equals(destino)
					|| v.getAeropuertoDestino().getCodigoIATA().equals(destino);
			if (cumpleOrigen && cumpleDestino)
			{
				listaVuelos.add(v);
			}
		}

		tabla.setModel(new ModeloVuelo(listaVuelos));
		tabla.setDefaultRenderer(Object.class, rendererVuelos);
	}

	private void agregarDatos(JComboBox<String> comboBox, Set<String> datos)
	{
		comboBox.addItem("Todos");
		for (String dato : datos)
		{
			comboBox.addItem(dato);
		}
	}
	private void abrirLogin()
	{
		if (DialogoLogin.pedirLogin(this))
		{
			actualizarCabecera();
			abrirUltimoAeropuerto();
		}
	}

	// Si el controlador ya visitó algún aeropuerto, lo abre directamente
	
	private void abrirUltimoAeropuerto()
	{
		String codigo = SesionUsuario.getUltimoAeropuerto();
		if (codigo == null)
		{
			return;   // primer login: no hay nada guardado
		}

		for (Aeropuerto a : aeropuertos)
		{
			if (a.getCodigoIATA().equals(codigo))
			{
				new VentanaControlador(a);
				return;
			}
		}
	}

	private void abrirRegistro()
	{
		DialogoRegistro.pedirRegistro(this);
	}

	private void actualizarCabecera()
	{
		if (SesionUsuario.haIniciadoSesion())
		{
			btnLogin.setText("Cerrar sesión (" + SesionUsuario.getUsuario() + ")");
			btnRegistro.setVisible(false);
		}
		else
		{
			btnLogin.setText("Iniciar sesión");
			btnRegistro.setVisible(true);
		}
		panelUsuario.revalidate();
		panelUsuario.repaint();
	}
    @Override
    public void onVuelosActualizados(List<Vuelo> vuelosModificados)
    {
        if (tabla.getModel() instanceof ModeloVuelo)
        {
            ((ModeloVuelo) tabla.getModel()).fireTableDataChanged();//Sirve para no perder la seleccion del usuario. Es como aplicarFiltrosVuelos
        }
    }

}