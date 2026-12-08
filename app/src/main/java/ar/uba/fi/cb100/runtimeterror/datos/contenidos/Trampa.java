package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;
import java.util.Objects;

/**
 * El contenido negativo del cofre: al abrirlo, el héroe pierde energía.
 * No va a la mochila ni cuenta como un golpe: el Escudo no evita esta pérdida.
 */
public class Trampa implements Aplicable {
    private final int danio;

    /**
     * Pre: danio es mayor que 0.
     * Post: la trampa queda con esa cantidad de energía a descontar al abrirla.
     */
    public Trampa(int danio) {
        ValidacionesUtiles.esMayorQueCero(danio, "danio");
        this.danio = danio;
    }

    /**
     * Pre: contexto no es null.
     * Post: el héroe pierde danio de energía, sin bajar de 0 y sin gastar un Escudo.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.heroe().gastarEnergia(danio);
    }

    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override
    public String tipo() {
        return "TRAMPA";
    }

    /** Post: devuelve la cantidad de energía que quita esta trampa. */
    public int getDanio() {
        return danio;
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
        return danio == ((Trampa) objeto).danio;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), danio);
    }

    @Override
    public String toString() {
        return tipo() + "[danio=" + danio + "]";
    }
}
