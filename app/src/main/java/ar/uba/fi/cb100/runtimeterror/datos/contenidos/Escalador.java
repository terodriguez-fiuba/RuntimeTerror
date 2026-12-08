package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.AtraviesaParedes;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.QuitarEfecto;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;
import java.util.Objects;

/**
 * Un objeto de la mochila que permite atravesar paredes durante una cantidad
 * de pasos. El administrador resuelve qué pasa si vence arriba de una pared.
 */
public class Escalador implements Aplicable, Usable {
    private final int duracion;

    /**
     * Pre: duracion es mayor que 0.
     * Post: el escalador queda con esa cantidad de pasos para cada uso.
     */
    public Escalador(int duracion) {
        ValidacionesUtiles.esMayorQueCero(duracion, "duracion");
        this.duracion = duracion;
    }

    /**
     * Pre: contexto no es null.
     * Post: agrega una unidad a la mochila, sin permitir todavía atravesar paredes.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.mochila().agregar(this);
    }

    /**
     * Pre: contexto no es null y pasoActual + duracion entra en un int.
     * Post: agrega un AtraviesaParedes nuevo y programa que se quite esa misma
     *       instancia dentro de duracion pasos. No cambia los vencimientos anteriores.
     *
     * La unidad ya la sacó ReglaDeUsar; este método solo activa el efecto.
     */
    @Override
    public void usar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        int vencimiento = Math.addExact(contexto.pasoActual(), this.duracion);
        AtraviesaParedes efecto = new AtraviesaParedes();
        contexto.heroe().agregarEfecto(efecto);
        contexto.agenda().programar(vencimiento, new QuitarEfecto(efecto));
    }

    /** Post: devuelve cuántos pasos dura cada uso de este escalador. */
    public int getDuracion() {
        return this.duracion;
    }

    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override
    public String tipo() {
        return "ESCALADOR";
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
        return duracion == ((Escalador) objeto).duracion;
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
