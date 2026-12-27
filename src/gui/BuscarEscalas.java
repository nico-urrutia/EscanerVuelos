package gui;

import java.awt.BorderLayout;
import javax.swing.JSplitPane;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import db.GestorBD;
import domain.Aeropuerto;
import domain.Vuelo;
import logger.Log;

public class BuscarEscalas extends JFrame
{
    private static final long serialVersionUID = 1L;

    private static final Color COLOR_FONDO = new Color(235, 241, 248);
    private static final Color COLOR_NAVY = new Color(16, 42, 67);
    private static final Color COLOR_BOTON = new Color(20, 75, 140);
    private static final Color COLOR_TEXTO = new Color(30, 41, 59);
    private static final Color COLOR_BORDE = new Color(215, 222, 235);
	private static final Color COLOR_ESCALAS = new Color(34, 120, 82);
    private static final Color COLOR_ESCALAS_CLARO = new Color(234, 246, 239);


    public ArrayList<Aeropuerto> aeropuertos;

    private Aeropuerto aeropuertoOrigen;
    private Aeropuerto aeropuertoDestino;
    
    private List<Aeropuerto> escalasSeleccionadas = new ArrayList<>();
    private ArrayList<ArrayList<Vuelo>> rutasActuales = new ArrayList<>();

    private ModeloEscalas modeloTabla;
    private JTable tablaResultados;
    private JLabel lblResultados;
    private int columnaOver = -1;  
    private JPanel panelMapa;

    public BuscarEscalas(ArrayList<Aeropuerto> aeropuertos)
    {
        this.aeropuertos = aeropuertos;
        setLayout(new BorderLayout(0, 12));
        getContentPane().setBackground(COLOR_FONDO);

        // Cabecera
        JPanel panelCabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 14));
        panelCabecera.setBackground(COLOR_NAVY);

        ImageIcon imagen = new ImageIcon("resources/logo.png");
        Image img = imagen.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH);
        panelCabecera.add(new JLabel(new ImageIcon(img)));

        JPanel panelTitulos = new JPanel(new BorderLayout(0, 2));
        panelTitulos.setOpaque(false);

        JLabel titulo = new JLabel("BUSCADOR DE ESCALAS Y COMPRA DE BILLETES");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel("Selecciona aeropuerto de origen y destino");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(200, 215, 235));

        panelTitulos.add(titulo, BorderLayout.NORTH);
        panelTitulos.add(subtitulo, BorderLayout.SOUTH);
        panelCabecera.add(panelTitulos);

        // Centro
        JPanel contenedorCentro = new JPanel(new BorderLayout(0, 15));
        contenedorCentro.setBackground(COLOR_FONDO);
        contenedorCentro.setBorder(BorderFactory.createEmptyBorder(10, 24, 24, 24));

        JPanel panelBusqueda = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 15));
        panelBusqueda.setBackground(Color.WHITE);
        panelBusqueda.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(COLOR_BORDE, 1),
                        BorderFactory.createEmptyBorder(10, 15, 10, 15)
                )
        );

        JLabel lblOrigen = new JLabel("Origen:");
        lblOrigen.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblOrigen.setForeground(COLOR_TEXTO);

        JLabel lblDestino = new JLabel("Destino:");
        lblDestino.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblDestino.setForeground(COLOR_TEXTO);

        // Preparar las opciones de aeropuertos.
        String[] aeropuertosOpciones = new String[aeropuertos.size()];
        for (int i = 0; i < aeropuertos.size(); i++)
        {
            Aeropuerto a = aeropuertos.get(i);
            aeropuertosOpciones[i] = a.getCodigoIATA() + " - " + a.getNombre();
        }

        JComboBox<String> origen = new JComboBox<>(aeropuertosOpciones);
        origen.setPreferredSize(new Dimension(230, 34));
        origen.setBackground(Color.WHITE);
        origen.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JComboBox<String> destino = new JComboBox<>(aeropuertosOpciones);
        destino.setPreferredSize(new Dimension(230, 34));
        destino.setBackground(Color.WHITE);
        destino.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JLabel lblFlecha = new JLabel("→");
        lblFlecha.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblFlecha.setForeground(COLOR_BOTON);

        JButton botonBuscar = new JButton("Buscar escalas");
        botonBuscar.setPreferredSize(new Dimension(150, 34));
        botonBuscar.setBackground(COLOR_ESCALAS);
        botonBuscar.setForeground(Color.WHITE);
        botonBuscar.setOpaque(true);
        botonBuscar.setBorderPainted(false); 
        botonBuscar.setFont(new Font("SansSerif", Font.BOLD, 13));
        botonBuscar.setFocusPainted(false);
        botonBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Tabla
        modeloTabla = new ModeloEscalas(new ArrayList<>());
        tablaResultados = new JTable(modeloTabla);

        // Renderer de las celdas
        tablaResultados.setDefaultRenderer(Object.class, new DefaultTableCellRenderer()
        {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column)
            {
                // Se pasa false en hasFocus para que no salga el borde en la celda
                super.getTableCellRendererComponent(
                        table, value, isSelected, false, row, column);

                setHorizontalAlignment(SwingConstants.CENTER);

                if (isSelected)
                {
                    setBackground(COLOR_ESCALAS);
                    setForeground(Color.WHITE);
                }
                else
                {
                    setForeground(COLOR_TEXTO);

                    if (row % 2 == 0)
                    {
                        setBackground(Color.WHITE);
                    }
                    else
                    {
                        setBackground(COLOR_ESCALAS_CLARO);
                    }
                }

                // Al pasar el ratón se ve el texto completo
                setToolTipText(String.valueOf(value));

                return this;
            }
        });

        // Renderer de la cabecera
        tablaResultados.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer()
        {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column)
            {
                super.getTableCellRendererComponent(
                        table, value, false, false, row, column);

                setHorizontalAlignment(SwingConstants.CENTER);
                setBackground(COLOR_ESCALAS);
                setForeground(Color.WHITE);
                setForeground(column == columnaOver ? Color.BLACK : Color.WHITE);
                	
                return this;
            }
        });

        tablaResultados.getTableHeader().setPreferredSize(new Dimension(0, 40));
        
        JTableHeader cabeceraEscalas = tablaResultados.getTableHeader();

        MouseAdapter hoverCabecera = new MouseAdapter()
        {
        	@Override
        	public void mouseMoved(MouseEvent e)
        	{
        		columnaOver = cabeceraEscalas.columnAtPoint(e.getPoint());
        		cabeceraEscalas.repaint();
        	}

        	@Override
        	public void mouseExited(MouseEvent e)
        	{
        		columnaOver = -1;
        		cabeceraEscalas.repaint();
        	}
        };
        
        cabeceraEscalas.addMouseMotionListener(hoverCabecera);
        cabeceraEscalas.addMouseListener(hoverCabecera);

        tablaResultados.setRowHeight(42);
        tablaResultados.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tablaResultados.setShowGrid(true);
        tablaResultados.setGridColor(COLOR_BORDE);
        tablaResultados.setFillsViewportHeight(true);
        tablaResultados.setBackground(Color.WHITE);
        tablaResultados.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaResultados.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        tablaResultados.getColumnModel().getColumn(0).setPreferredWidth(300);
        tablaResultados.getColumnModel().getColumn(1).setPreferredWidth(150);
        tablaResultados.getColumnModel().getColumn(2).setPreferredWidth(230);
        tablaResultados.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaResultados.getColumnModel().getColumn(4).setPreferredWidth(110);

        JScrollPane scrollTabla = new JScrollPane(tablaResultados);
        scrollTabla.setBorder(BorderFactory.createLineBorder(COLOR_BORDE));

        lblResultados = new JLabel("Selecciona los aeropuertos para buscar rutas.");
        lblResultados.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblResultados.setForeground(COLOR_TEXTO);

        lblResultados = new JLabel("Selecciona los aeropuertos para buscar rutas.");
        lblResultados.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblResultados.setForeground(COLOR_TEXTO);

        JButton botonComprar = new JButton("Comprar billetes");
        botonComprar.setPreferredSize(new Dimension(170, 32));
        botonComprar.setBackground(COLOR_BOTON);
        botonComprar.setForeground(Color.WHITE);
        botonComprar.setOpaque(true);
        botonComprar.setBorderPainted(false);
        botonComprar.setFont(new Font("SansSerif", Font.BOLD, 13));
        botonComprar.setFocusPainted(false);
        botonComprar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botonComprar.setEnabled(false); // Deshabilitado hasta que se elija una ruta

        // Panel superior de la tabla
        JPanel panelCabeceraTabla = new JPanel(new BorderLayout());
        panelCabeceraTabla.setBackground(COLOR_FONDO);
        panelCabeceraTabla.add(lblResultados, BorderLayout.WEST);
        panelCabeceraTabla.add(botonComprar, BorderLayout.EAST);

        JPanel panelResultados = new JPanel(new BorderLayout(0, 10));
        panelResultados.setBackground(COLOR_FONDO);
        panelResultados.add(panelCabeceraTabla, BorderLayout.NORTH);
        panelResultados.add(scrollTabla, BorderLayout.CENTER);
       
        botonBuscar.addActionListener(new ActionListener()
        {      		
            @Override
            public void actionPerformed(ActionEvent e)
            {
            	botonComprar.setEnabled(false);
            	rutasActuales = new ArrayList<>();
            	escalasSeleccionadas.clear();
            	panelMapa.repaint();
            	
                // Comprobar que hay aeropuertos disponibles
                if (aeropuertos.isEmpty())
                {
                    JOptionPane.showMessageDialog(
                            BuscarEscalas.this,
                            "No hay aeropuertos disponibles.",
                            "Error",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                aeropuertoDestino = aeropuertos.get(destino.getSelectedIndex());
                aeropuertoOrigen = aeropuertos.get(origen.getSelectedIndex());

                // Vaciar la tabla
                modeloTabla.setEscalas(new ArrayList<>());

                // Comprobar que origen y destino sean diferentes
                if (aeropuertoOrigen.equals(aeropuertoDestino))
                {
                    lblResultados.setText("El origen y el destino deben ser diferentes.");
                    JOptionPane.showMessageDialog(
                            BuscarEscalas.this,
                            "El aeropuerto de origen y destino no pueden ser iguales.",
                            "Error en la búsqueda",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                BuscaEscalasAlgoritmo algoritmo =
                        new BuscaEscalasAlgoritmo(aeropuertoDestino, aeropuertoOrigen);

                // Obtener las rutas
                ArrayList<ArrayList<Vuelo>> escalas = algoritmo.getEscalas();

                if (escalas == null || escalas.isEmpty())
                {
                    lblResultados.setText("No se han encontrado rutas disponibles.");
                    JOptionPane.showMessageDialog(
                            BuscarEscalas.this,
                            "No se han encontrado rutas entre los aeropuertos seleccionados.",
                            "Sin resultados",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    return;
                }

                // Mostrar las rutas en la tabla
                modeloTabla.setEscalas(escalas);
                
                rutasActuales = escalas;

                lblResultados.setText(
                        "Se han encontrado "
                        + modeloTabla.getRowCount()
                        + " rutas desde "
                        + aeropuertoOrigen.getCiudad()
                        + " hasta "
                        + aeropuertoDestino.getCiudad()
                        + "."
                );
                
                panelMapa.repaint();
            }
        });
        
        tablaResultados.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting())
            {
                int fila = tablaResultados.getSelectedRow();
                if (fila != -1 && fila < rutasActuales.size())
                {
                	botonComprar.setEnabled(true);
                    ArrayList<Vuelo> ruta = rutasActuales.get(fila);
                    escalasSeleccionadas.clear();

                    for (int i = 0; i < ruta.size(); i++)
                    {
                        Vuelo v = ruta.get(i);
                        escalasSeleccionadas.add(v.getAeropuertoOrigen());
                        if (i == ruta.size() - 1)
                        {
                            escalasSeleccionadas.add(v.getAeropuertoDestino());
                        }
                    }
                    panelMapa.repaint();
                } else
                {
                	botonComprar.setEnabled(false);
                }
            }
        });
        
        botonComprar.addActionListener(e -> {
            int fila = tablaResultados.getSelectedRow();
            if (fila != -1 && fila < rutasActuales.size())
            {
                ArrayList<Vuelo> rutaSeleccionada = rutasActuales.get(fila);
                new ComprarBilletes(BuscarEscalas.this, rutaSeleccionada);
            }
        });

        panelBusqueda.add(lblOrigen);
        panelBusqueda.add(origen);
        panelBusqueda.add(lblFlecha);
        panelBusqueda.add(lblDestino);
        panelBusqueda.add(destino);
        panelBusqueda.add(botonBuscar);

        contenedorCentro.add(panelBusqueda, BorderLayout.NORTH);
   
        //Configurar panel inferior
        
        panelMapa = crearPanelMapa();

        
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                panelResultados,
                panelMapa
        );
        splitPane.setResizeWeight(0.7);
        splitPane.setOneTouchExpandable(true);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        splitPane.setBackground(COLOR_FONDO);

        contenedorCentro.add(splitPane, BorderLayout.CENTER);
        
        add(panelCabecera, BorderLayout.NORTH);
        add(contenedorCentro, BorderLayout.CENTER);

        setTitle("Buscador de escalas y compra de billetes");
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 550));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setIconImage(imagen.getImage());
        setVisible(true);
    }

    private JPanel crearPanelMapa()
    {
    	BufferedImage imagenMapa, imagenAeropuerto;
    	try
    	{
    		imagenMapa = ImageIO.read(new File("resources/mapa.png"));
    		imagenAeropuerto = ImageIO.read(new File("resources/location.png"));
    	}
    	catch (IOException e)
    	{
    		imagenMapa = null;
    		imagenAeropuerto = null;
    		Log.LOG.log(Level.SEVERE, "Error al cargar el mapa de escalas", e);
    	}

    	final BufferedImage mapaFinal = imagenMapa;
    	final BufferedImage aeropuertoFinal = imagenAeropuerto;

    	JPanel panel = new JPanel()
    	{
    		private static final long serialVersionUID = 1L;

    		@Override
    		protected void paintComponent(Graphics g)
    		{
    			super.paintComponent(g);
    			if (mapaFinal != null)
    			{
    				double mapRatio = (double) mapaFinal.getWidth() / mapaFinal.getHeight();
    				double panelRatio = (double) getWidth() / getHeight();
    				double mapW, mapH, offsetX = 0, offsetY = 0;

    				if (panelRatio > mapRatio)
    				{
    					mapH = getHeight();
    					mapW = mapH * mapRatio;
    					offsetX = (getWidth() - mapW) / 2.0;
    				}
    				else
    				{
    					mapW = getWidth();
    					mapH = mapW / mapRatio;
    					offsetY = (getHeight() - mapH) / 2.0;
    				}

    				Graphics2D g2d = (Graphics2D) g.create();
    				g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    				g2d.drawImage(mapaFinal, (int) Math.round(offsetX), (int) Math.round(offsetY), (int) Math.round(mapW), (int) Math.round(mapH), null);

    				int pinSize = 20;
    				int pinTipOffsetX = pinSize / 2;
    				int pinTipOffsetY = (int) Math.round(pinSize * 0.89);

    				// Recorremos todos los aeropuertos de la ruta
    				if (escalasSeleccionadas != null && !escalasSeleccionadas.isEmpty())
    				{
    					// Primero dibujamos las líneas entre cada tramo
    					for (int i = 0; i < escalasSeleccionadas.size() - 1; i++)
    					{
    						Aeropuerto origen = escalasSeleccionadas.get(i);
    						Aeropuerto destino = escalasSeleccionadas.get(i + 1);

    						int origX = (int) Math.round(offsetX + (origen.getX() * mapW / 100.0));
    						int origY = (int) Math.round(offsetY + (origen.getY() * mapH / 100.0));
    						int destX = (int) Math.round(offsetX + (destino.getX() * mapW / 100.0));
    						int destY = (int) Math.round(offsetY + (destino.getY() * mapH / 100.0));

    						g2d.drawLine(origX, origY, destX, destY);
    					}

    					// Después dibujamos los pines encima de las líneas
    					for (Aeropuerto a : escalasSeleccionadas)
    					{
    						int ax = (int) Math.round(offsetX + (a.getX() * mapW / 100.0));
    						int ay = (int) Math.round(offsetY + (a.getY() * mapH / 100.0));

    						g2d.drawImage(aeropuertoFinal, ax - pinTipOffsetX, ay - pinTipOffsetY, pinSize, pinSize, null);
    					}
    				}

    				g2d.dispose();
    			}
    		}
    	};

    	return panel;
    }

   
}