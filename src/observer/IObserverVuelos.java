package observer;
import java.time.LocalTime;
import java.util.List;

import domain.Vuelo;

public interface IObserverVuelos{
    default void onTickReloj(LocalTime horaSimulada)
    {
    }

    default void onVuelosActualizados(List<Vuelo> vuelosModificados)
    {
    }

    default void onIncidenciaOperativa(EventoAereo evento)
    {
    }
     }