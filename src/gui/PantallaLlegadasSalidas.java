package gui;

import java.awt.BorderLayout;

import observer.GestorEventos;
import observer.IObserverVuelos;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.EstadoVuelo;
import domain.Vuelo;

public class PantallaLlegadasSalidas implements IObserverVuelos{
	private String modalidad;
	private String[] columnas;
	
	private DefaultTableModel modelo;
	private JTable tabla;

	private List<Vuelo> vuelos;
	private List<Vuelo> vuelosFiltrados;
	private TipoInformacion tipoInfo;
	private Aeropuerto aeropuerto;
	private JFrame ventana;
	
	// Paleta estilo panel mecánico / LED de aeropuerto (FIDS)      Colores seleccionados con IA
	// Negro carbón profundo (fila par)
	private final Color negroFondo     = new Color(12, 12, 14);
	// Gris muy oscuro (fila impar / efecto cebra)
	private final Color negroAlterno   = new Color(22, 22, 26);
	// Negro puro para cabeceras y texto sobre amarillo
	private final Color negroOscuro    = new Color(8, 8, 10);
	// Amarillo ámbar/LED clásico de aeropuerto
	private final Color amarilloLed    = new Color(255, 204, 0);
	// Blanco suave para textos secundarios
	private final Color blancoHielo    = new Color(240, 240, 245);
	// Líneas divisoras sutiles
	private final Color grisBorde      = new Color(45, 45, 52);
	// Resaltado ámbar oscuro al seleccionar fila
	private final Color seleccion      = new Color(55, 48, 15);

	// Colores semánticos para la columna ESTADO
	// Verde LED
	private final Color colorATiempo   = new Color(74, 222, 128);
	// Naranja ámbar intenso
	private final Color colorRetrasado = new Color(251, 146, 60);
	// Rojo coral brillante
	private final Color colorCancelado = new Color(248, 113, 113);
	
	// Declaración del panel y componentes
	JPanel panelPrincipal = new JPanel(new BorderLayout());
	JLabel titulo = new JLabel();
	ImageIcon imagenAvion = new ImageIcon("resources/volando.png");

	// Constructor
	public PantallaLlegadasSalidas(List<Vuelo> vuelos, Aeropuerto aeropuerto, TipoInformacion tipoInfo)
	{
		
		modalidad = (tipoInfo == TipoInformacion.SALIDAS) ? "Destino" : "Origen";
		this.tipoInfo = tipoInfo;
		this.aeropuerto = aeropuerto;
		this.vuelos = vuelos;
		this.vuelosFiltrados = filtrarVuelos(vuelos);
		this.columnas = new String[] {"HORA", modalidad.toUpperCase(), "VUELO", "PUERTA", "ESTADO"};
		
		// Crear label parte superior
		titulo.setIcon(imagenAvion);
		titulo.setText("  "
				+ this.tipoInfo.toString()
				+ "  |  "
				+ this.aeropuerto.getNombre().toUpperCase() 
				+ ", "
				+ this.aeropuerto.getCiudad().toUpperCase()
				+ " ("
				+ this.aeropuerto.getCodigoIATA()
				+ ")  ▾");
		titulo.setBackground(amarilloLed);
		titulo.setForeground(negroOscuro);
		titulo.setFont(new Font("SansSerif", Font.BOLD, 16));
		titulo.setHorizontalTextPosition(JLabel.RIGHT);
		titulo.setIconTextGap(10);
		titulo.setOpaque(true);
		titulo.setCursor(new Cursor(Cursor.HAND_CURSOR));
		titulo.setToolTipText("Haz clic para cambiar entre Llegadas y Salidas");
		titulo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 3, 0, negroOscuro),
				BorderFactory.createEmptyBorder(12, 16, 12, 16)
		));

		// Añadir listener al título
		titulo.addMouseListener(new MouseAdapter()
		{
			@Override
			public void mouseClicked(MouseEvent e)
			{
				String[] opciones = {"LLEGADAS", "SALIDAS"};
				int seleccion = JOptionPane.showOptionDialog(
						ventana,
						"Selecciona la modalidad que deseas visualizar:",
						"Cambiar Vista",
						JOptionPane.DEFAULT_OPTION,
						JOptionPane.QUESTION_MESSAGE,
						null,
						opciones,
						tipoInfo == TipoInformacion.SALIDAS ? "SALIDAS" : "LLEGADAS"
				);
				
				if (seleccion == 0 && tipoInfo != TipoInformacion.LLEGADAS)
				{
					actualizarVista(TipoInformacion.LLEGADAS);
				}
				else if (seleccion == 1 && tipoInfo != TipoInformacion.SALIDAS)
				{
					actualizarVista(TipoInformacion.SALIDAS);
				}
			}
		});
		
		// Tabla de datos (modelo no editable para evitar modificaciones)
		this.modelo = new DefaultTableModel(columnas, 0)
		{
			private static final long serialVersionUID = 1L;
			@Override
			public boolean isCellEditable(int row, int column)
			{
				return false;
			}
		};
		this.tabla = new JTable(this.modelo);
		cargarDatosTabla();
		
		// Configuración visual de la tabla
		tabla.setRowHeight(38);
		tabla.setShowVerticalLines(false);
		tabla.setShowHorizontalLines(true);
		tabla.setGridColor(grisBorde);
		tabla.setIntercellSpacing(new Dimension(0, 1));
		tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabla.setFillsViewportHeight(true);
		tabla.setBackground(negroFondo);
		tabla.setDefaultRenderer(Object.class, miRendererCeldas);

		// Configurar cabecera
		tabla.getTableHeader().setDefaultRenderer(miRendererHeader);
		tabla.getTableHeader().setReorderingAllowed(false);
		tabla.getTableHeader().setPreferredSize(new Dimension(0, 36));

		// Ajustar proporciones de columnas
		// HORA
		tabla.getColumnModel().getColumn(0).setPreferredWidth(90);
		// DESTINO / ORIGEN
		tabla.getColumnModel().getColumn(1).setPreferredWidth(260);
		// VUELO
		tabla.getColumnModel().getColumn(2).setPreferredWidth(100);
		// PUERTA
		tabla.getColumnModel().getColumn(3).setPreferredWidth(80);
		// ESTADO
		tabla.getColumnModel().getColumn(4).setPreferredWidth(150);

		// Configurar panel y ScrollPane
		panelPrincipal.add(titulo, BorderLayout.NORTH);
		panelPrincipal.setBackground(negroFondo);
		
		JScrollPane scrollPane = new JScrollPane(tabla);
		scrollPane.setBackground(negroFondo);
		scrollPane.getViewport().setBackground(negroFondo);
		scrollPane.setBorder(BorderFactory.createEmptyBorder());
		
		JPanel esquina = new JPanel();
		esquina.setBackground(negroOscuro);
		scrollPane.setCorner(JScrollPane.UPPER_RIGHT_CORNER, esquina);
		
		panelPrincipal.add(scrollPane, BorderLayout.CENTER);
		
		// ---------- Ventana ----------
		ventana = new JFrame(this.tipoInfo.toString()
				+ " ("
				+ this.aeropuerto.getCodigoIATA()
				+ ")");
		ventana.setContentPane(panelPrincipal);
		ventana.setSize(850, 560);
		ventana.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		ventana.setLocationRelativeTo(null);
		ImageIcon icono = new ImageIcon("resources/logo.png");
		ventana.setIconImage(icono.getImage());
		ventana.setVisible(true);
		GestorEventos.getInstance().suscribir(this);
	    ventana.addWindowListener(new WindowAdapter()
	    {
	        @Override
	        public void windowClosed(WindowEvent e)
	        {
	            GestorEventos.getInstance().desuscribir(PantallaLlegadasSalidas.this);
	        }
	    });
		}
	
	

		
		
	
	// Método para filtrar aviones
	public List<Vuelo> filtrarVuelos(List<Vuelo> vuelos)
	{
		List<Vuelo> vuelosFiltrados = new ArrayList<Vuelo>();
		for (Vuelo vuelo : vuelos)
		{
			if (this.tipoInfo == TipoInformacion.SALIDAS)
			{
				if (vuelo.getAeropuertoOrigen().equals(this.aeropuerto))
				{
					vuelosFiltrados.add(vuelo);
				}
			}
			else
			{
				if (vuelo.getAeropuertoDestino().equals(this.aeropuerto))
				{
					vuelosFiltrados.add(vuelo);
				}
			}
		}
		return vuelosFiltrados;
	}
	
	// Método cambio LLEGADAS : SALIDAS
	private void actualizarVista(TipoInformacion nuevoTipo)
	{
		ventana.dispose();
		List<Vuelo> lista;
		if (nuevoTipo == TipoInformacion.SALIDAS)
		{
			lista = aeropuerto.getSalidas();
		}
		else
		{
			lista = aeropuerto.getLlegadas();
		}
		new PantallaLlegadasSalidas(lista, aeropuerto, nuevoTipo);
	}
	
	// Renderer para cabecera
	TableCellRenderer miRendererHeader = (table, value, isSelected, hasFocus, row, column) ->
	{
		JLabel header = new JLabel(value != null ? value.toString().toUpperCase() : "");
		header.setOpaque(true);
		header.setHorizontalAlignment(column == 1
				? SwingConstants.LEFT
				: SwingConstants.CENTER);
		header.setBackground(negroOscuro);
		header.setForeground(new Color(180, 180, 190));
		header.setFont(new Font("Monospaced", Font.BOLD, 13));
		header.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 2, 0, amarilloLed),
				BorderFactory.createEmptyBorder(0, 12, 0, 12)
		));
		return header;
	};
	
	// Renderer para las celdas
	TableCellRenderer miRendererCeldas = new DefaultTableCellRenderer()
	{
		private static final long serialVersionUID = 1L;

		@Override
		public Component getTableCellRendererComponent(
				JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column)
		{
			
			JLabel cell = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
			String texto = value != null ? value.toString() : "";

			cell.setFont(new Font("Monospaced", Font.BOLD, 14));
			cell.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
			cell.setHorizontalAlignment(column == 1
					? SwingConstants.LEFT
					: SwingConstants.CENTER);

			// Colores de fondo alternos
			if (isSelected)
			{
				cell.setBackground(seleccion);
			}
			else
			{
				cell.setBackground(row % 2 == 0 ? negroFondo : negroAlterno);
			}

			// Colores según la columna
			switch (column)
			{
				// HORA
				case 0:
					cell.setForeground(blancoHielo);
					break;
				// DESTINO / ORIGEN
				case 1:
					cell.setForeground(amarilloLed);
					break;
				// CÓDIGO DE VUELO
				case 2:
					cell.setForeground(blancoHielo);
					break;
				// PUERTA
				case 3:
					cell.setForeground(amarilloLed);
					break;
				// ESTADO
				case 4:
					if (texto.contains("TIEMPO"))
					{
						cell.setForeground(colorATiempo);
					}
					else if (texto.contains("RETRASADO"))
					{
						cell.setForeground(colorRetrasado);
					}
					else if (texto.contains("CANCELADO"))
					{
						cell.setForeground(colorCancelado);
					}
					else
					{
						cell.setForeground(amarilloLed);
					}
					break;
				default:
					cell.setForeground(Color.WHITE);
			}

			return cell;
		}
	};
	
	public enum TipoInformacion
	{
		SALIDAS, LLEGADAS
	}
	
	// Programa principal para pruebas
	public static void main(String[] args)
	{
		Aerolinea aerolinea = new Aerolinea(
				"Iberia", "España", "IB",
				new ArrayList<>(), new ArrayList<>());

		Aeropuerto madrid = new Aeropuerto(
				"MAD", "Adolfo Suárez Madrid-Barajas",
				"Madrid", "España",
				40.4936, -3.5668, 4);

		Aeropuerto nuevaYork = new Aeropuerto(
				"JFK", "John F. Kennedy",
				"Nueva York", "Estados Unidos",
				40.6413, -73.7781, 6);

		Aeropuerto londres = new Aeropuerto(
				"LHR", "Heathrow",
				"Londres", "Reino Unido",
				51.4700, -0.4543, 5);

		Aeropuerto paris = new Aeropuerto(
				"CDG", "Charles de Gaulle",
				"París", "Francia",
				49.0097, 2.5479, 5);

		Aeropuerto bilbao = new Aeropuerto(
				"BIO", "Aeropuerto de Bilbao",
				"Bilbao", "España",
				43.3011, -2.9106, 2);

		Avion avion1 = new Avion(
				"EC-ABC", "Airbus A320",
				aerolinea, null, true,
				new ArrayList<>());

		Avion avion2 = new Avion(
				"EC-DEF", "Airbus A321",
				aerolinea, null, true,
				new ArrayList<>());

		Avion avion3 = new Avion(
				"EC-GHI", "Airbus A350",
				aerolinea, null, true,
				new ArrayList<>());

		List<Vuelo> vuelos = new ArrayList<>();

		Vuelo vuelo1 = new Vuelo(
				"IB123", 20, 30, 45.0f,
				aerolinea, avion1,
				new ArrayList<>(),
				madrid, nuevaYork,
				LocalTime.of(10, 0),
				LocalTime.of(14, 0),
				EstadoVuelo.A_TIEMPO);

		Vuelo vuelo2 = new Vuelo(
				"IB456", 40, 60, 90.0f,
				aerolinea, avion2,
				new ArrayList<>(),
				madrid, londres,
				LocalTime.of(11, 30),
				LocalTime.of(13, 15),
				EstadoVuelo.RETRASADO);

		Vuelo vuelo3 = new Vuelo(
				"IB789", 80, 100, 180.0f,
				aerolinea, avion3,
				new ArrayList<>(),
				madrid, paris,
				LocalTime.of(15, 0),
				LocalTime.of(17, 10), 
				EstadoVuelo.A_TIEMPO);

		Vuelo vuelo4 = new Vuelo(
				"IB321", 120, 50, 270.0f,
				aerolinea, avion1,
				new ArrayList<>(),
				bilbao, madrid,
				LocalTime.of(9, 15),
				LocalTime.of(10, 20),
				EstadoVuelo.CANCELADO);

		Vuelo vuelo5 = new Vuelo(
				"IB654", 200, 80, 315.0f,
				aerolinea, avion2,
				new ArrayList<>(),
				paris, madrid,
				LocalTime.of(18, 45),
				LocalTime.of(20, 50),
				EstadoVuelo.RETRASADO);

		avion1.setVuelo(vuelo1);
		avion2.setVuelo(vuelo2);
		avion3.setVuelo(vuelo3);

		vuelos.add(vuelo1);
		vuelos.add(vuelo2);
		vuelos.add(vuelo3);
		vuelos.add(vuelo4);
		vuelos.add(vuelo5);

		new PantallaLlegadasSalidas(vuelos, madrid, TipoInformacion.LLEGADAS);
	}
	
	private void cargarDatosTabla()
	{
		this.vuelosFiltrados = filtrarVuelos(this.vuelos);
		this.modelo.setRowCount(0);
		for (Vuelo vuelo : this.vuelosFiltrados)
		{
			String puerta;
			if (tipoInfo == TipoInformacion.SALIDAS)
			{
				puerta = vuelo.getPuertaEmbarque();
			}
			else
			{
				puerta = vuelo.getPuertaLlegada();
			}
			if (puerta == null)
			{
				puerta = "-";
			}
			
			String estado = vuelo.getEstado().toString().replace("_", " ");
			
			if (tipoInfo.equals(TipoInformacion.SALIDAS))
			{
				modelo.addRow(new Object[]
				{
						vuelo.getHoraSalida(),
						vuelo.getAeropuertoDestino().getCiudad().toUpperCase()
						+ " ("
						+ vuelo.getAeropuertoDestino().getCodigoIATA()
						+ ")",
						vuelo.getCodVuelo(),
						puerta,
						estado
				});
			}
			else
			{
				modelo.addRow(new Object[]
				{
						vuelo.getHoraLlegada(),
						vuelo.getAeropuertoOrigen().getCiudad().toUpperCase()
						+ " ("
						+ vuelo.getAeropuertoOrigen().getCodigoIATA()
						+ ")",
						vuelo.getCodVuelo(),
						puerta,
						estado
				});
			}
		}
	}
	
	@Override
	public void onVuelosActualizados(List<Vuelo> vuelosModificados) {
		cargarDatosTabla();//Ahora solo recarga los datos cuando el observer le avisa de que ha habido un cambio
	}

	private class HiloActualizacion extends Thread
	{
		private volatile boolean activo = true;
		
		public void detener()
		{
			activo = false;
			this.interrupt();
		}
		
		@Override
		public void run()
		{
			while (activo)
			{
				try
				{
					Thread.sleep(10000);
				}
				catch (InterruptedException e)
				{
					Thread.currentThread().interrupt();
					break;
				}
				if (!activo)
				{
					break;
				}
				SwingUtilities.invokeLater(() -> cargarDatosTabla());
			}
		}
	}
}