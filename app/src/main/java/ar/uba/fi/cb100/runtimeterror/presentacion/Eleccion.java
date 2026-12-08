package ar.uba.fi.cb100.runtimeterror.presentacion;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;

/**
 * Lo que se eligió en el menú de inicio.
 *
 * @param retomar    true si se retoma la partida guardada (entonces la dificultad
 *                   y el nombre salen del archivo, y los de acá no se usan)
 * @param dificultad la de la partida nueva
 * @param nombre     el del héroe de la partida nueva
 * @param carrera    true si se juega el modo carrera (entonces la dificultad no se usa)
 */
public record Eleccion(boolean retomar, Dificultad dificultad, String nombre, boolean carrera) {

    /** Retomar la guardada; si no se puede cargar, se arranca una nueva con los valores por defecto. */
    public static Eleccion retomarLaGuardada() {
        return new Eleccion(true, MenuDeInicio.DIFICULTAD_POR_DEFECTO, MenuDeInicio.NOMBRE_POR_DEFECTO, false);
    }

    public static Eleccion nueva(Dificultad dificultad, String nombre) {
        return new Eleccion(false, dificultad, nombre, false);
    }

    /** El modo carrera: 10 niveles seguidos, desde el primero. */
    public static Eleccion carrera(String nombre) {
        return new Eleccion(false, MenuDeInicio.DIFICULTAD_POR_DEFECTO, nombre, true);
    }

    /**
     * "Reintentar" en la pantalla del final: lo mismo que se jugó, desde el principio
     * y con una mazmorra nueva. La carrera vuelve al nivel 1; una partida suelta, a su
     * dificultad. Sirve también si se había retomado una guardada.
     *
     * @param carrera la que se jugó (una partida suelta es una carrera de un nivel)
     * @param nombre  el del héroe que la jugó
     */
    public static Eleccion reintento(Carrera carrera, String nombre) {
        ValidacionesUtiles.validarDistintoDeNull(carrera, "carrera");
        return carrera.esCarrera() ? carrera(nombre) : nueva(carrera.dificultadActual(), nombre);
    }
}
