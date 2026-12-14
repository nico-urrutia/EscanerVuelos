package observer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import domain.Vuelo;

public class EventoAereo
{
    public enum TipoEvento
    {
        EMBARQUE,
        DESPEGUE,
        ATERRIZAJE,
        PUERTA_ASIGNADA,
        CAMBIO_ESTADO,
        RETRASO,
        INCIDENCIA
    }

private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

private final LocalTime hora;
private final TipoEvento tipo;
private final Vuelo vuelo;
private final String mensaje;

public EventoAereo(LocalTime hora, TipoEvento tipo, Vuelo vuelo, String mensaje)
{
    this.hora = hora;
    this.tipo = tipo;
    this.vuelo = vuelo;
    this.mensaje = mensaje;
}

public LocalTime getHora()
{
    return hora;
}

public TipoEvento getTipo()
{
    return tipo;
}

public Vuelo getVuelo()
{
    return vuelo;
}

public String getMensaje()
{
    return mensaje;
}

@Override
public String toString()
{
    String horaTexto = (hora != null) ? hora.format(FORMATO_HORA) : "--:--";
String cod = (vuelo != null) ? " [" + vuelo.getCodVuelo() + "]" : "";
return "[" + horaTexto + "] [" + tipo + "]" + cod + " " + mensaje;
    }
}