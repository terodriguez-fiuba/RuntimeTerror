package ar.uba.fi.cb100.runtimeterror.datos;


/**
 * Lo que se puede poner adentro de un cofre: se <b>aplica</b> al abrirlo.
 *
 * <p>Se llama por lo que puede hacer (como {@link Usable}), no por lo que es:
 * el Cofre es la cosa; esto es lo que va adentro. Cada implementación aplica
 * lo suyo al abrirse y expone un tipo estable para reconstruirla al cargar.</p>
 */
public interface Aplicable {

    /**
     * Aplica el comportamiento de este contenido en la partida actual.
     *
     * @param contexto acceso a los elementos de la partida que el contenido necesita
     */
    void aplicar(ContextoDeJuego contexto);

    /**
     * Devuelve el identificador estable de este tipo de contenido.
     *
     * @return tipo del contenido
     */
    String tipo();
}
