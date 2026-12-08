package ar.uba.fi.cb100.runtimeterror.datos;


/**
 * Comportamiento de un contenido que puede guardarse en la mochila y usarse
 * durante la partida.
 */
public interface Usable {

    /**
     * Usa el objeto en la partida actual.
     *
     * @param contexto acceso a los elementos de la partida que el objeto necesita
     */
    void usar(ContextoDeJuego contexto);

    /**
     * Devuelve la clave estable con la que el objeto se guarda en la mochila.
     *
     * @return identificador del objeto
     */
    String id();
}
