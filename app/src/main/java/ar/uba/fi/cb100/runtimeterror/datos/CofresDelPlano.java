package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import java.util.ArrayList;
import java.util.List;

/**
 * Los cofres que quedan en un plano.
 *
 * <p>Dónde está cada cofre lo sabe el plano (es un tablero): esta clase solo
 * lleva cuáles son, en el orden en que se pusieron.</p>
 */
public class CofresDelPlano {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Plano plano;
    private final List<Cofre> cofres = new ArrayList<>();

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @param plano el plano donde están (lo crea el propio plano)
     */
    CofresDelPlano(Plano plano) {
        ValidacionesUtiles.validarDistintoDeNull(plano, "plano");
        this.plano = plano;
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * @throws IllegalArgumentException si la posición o el cofre son null
     * @throws IllegalArgumentException si ya hay un cofre en esa posición
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    public void poner(Posicion posicion, Cofre cofre) {
        plano.validarPosicion(posicion);
        ValidacionesUtiles.validarDistintoDeNull(cofre, "cofre");
        ValidacionesUtiles.validarFalso(en(posicion) != null, "La posición ya está ocupada por un cofre");
        plano.poner(cofre, posicion);
        cofres.add(cofre);
    }

    /**
     * @return el cofre de esa posición, o null si no hay
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    public Cofre en(Posicion posicion) {
        plano.validarPosicion(posicion);
        return plano.primeroDe(cofres, posicion);
    }

    /**
     * Saca del plano el cofre de esa posición (cuando el héroe lo abre). Si no hay, no hace nada.
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    public void quitar(Posicion posicion) {
        Cofre cofre = en(posicion);
        if (cofre != null) {
            plano.quitar(cofre);
            cofres.remove(cofre);
        }
    }

    /**
     * @return los cofres que quedan, en el orden en que se pusieron (copia no modificable)
     */
    public List<Cofre> todos() {
        return List.copyOf(cofres);
    }

    @Override
    public String toString() {
        return cofres.toString();
    }
}
