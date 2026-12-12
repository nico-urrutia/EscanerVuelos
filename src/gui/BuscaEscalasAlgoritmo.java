package gui;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

import db.GestorBD;
import domain.Aerolinea;
import domain.Aeropuerto;
import domain.Avion;
import domain.EstadoVuelo;
import domain.Vuelo;

public class BuscaEscalasAlgoritmo
{
    private static final int TIEMPO_MINIMO_ESCALA = 60;
    private static final int MAX_VUELOS_RUTA = 3;

    private ArrayList<Vuelo> vuelos;
    private ArrayList<ArrayList<Vuelo>> escalas;

    public ArrayList<ArrayList<Vuelo>> getEscalas()
    {
        return escalas;
    }

    public BuscaEscalasAlgoritmo(Aeropuerto destino, Aeropuerto origen)
    {
        vuelos = new ArrayList<>();
        escalas = new ArrayList<>();

        // Comprobar que los aeropuertos existen.
        if (destino == null || origen == null)
        {
            return;
        }

        // No tiene sentido buscar una ruta al mismo aeropuerto.
        if (origen.equals(destino))
        {
            return;
        }

        GestorBD gestorBD = new GestorBD();

        ArrayList<Aerolinea> aerolineas = new ArrayList<>();
        gestorBD.cargarAerolineas(aerolineas);

        ArrayList<Avion> aviones = new ArrayList<>();
        gestorBD.cargarAviones(aviones);

        ArrayList<Aeropuerto> aeropuertos = new ArrayList<>();
        gestorBD.cargarAeropuertos(aeropuertos);

        gestorBD.cargarVuelos(vuelos, aeropuertos, aerolineas, aviones);

        ArrayList<Vuelo> escala = new ArrayList<>();
        ArrayList<Aeropuerto> visitados = new ArrayList<>();

        // El aeropuerto de origen ya está visitado.
        visitados.add(origen);

        BuscaEscalasAlgoritmoRec(
                destino,
                origen,
                escala,
                visitados,
                null
        );
    }

    private void BuscaEscalasAlgoritmoRec(
            Aeropuerto destino,
            Aeropuerto origen,
            ArrayList<Vuelo> escala,
            ArrayList<Aeropuerto> visitados,
            LocalDateTime llegadaAnterior)
    {
        // Hemos llegado al aeropuerto de destino.
        if (origen.equals(destino))
        {
            if (!escala.isEmpty())
            {
                escalas.add(new ArrayList<>(escala));
            }
            return;
        }

        // Máximo de tres vuelos por ruta.
        if (escala.size() >= MAX_VUELOS_RUTA)
        {
            return;
        }

        for (Vuelo v : vuelos)
        {
            if (v.getAeropuertoOrigen() == null
                    || v.getAeropuertoDestino() == null
                    || v.getHoraSalida() == null
                    || v.getHoraLlegada() == null)
            {
                continue;
            }

            // El vuelo debe salir del aeropuerto actual.
            if (!v.getAeropuertoOrigen().equals(origen))
            {
                continue;
            }

            // No se permiten vuelos cancelados.
            if (v.getEstado() == EstadoVuelo.CANCELADO)
            {
                continue;
            }

            // No podemos volver a un aeropuerto ya visitado.
            if (visitados.contains(v.getAeropuertoDestino()))
            {
                continue;
            }

            LocalDateTime salidaActual;

            if (llegadaAnterior == null)
            {
                // Primer vuelo de la ruta.
                salidaActual = LocalDateTime.of(
                        LocalDate.of(2000, 1, 1),
                        v.getHoraSalida()
                );
            }
            else
            {
                // Calcular la siguiente salida posible.
                salidaActual = LocalDateTime.of(
                        llegadaAnterior.toLocalDate(),
                        v.getHoraSalida()
                );

                // Si la hora de salida ya ha pasado,
                // el vuelo sale al día siguiente.
                if (salidaActual.isBefore(llegadaAnterior))
                {
                    salidaActual = salidaActual.plusDays(1);
                }

                // Exigir un mínimo de 60 minutos de conexión.
                LocalDateTime conexionMinima =
                        llegadaAnterior.plusMinutes(TIEMPO_MINIMO_ESCALA);

                if (salidaActual.isBefore(conexionMinima))
                {
                    continue;
                }
            }

            // Calcular la llegada teniendo en cuenta
            // si el vuelo cruza la medianoche.
            LocalDateTime llegadaActual = LocalDateTime.of(
                    salidaActual.toLocalDate(),
                    v.getHoraLlegada()
            );

            if (llegadaActual.isBefore(salidaActual))
            {
                llegadaActual = llegadaActual.plusDays(1);
            }

            // Añadir vuelo y aeropuerto a la ruta.
            escala.add(v);
            visitados.add(v.getAeropuertoDestino());

            // Continuar la búsqueda recursiva.
            BuscaEscalasAlgoritmoRec(
                    destino,
                    v.getAeropuertoDestino(),
                    escala,
                    visitados,
                    llegadaActual
            );

            // Deshacer los cambios para probar otras rutas.
            escala.remove(escala.size() - 1);
            visitados.remove(visitados.size() - 1);
        }
    }
}
