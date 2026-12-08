package ar.uba.fi.cb100.runtimeterror.datos;

/**
 * Define el comportamiento de un elemento que puede abrirse.
 */
public interface Abrible {
    /**
     * Indica si el elemento está abierto.
     *
     * @return {@code true} si está abierto
     */
    boolean estaAbierto();

    /**
     * Abre el elemento.
     */
    void abrir();
}
