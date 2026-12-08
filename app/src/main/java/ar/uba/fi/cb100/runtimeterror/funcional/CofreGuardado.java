package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;

/**
 * Un cofre que sigue cerrado, como datos simples. El contenido va por su tipo() porque
 * el contenido (un Aplicable) es una interfaz y al cargar se vuelve a crear con el Catalogo de contenidos.
 *
 * @param posicion  dónde está el cofre en su plano
 * @param contenido tipo() del contenido
 */
record CofreGuardado(Posicion posicion, String contenido) {

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Copia la posición del cofre y el tipo de su contenido.
     * @param posicion dónde está el cofre
     * @param cofre    el cofre a guardar
     * @return el cofre como datos simples
     */
    static CofreGuardado de(Posicion posicion, Cofre cofre) {
        return new CofreGuardado(posicion, cofre.getContenido().tipo());
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Hace el camino inverso de de: vuelve a crear el cofre con un contenido nuevo del mismo tipo.
     * @param contenidos el Catalogo de contenidos, donde cada tipo() tiene su forma de crearse
     * @return el cofre, cerrado
     */
    Cofre crearCofre(Catalogo<Aplicable> contenidos) {
        return new Cofre(contenidos.crear(contenido));
    }
}
