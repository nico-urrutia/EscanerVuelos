package gui;

import java.util.ArrayList;
import java.util.Comparator;

import javax.swing.table.AbstractTableModel;

import domain.Vuelo;

public class ModeloEscalas extends AbstractTableModel
{
    private static final long serialVersionUID = 1L;
    private static final String[] COLUMNAS = {
        "Aeropuertos de la ruta", "Vuelos", "Horarios", "Duración total", "Número de escalas"
    };

    private ArrayList<ArrayList<Vuelo>> escalas;

    public ModeloEscalas(ArrayList<ArrayList<Vuelo>> escalas)
    {
        this.escalas = escalas;
    }

    public void setEscalas(ArrayList<ArrayList<Vuelo>> nuevas)
    {
        escalas = nuevas;

        // Ordenar de menor a mayor duración
        escalas.sort(new Comparator<ArrayList<Vuelo>>()
        {
            @Override
            public int compare(ArrayList<Vuelo> a, ArrayList<Vuelo> b)
            {
                return minutosTotales(a) - minutosTotales(b);
            }
        });

        fireTableDataChanged();		// Ayuda de la IA para avisar a la tabla de que los datos han cambiado y se redibuje
    }

    // Minutos desde la primera salida hasta la última llegada
    private int minutosTotales(ArrayList<Vuelo> ruta)
    {
        int total = 0;
        int anterior = ruta.get(0).getHoraSalida().getHour() * 60
                + ruta.get(0).getHoraSalida().getMinute();

        for (Vuelo v : ruta)
        {
            int salida = v.getHoraSalida().getHour() * 60
                    + v.getHoraSalida().getMinute();
            int llegada = v.getHoraLlegada().getHour() * 60
                    + v.getHoraLlegada().getMinute();

            // Tiempo de espera en el aeropuerto
            int espera = salida - anterior;
            if (espera < 0)
            {
                espera += 24 * 60;
            }

            // Tiempo en el aire
            int duracion = llegada - salida;
            if (duracion < 0)
            {
                duracion += 24 * 60;
            }

            total += espera + duracion;
            anterior = llegada;
        }
        return total;
    }

    @Override
    public int getRowCount()
    {
        return escalas.size();
    }

    @Override
    public int getColumnCount()
    {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna)
    {
        return COLUMNAS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna)
    {
        ArrayList<Vuelo> ruta = escalas.get(fila);

        switch (columna)
        {
        case 0:
            String ciudades = ruta.get(0).getAeropuertoOrigen().getCiudad();
            for (Vuelo v : ruta)
            {
                ciudades += " → " + v.getAeropuertoDestino().getCiudad();
            }
            return ciudades;

        case 1:
            String codigos = "";
            for (Vuelo v : ruta)
            {
                if (!codigos.isEmpty())
                {
                    codigos += " / ";
                }
                codigos += v.getCodVuelo();
            }
            return codigos;

        case 2:
            String texto = "";
            for (Vuelo v : ruta)
            {
                if (!texto.isEmpty())
                {
                    texto += " | ";
                }
                texto += v.getHoraSalida() + " - " + v.getHoraLlegada();
            }
            return texto;

        case 3:
            int total = minutosTotales(ruta);
            return (total / 60) + "h " + (total % 60) + "min";

        case 4:
            if (ruta.size() == 1)
            {
                return "Directo";
            }
            return ruta.size() - 1;

        default:
            return "";
        }
    }
}