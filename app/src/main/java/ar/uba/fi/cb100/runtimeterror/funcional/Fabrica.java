package ar.uba.fi.cb100.runtimeterror.funcional;

/**
 * Crea un ejemplar de un tipo registrado en un catálogo.
 *
 * @param <T> tipo de objeto que produce la fábrica
 */
@FunctionalInterface
public interface Fabrica<T> {

    /**
     * Crea un objeto con la configuración propia de esta fábrica.
     *
     * @return objeto creado, distinto de {@code null}
     */
    T crear();
}
