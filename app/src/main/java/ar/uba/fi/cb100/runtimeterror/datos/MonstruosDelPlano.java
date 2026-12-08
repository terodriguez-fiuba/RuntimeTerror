package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Los monstruos de un plano: cuáles son, dónde está cada uno y dónde empezó.
 *
 * <p>Dónde está cada uno <b>ahora</b> no lo guarda esta clase: se lo pregunta
 * al plano (que es un tablero y sabe dónde está cada cosa). Acá queda lo que
 * el tablero no sabe: el orden en que se agregaron (para recorrerlos y
 * guardarlos siempre igual) y la posición inicial (a donde vuelven cuando
 * alcanzan al héroe). El monstruo no sabe ninguna de las dos.</p>
 */
public class MonstruosDelPlano {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Plano plano;
    private final List<Monstruo> monstruos = new ArrayList<>();
    private final Map<Monstruo, Posicion> iniciales = new HashMap<>();

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @param plano el plano donde están (lo crea el propio plano)
     */
    MonstruosDelPlano(Plano plano) {
        ValidacionesUtiles.validarDistintoDeNull(plano, "plano");
        this.plano = plano;
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Agrega un monstruo al plano. Esa posición queda como su posición inicial.
     *
     * @throws IllegalArgumentException si el monstruo o la posición son null
     * @throws IllegalArgumentException si el monstruo ya está en el plano
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    public void agregar(Monstruo monstruo, Posicion posicion) {
        ValidacionesUtiles.validarDistintoDeNull(monstruo, "monstruo");
        plano.validarPosicion(posicion);
        ValidacionesUtiles.validarFalso(iniciales.containsKey(monstruo),
                "El monstruo ya pertenece a este plano");
        plano.poner(monstruo, posicion);
        monstruos.add(monstruo);
        iniciales.put(monstruo, posicion);
    }

    /**
     * @return dónde está ahora
     * @throws IllegalArgumentException si no es de este plano
     */
    public Posicion posicionDe(Monstruo monstruo) {
        validarQueEsDeEstePlano(monstruo);
        return plano.posicionDe(monstruo);
    }

    /**
     * @return dónde empezó (el centro de la patrulla del Guardián)
     * @throws IllegalArgumentException si no es de este plano
     */
    public Posicion posicionInicialDe(Monstruo monstruo) {
        validarQueEsDeEstePlano(monstruo);
        return iniciales.get(monstruo);
    }

    /**
     * @throws IllegalArgumentException si no es de este plano
     * @throws IndexOutOfBoundsException si el destino queda fuera del plano
     */
    public void mover(Monstruo monstruo, Posicion destino) {
        validarQueEsDeEstePlano(monstruo);
        plano.validarPosicion(destino);
        plano.mover(monstruo, destino);
    }

    /**
     * Lo lleva a donde empezó (después de alcanzar al héroe).
     * @throws IllegalArgumentException si no es de este plano
     */
    public void devolverAlInicio(Monstruo monstruo) {
        validarQueEsDeEstePlano(monstruo);
        plano.mover(monstruo, iniciales.get(monstruo));
    }

    /**
     * Lo saca del plano para siempre (el truco de Ctrl+M). Si había un evento de la
     * agenda que lo despertaba, ya no apunta a nada: no hace daño y no se guarda.
     *
     * @throws IllegalArgumentException si no es de este plano
     */
    public void quitar(Monstruo monstruo) {
        validarQueEsDeEstePlano(monstruo);
        plano.quitar(monstruo);
        monstruos.remove(monstruo);
        iniciales.remove(monstruo);
    }

    /**
     * @return el monstruo de esa posición, o null si no hay
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    public Monstruo en(Posicion posicion) {
        plano.validarPosicion(posicion);
        return plano.primeroDe(monstruos, posicion);
    }

    /**
     * @return los monstruos en el orden en que se agregaron (copia no modificable)
     */
    public List<Monstruo> todos() {
        return List.copyOf(monstruos);
    }

    @Override
    public String toString() {
        return monstruos.toString();
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    private void validarQueEsDeEstePlano(Monstruo monstruo) {
        ValidacionesUtiles.validarDistintoDeNull(monstruo, "monstruo");
        ValidacionesUtiles.validarFalso(!iniciales.containsKey(monstruo),
                "El monstruo no pertenece a este plano");
    }
}
