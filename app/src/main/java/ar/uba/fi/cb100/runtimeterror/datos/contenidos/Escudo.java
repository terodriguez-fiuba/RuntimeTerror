package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;

/**
 * El objeto Escudo que se guarda en la mochila. Al usarlo, agrega el efecto
 * Escudo al héroe: lo protege de un golpe y no vence por cantidad de pasos.
 */
public class Escudo implements Aplicable, Usable {
    /**
     * Pre: contexto no es null.
     * Post: agrega una unidad a la mochila, sin proteger todavía al héroe.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.mochila().agregar(this);
    }

    /**
     * Pre: contexto no es null.
     * Post: agrega una protección nueva que el héroe gasta al recibir un golpe.
     *       No programa nada en la agenda: el efecto dura hasta que se consume.
     *
     * El objeto de la mochila ya lo retiró ReglaDeUsar.
     */
    @Override
    public void usar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.heroe().agregarEfecto(new ar.uba.fi.cb100.runtimeterror.datos.Escudo());
    }

    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override
    public String tipo() {
        return "ESCUDO";
    }

    /** Post: devuelve el mismo nombre que tipo(), usado como id de la mochila. */
    @Override
    public String id() {
        return tipo();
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
