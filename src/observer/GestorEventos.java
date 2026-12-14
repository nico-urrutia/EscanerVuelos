 package observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.swing.SwingUtilities;

import domain.Vuelo;

public class GestorEventos{

private static final GestorEventos instancia = new GestorEventos();//una unica copia en memoria para que 
//todas las ventanas miren el mismo gestor
private final List<IObserverVuelos> observers = new CopyOnWriteArrayList<>();//Segun gemini, mas seguro con hilos que un arraylist normal

private GestorEventos(){}

public static GestorEventos getInstance()
{
    return instancia;
}

public void suscribir(IObserverVuelos observer){//para añadir un observer
    if (observer != null && !observers.contains(observer))
    {
        observers.add(observer);
    }
}

public void desuscribir(IObserverVuelos observer){//para eliminar un observer(o al cerrar la ventana)
    if (observer != null)
    {
        observers.remove(observer);
    }
}

public void notificarCambioVuelo(Vuelo vuelo)
{
    if (vuelo == null)
    {
        return;
    }
    List<Vuelo> lista = List.of(vuelo);

        SwingUtilities.invokeLater(() ->
        {
            for (IObserverVuelos obs : observers)
            {
                obs.onVuelosActualizados(lista);
            }
        });
    }
}