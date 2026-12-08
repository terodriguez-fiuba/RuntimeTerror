package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;
import java.util.Objects;

/**
 * Un contenido que recupera energía al abrir el cofre. No va a la mochila.
 * El tope es la energía máxima del héroe, no un número fijo de esta clase.
 */
public class Energia implements Aplicable {
    private final int cantidad;

    /**
     * Pre: cantidad es mayor que 0.
     * Post: el contenido queda con esa cantidad de energía para recuperar.
     */
    public Energia(int cantidad) {
        ValidacionesUtiles.esMayorQueCero(cantidad, "cantidad");
        this.cantidad = cantidad;
    }

    /**
     * Pre: contexto no es null.
     * Post: el héroe recupera cantidad de energía, sin pasar de su máximo.
     *
     * Se pasa al héroe solo lo que le falta: así una cantidad muy grande no hace
     * desbordar la suma de energía antes de que se aplique el tope.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        Heroe heroe = contexto.heroe();
        int energiaFaltante = heroe.getEnergiaMaxima() - heroe.getEnergia();
        heroe.recuperarEnergia(Math.min(cantidad, energiaFaltante));
    }

    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override
    public String tipo() {
        return "ENERGIA";
    }

    /** Post: devuelve la cantidad de energía que puede recuperar este contenido. */
    public int getCantidad() {
        return cantidad;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        return cantidad == ((Energia) objeto).cantidad;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), cantidad);
    }

    @Override
    public String toString() {
        return tipo() + "[cantidad=" + cantidad + "]";
    }
}
