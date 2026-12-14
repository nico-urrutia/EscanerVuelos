package domain;

public enum FaseVuelo
{
	PROGRAMADO("Programado"),
    EMBARCANDO("Embarcando"),
    EN_VUELO("En vuelo"),
    ATERRIZADO("Aterrizado");

    private final String texto;

    FaseVuelo(String texto)
    {
        this.texto = texto;//Recibir el estado como texto hace mas facil sincronizar con la BD
    }

    @Override
    public String toString()
    {
        return texto;
    }
}