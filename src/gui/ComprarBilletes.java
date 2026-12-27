package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import db.GestorBD;
import domain.Asiento;
import domain.Asiento.EnumAsiento;
import domain.Vuelo;

public class ComprarBilletes extends JDialog
{
    private static final long serialVersionUID = 1L;

    private static final Color COLOR_FONDO = new Color(235, 241, 248);
    private static final Color COLOR_NAVY = new Color(16, 42, 67);
    private static final Color COLOR_BOTON = new Color(20, 75, 140);
    private static final Color COLOR_ESCALAS = new Color(34, 120, 82);
    private static final Color COLOR_TEXTO = new Color(30, 41, 59);
    private static final Color COLOR_BORDE = new Color(215, 222, 235);

    private final ArrayList<Vuelo> ruta;
    private final ArrayList<JComboBox<Asiento>> combosAsientos = new ArrayList<>();
    private final ArrayList<JLabel> labelsPrecioTramo = new ArrayList<>();
    private JLabel lblTotal;

    public ComprarBilletes(JFrame padre, ArrayList<Vuelo> ruta)
    {
        super(padre, "Compra de billetes", true);
        this.ruta = ruta;

        setLayout(new BorderLayout(0, 12));
        getContentPane().setBackground(COLOR_FONDO);

        // CABECERA
        JPanel panelCabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 14));
        panelCabecera.setBackground(COLOR_NAVY);

        JLabel titulo = new JLabel("COMPRA DE BILLETES (" + ruta.size()
                + (ruta.size() == 1 ? " tramo)" : " tramos)"));
        titulo.setFont(new Font("SansSerif", Font.BOLD, 18));
        titulo.setForeground(Color.WHITE);
        panelCabecera.add(titulo);

        // INFORMACION CENTRAL (TRAMOS)
        JPanel panelTramos = new JPanel(new GridLayout(ruta.size(), 1, 0, 12));
        panelTramos.setBackground(COLOR_FONDO);
        panelTramos.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        boolean hayVueloCompleto = false;

        for (int i = 0; i < ruta.size(); i++)
        {
            Vuelo vuelo = ruta.get(i);
            JPanel tarjeta = crearTarjetaTramo(vuelo, i + 1);
            panelTramos.add(tarjeta);

            if (combosAsientos.get(i).getItemCount() == 0)
            {
                hayVueloCompleto = true;
            }
        }

        // INFORMACION PARTE SUPERIOR
        JPanel contenedorScroll = new JPanel(new BorderLayout());
        contenedorScroll.setBackground(COLOR_FONDO);
        contenedorScroll.add(panelTramos, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contenedorScroll);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(COLOR_FONDO);

        // PANEL INFERIOR
        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setBackground(Color.WHITE);
        panelInferior.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        lblTotal = new JLabel("Total: 0.00 €");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTotal.setForeground(COLOR_NAVY);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotones.setOpaque(false);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setPreferredSize(new Dimension(110, 34));
        btnCancelar.setFocusPainted(false);
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.addActionListener(e -> dispose());

        JButton btnConfirmar = new JButton("Confirmar compra");
        btnConfirmar.setPreferredSize(new Dimension(160, 34));
        btnConfirmar.setBackground(COLOR_ESCALAS);
        btnConfirmar.setForeground(Color.WHITE);
        btnConfirmar.setOpaque(true);
        btnConfirmar.setBorderPainted(false);
        btnConfirmar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnConfirmar.setFocusPainted(false);
        btnConfirmar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnConfirmar.setEnabled(!hayVueloCompleto);
        btnConfirmar.addActionListener(e -> confirmarCompra());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);

        panelInferior.add(lblTotal, BorderLayout.WEST);
        panelInferior.add(panelBotones, BorderLayout.EAST);

        add(panelCabecera, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        actualizarPrecios();

        setSize(680, 480);
        setMinimumSize(new Dimension(560, 380));
        setLocationRelativeTo(padre);
        setVisible(true);
    }

    private JPanel crearTarjetaTramo(Vuelo vuelo, int numTramo)
    {
        JPanel tarjeta = new JPanel(new BorderLayout(12, 8));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));

        // Info del tramo
        String textoRuta = "Tramo " + numTramo + " (" + vuelo.getCodVuelo() + "): "
                + vuelo.getAeropuertoOrigen().getCodigoIATA() + " → "
                + vuelo.getAeropuertoDestino().getCodigoIATA();
        JLabel lblRuta = new JLabel(textoRuta);
        lblRuta.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblRuta.setForeground(COLOR_TEXTO);

        JLabel lblPrecioTramo = new JLabel("0.00 €");
        lblPrecioTramo.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblPrecioTramo.setForeground(COLOR_BOTON);
        labelsPrecioTramo.add(lblPrecioTramo);

        JPanel filaSuperior = new JPanel(new BorderLayout());
        filaSuperior.setOpaque(false);
        filaSuperior.add(lblRuta, BorderLayout.WEST);
        filaSuperior.add(lblPrecioTramo, BorderLayout.EAST);

        // Selector de asientos libres
        JComboBox<Asiento> comboAsientos = new JComboBox<>();
        comboAsientos.setBackground(Color.WHITE);
        comboAsientos.setFont(new Font("SansSerif", Font.PLAIN, 13));

        List<Asiento> asientos = vuelo.getAvion().getAsientos();
        Set<String> ocupados = GestorBD.asientosOcupados(vuelo.getCodVuelo());
        for (Asiento a : asientos)
        {
            if (!ocupados.contains(a.getFila() + a.getLetra().name()))
            {
                comboAsientos.addItem(a);
            }
        }

        // Renderer para mostrar el asiento y su precio de forma legible
        comboAsientos.setRenderer(new DefaultListCellRenderer()
        {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus)
            {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Asiento)
                {
                    Asiento a = (Asiento) value;
                    double precio = calcularPrecio(vuelo, a);
                    setText(String.format("Fila %d%s  |  %s  —  %.2f €",
                            a.getFila(), a.getLetra(), a.getTipo(), precio));
                }
                return this;
            }
        });

        comboAsientos.addActionListener(e -> actualizarPrecios());
        combosAsientos.add(comboAsientos);

        JPanel filaInferior = new JPanel(new BorderLayout(10, 0));
        filaInferior.setOpaque(false);
        filaInferior.add(new JLabel("Asiento:"), BorderLayout.WEST);
        if (comboAsientos.getItemCount() == 0)
        {
            JLabel lblLleno = new JLabel("No quedan asientos libres en este vuelo");
            lblLleno.setForeground(Color.RED);
            filaInferior.add(lblLleno, BorderLayout.CENTER);
        }
        else
        {
            filaInferior.add(comboAsientos, BorderLayout.CENTER);
        }

        tarjeta.add(filaSuperior, BorderLayout.NORTH);
        tarjeta.add(filaInferior, BorderLayout.CENTER);

        return tarjeta;
    }

    /**
     * Calcula el precio de un asiento según la distancia entre aeropuertos y la clase.
     */
    private double calcularPrecio(Vuelo vuelo, Asiento asiento)
    {
        double dx = vuelo.getAeropuertoDestino().getX() - vuelo.getAeropuertoOrigen().getX();
        double dy = vuelo.getAeropuertoDestino().getY() - vuelo.getAeropuertoOrigen().getY();
        double distancia = Math.sqrt(dx * dx + dy * dy);

        double tarifaBase = 35.0;
        double precioPorUnidad = 4.5;
        double precioBase = tarifaBase + (distancia * precioPorUnidad);

        double multiplicador;
        EnumAsiento tipo = asiento.getTipo();
        switch (tipo)
        {
            case PRIMERA_CLASE:
                multiplicador = 3.0;
                break;
            case BUSINESS:
                multiplicador = 2.0;
                break;
            case ECONOMY_PLUS:
                multiplicador = 1.35;
                break;
            case ECONOMY:
            default:
                multiplicador = 1.0;
                break;
        }

        return precioBase * multiplicador;
    }

    private void actualizarPrecios()
    {
        double total = 0.0;

        for (int i = 0; i < ruta.size(); i++)
        {
            Asiento seleccionado = (Asiento) combosAsientos.get(i).getSelectedItem();
            if (seleccionado != null)
            {
                double precio = calcularPrecio(ruta.get(i), seleccionado);
                labelsPrecioTramo.get(i).setText(String.format("%.2f €", precio));
                total += precio;
            }
            else
            {
                labelsPrecioTramo.get(i).setText("Sin disponibilidad");
            }
        }

        lblTotal.setText(String.format("Total: %.2f €", total));
    }

    private void confirmarCompra()
    {
        String nombre = JOptionPane.showInputDialog(this, "Nombre y apellido del pasajero:");
        if (nombre == null || nombre.isBlank()) return;

        String dni = JOptionPane.showInputDialog(this, "DNI o pasaporte:");
        if (dni == null || dni.isBlank()) return;
        dni = dni.trim().toUpperCase();
        
        if (!dni.matches("\\d{8}[A-Z]"))		//Ayuda de la IA en esta comprobacion
        {
            JOptionPane.showMessageDialog(this, "DNI no válido. Ejemplo: 12345678Z",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder resumen = new StringBuilder("Compra realizada con éxito:\n\n");		//Ayuda de la IA
        ArrayList<String> comprados = new ArrayList<>();
        double total = 0.0;

        for (int i = 0; i < ruta.size(); i++)
        {
            Vuelo v = ruta.get(i);
            Asiento a = (Asiento) combosAsientos.get(i).getSelectedItem();
            if (a == null) continue;

            double precio = calcularPrecio(v, a);
            List<String> locs = GestorBD.comprar(v.getCodVuelo(), List.of(a), dni, nombre.trim(), precio);

            if (locs == null)
            {
                // si falla un tramo, se anulan los anteriores
                for (String loc : comprados)
                {
                    GestorBD.anular(loc, dni);
                }
                JOptionPane.showMessageDialog(this, "No se ha podido completar la compra.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                dispose();
                return;
            }

            comprados.add(locs.get(0));
            total += precio;

            resumen.append(String.format("Tramo %d (%s): Asiento %d%s — %.2f € — Localizador %s\n",
                    i + 1, v.getCodVuelo(), a.getFila(), a.getLetra(), precio, locs.get(0)));
        }

        resumen.append(String.format("\nTotal pagado: %.2f €", total));
        JOptionPane.showMessageDialog(this, resumen.toString(),
                "Billetes confirmados", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
}