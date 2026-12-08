package ar.uba.fi.cb100.runtimeterror.datos;


/**
 * El contenido básico del cofre (del primer hito): solo los 100 puntos.
 * No aplica una acción propia: los 100 puntos se acreditan al contar el cofre
 * abierto en el flujo de la partida.
 */
public class Puntos implements Aplicable {
    private static final String TIPO = "PUNTOS";

    @Override
    public void aplicar(ContextoDeJuego contexto) {
        // Los puntos corresponden al cofre abierto, no a su contenido.
    }

    @Override
    public String tipo() {
        return TIPO;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /** No tiene estado: dos son iguales si son de la misma clase. */
    @Override
    public boolean equals(Object objeto) {
        return objeto != null && getClass() == objeto.getClass();
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return tipo();
    }
}
