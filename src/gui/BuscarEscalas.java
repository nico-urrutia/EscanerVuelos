
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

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
import javax.swing.table.DefaultTableModel;

import db.GestorBD;
import domain.Aeropuerto;
import domain.Vuelo;

public class BuscarEscalas extends JFrame
{
    private static final long serialVersionUID = 1L;

    private static final Color COLOR_FONDO = new Color(235, 241, 248);
    private static final Color COLOR_NAVY = new Color(16, 42, 67);
    private static final Color COLOR_BOTON = new Color(20, 75, 140);
    private static final Color COLOR_TEXTO = new Color(30, 41, 59);
    private static final Color COLOR_BORDE = new Color(215, 222, 235);

    public ArrayList<Aeropuerto> aeropuertos;

    private Aeropuerto aeropuertoOrigen;
    private Aeropuerto aeropuertoDestino;

    private DefaultTableModel modeloTabla;
    private JTable tablaResultados;
    private JLabel lblResultados;

    public BuscarEscalas(ArrayList<Aeropuerto> aeropuertos)
    {
        this.aeropuertos = aeropuertos;

        // Configuración inicial de la ventana.
        setLayout(new BorderLayout(0, 12));
        getContentPane().setBackground(COLOR_FONDO);

        // -------------------------------------------------
        // CABECERA
        // -------------------------------------------------

        JPanel panelCabecera = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 15, 14)
        );

        panelCabecera.setBackground(COLOR_NAVY);

        ImageIcon imagen = new ImageIcon("resources/logo.png");

        Image img = imagen.getImage().getScaledInstance(
                48, 48, Image.SCALE_SMOOTH
        );

        panelCabecera.add(new JLabel(new ImageIcon(img)));

        JPanel panelTitulos = new JPanel(new BorderLayout(0, 2));
        panelTitulos.setOpaque(false);

        JLabel titulo = new JLabel("BUSCADOR DE ESCALAS");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        titulo.setForeground(Color.WHITE);

        JLabel subtitulo = new JLabel(
                "Selecciona aeropuerto de origen y destino"
        );

        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(200, 215, 235));

        panelTitulos.add(titulo, BorderLayout.NORTH);
        panelTitulos.add(subtitulo, BorderLayout.SOUTH);

        panelCabecera.add(panelTitulos);

        // -------------------------------------------------
        // CONTENEDOR PRINCIPAL
        // -------------------------------------------------

        JPanel contenedorCentro = new JPanel(
                new BorderLayout(0, 15)
        );

        contenedorCentro.setBackground(COLOR_FONDO);

        contenedorCentro.setBorder(
                BorderFactory.createEmptyBorder(10, 24, 24, 24)
        );

        // -------------------------------------------------
        // PANEL DE BÚSQUEDA
        // -------------------------------------------------

        JPanel panelBusqueda = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 10, 15)
        );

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
        String[] aeropuertosOpciones =
                new String[aeropuertos.size()];

        for (int i = 0; i < aeropuertos.size(); i++)
        {
            Aeropuerto a = aeropuertos.get(i);

            aeropuertosOpciones[i] =
                    a.getCodigoIATA() + " - " + a.getNombre();
        }

        JComboBox<String> origen =
                new JComboBox<>(aeropuertosOpciones);

        origen.setPreferredSize(new Dimension(230, 34));
        origen.setBackground(Color.WHITE);
        origen.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JComboBox<String> destino =
                new JComboBox<>(aeropuertosOpciones);

        destino.setPreferredSize(new Dimension(230, 34));
        destino.setBackground(Color.WHITE);
        destino.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JLabel lblFlecha = new JLabel("→");
        lblFlecha.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblFlecha.setForeground(COLOR_BOTON);

        JButton botonBuscar = new JButton("Buscar escalas");

        botonBuscar.setPreferredSize(new Dimension(150, 34));
        botonBuscar.setBackground(COLOR_BOTON);
        botonBuscar.setForeground(Color.WHITE);
        botonBuscar.setFont(new Font("SansSerif", Font.BOLD, 13));
        botonBuscar.setFocusPainted(false);
        botonBuscar.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        // -------------------------------------------------
        // CREACIÓN DE LA TABLA
        // -------------------------------------------------

        String[] columnas = {
                "Nº",
                "Aeropuertos de la ruta",
                "Vuelos",
                "Horarios",
                "Número de escalas"
        };

        modeloTabla = new DefaultTableModel(columnas, 0)
        {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int fila, int columna)
            {
                return false;
            }
        };

        tablaResultados = new JTable(modeloTabla);

        tablaResultados.setRowHeight(35);

        tablaResultados.setFont(
                new Font("SansSerif", Font.PLAIN, 12)
        );

        tablaResultados.setForeground(COLOR_TEXTO);
        tablaResultados.setBackground(Color.WHITE);

        tablaResultados.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tablaResultados.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF
        );

        tablaResultados.getColumnModel()
                .getColumn(0).setPreferredWidth(45);

        tablaResultados.getColumnModel()
                .getColumn(1).setPreferredWidth(260);

        tablaResultados.getColumnModel()
                .getColumn(2).setPreferredWidth(150);

        tablaResultados.getColumnModel()
                .getColumn(3).setPreferredWidth(230);

        tablaResultados.getColumnModel()
                .getColumn(4).setPreferredWidth(140);

        tablaResultados.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 12)
        );

        tablaResultados.getTableHeader().setBackground(COLOR_NAVY);
        tablaResultados.getTableHeader().setForeground(Color.WHITE);

        // Panel con desplazamiento para mostrar todas las rutas.
        JScrollPane scrollTabla = new JScrollPane(tablaResultados);

        scrollTabla.setBorder(
                BorderFactory.createLineBorder(COLOR_BORDE)
        );

        // -------------------------------------------------
        // INFORMACIÓN DE RESULTADOS
        // -------------------------------------------------

        lblResultados = new JLabel(
                "Selecciona los aeropuertos para buscar rutas."
        );

        lblResultados.setFont(
                new Font("SansSerif", Font.PLAIN, 13)
        );

        lblResultados.setForeground(COLOR_TEXTO);

        JPanel panelResultados = new JPanel(
                new BorderLayout(0, 10)
        );

        panelResultados.setBackground(COLOR_FONDO);

        panelResultados.add(lblResultados, BorderLayout.NORTH);
        panelResultados.add(scrollTabla, BorderLayout.CENTER);

        // -------------------------------------------------
        // ACCIÓN DEL BOTÓN BUSCAR
        // -------------------------------------------------

        botonBuscar.addActionListener(new ActionListener()
        {
            @Override
            public void actionPerformed(ActionEvent e)
            {
                // Comprobar que hay aeropuertos disponibles.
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

                int destinoIndex = destino.getSelectedIndex();
                int origenIndex = origen.getSelectedIndex();

                aeropuertoDestino = aeropuertos.get(destinoIndex);
                aeropuertoOrigen = aeropuertos.get(origenIndex);

                // Limpiar los resultados anteriores.
                modeloTabla.setRowCount(0);

                // Comprobar que origen y destino sean diferentes.
                if (aeropuertoOrigen.equals(aeropuertoDestino))
                {
                    lblResultados.setText(
                            "El origen y el destino deben ser diferentes."
                    );

                    JOptionPane.showMessageDialog(
                            BuscarEscalas.this,
                            "El aeropuerto de origen y destino no pueden ser iguales.",
                            "Error en la búsqueda",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                // Ejecutar el algoritmo de búsqueda.
                BuscaEscalasAlgoritmo algoritmo =
                        new BuscaEscalasAlgoritmo(
                                aeropuertoDestino,
                                aeropuertoOrigen
                        );

                // Obtener todas las rutas encontradas.
                ArrayList<ArrayList<Vuelo>> escalas =
                        algoritmo.getEscalas();

                // Comprobar si existen resultados.
                if (escalas == null || escalas.isEmpty())
                {
                    lblResultados.setText(
                            "No se han encontrado rutas disponibles."
                    );

                    JOptionPane.showMessageDialog(
                            BuscarEscalas.this,
                            "No se han encontrado rutas entre los aeropuertos seleccionados.",
                            "Sin resultados",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    return;
                }

                // Recorrer todas las rutas encontradas.
                int numeroRuta = 1;

                for (ArrayList<Vuelo> ruta : escalas)
                {
                    if (ruta == null || ruta.isEmpty())
                    {
                        continue;
                    }

                    StringBuilder aeropuertosRuta =
                            new StringBuilder();

                    StringBuilder vuelosRuta =
                            new StringBuilder();

                    StringBuilder horariosRuta =
                            new StringBuilder();

                    // Añadir el aeropuerto inicial.
                    aeropuertosRuta.append(
                            ruta.get(0)
                                    .getAeropuertoOrigen()
                                    .getCodigoIATA()
                    );

                    // Recorrer los vuelos de la ruta.
                    for (int i = 0; i < ruta.size(); i++)
                    {
                        Vuelo vuelo = ruta.get(i);

                        // Añadir el aeropuerto de destino.
                        aeropuertosRuta.append(" → ");

                        aeropuertosRuta.append(
                                vuelo.getAeropuertoDestino()
                                        .getCodigoIATA()
                        );

                        // Añadir el código del vuelo.
                        if (i > 0)
                        {
                            vuelosRuta.append(" / ");
                            horariosRuta.append(" | ");
                        }

                        vuelosRuta.append(vuelo.getCodVuelo());

                        // Añadir las horas de salida y llegada.
                        horariosRuta.append(vuelo.getHoraSalida());

                        horariosRuta.append(" - ");

                        horariosRuta.append(vuelo.getHoraLlegada());
                    }

                    // Calcular el número de escalas.
                    int numeroEscalas = ruta.size() - 1;

                    // Añadir la ruta a la tabla.
                    modeloTabla.addRow(new Object[] {
                            numeroRuta,
                            aeropuertosRuta.toString(),
                            vuelosRuta.toString(),
                            horariosRuta.toString(),
                            numeroEscalas
                    });

                    numeroRuta++;
                }

                // Actualizar el mensaje de resultados.
                lblResultados.setText(
                        "Se han encontrado "
                        + modeloTabla.getRowCount()
                        + " rutas desde "
                        + aeropuertoOrigen.getCodigoIATA()
                        + " hasta "
                        + aeropuertoDestino.getCodigoIATA()
                        + "."
                );
            }
        });

        // Añadir los componentes al panel de búsqueda.
        panelBusqueda.add(lblOrigen);
        panelBusqueda.add(origen);
        panelBusqueda.add(lblFlecha);
        panelBusqueda.add(lblDestino);
        panelBusqueda.add(destino);
        panelBusqueda.add(botonBuscar);

        // Organizar los paneles.
        contenedorCentro.add(
                panelBusqueda,
                BorderLayout.NORTH
        );

        contenedorCentro.add(
                panelResultados,
                BorderLayout.CENTER
        );

        add(panelCabecera, BorderLayout.NORTH);
        add(contenedorCentro, BorderLayout.CENTER);

        // Configuración final de la ventana.
        setTitle("Buscador de escalas");
        setSize(1100, 650);

        setMinimumSize(new Dimension(900, 550));

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLocationRelativeTo(null);

        setIconImage(imagen.getImage());

        setVisible(true);
    }

    public static void main(String[] args)
    {
        ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();

        GestorBD gestorBD = new GestorBD();

        gestorBD.cargarAeropuertos(aeropuertos);

        new BuscarEscalas(aeropuertos);
    }
}
