package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarTodos;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;
import java.util.Objects;

/**
 * Una dosis que queda en la mochila y, al usarla, duerme a los monstruos del
 * plano actual. La agenda termina esa dosis aunque el héroe cambie de plano.
 */
public class Somnifero implements Aplicable, Usable {
    private final int duracion;

    /**
     * Pre: duracion es mayor que 0.
     * Post: el somnífero queda con esa cantidad de pasos para cada dosis.
     */
    public Somnifero(int duracion) {
        ValidacionesUtiles.esMayorQueCero(duracion, "duracion");
        this.duracion = duracion;
    }

    /**
     * Pre: contexto no es null.
     * Post: agrega una dosis a la mochila, sin dormir todavía a los monstruos.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.mochila().agregar(this);
    }

    /**
     * Pre: contexto no es null y pasoActual + duracion entra en un int.
     * Post: aplica sueño temporal a los monstruos del plano actual y programa
     *       DespertarTodos para ese plano dentro de duracion pasos.
     *
     * Se usa la suspensión temporal del monstruo: terminar una dosis no cancela
     * otra que siga activa ni despierta por sí solo a un Dormilón que dormía antes.
     * La unidad de la mochila ya la retiró ReglaDeUsar.
     */
    @Override
    public void usar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        int vencimiento = Math.addExact(contexto.pasoActual(), this.duracion);
        Plano plano = contexto.planoActual();
        for (Monstruo monstruo : plano.monstruos().todos()) {
            monstruo.aplicarSuenoTemporal();
        }
        contexto.agenda().programar(vencimiento, new DespertarTodos(plano));
    }

    /** Post: devuelve cuántos pasos dura cada dosis de este somnífero. */
    public int getDuracion() {
        return this.duracion;
    }

    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override
    public String tipo() {
        return "SOMNIFERO";
    }

    /** Post: devuelve el mismo nombre que tipo(), usado como id de la mochila. */
    @Override
    public String id() {
        return tipo();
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
        return duracion == ((Somnifero) objeto).duracion;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), duracion);
    }

    @Override
    public String toString() {
        return tipo() + "[duracion=" + duracion + "]";
    }
}
