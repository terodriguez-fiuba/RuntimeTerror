package ar.uba.fi.cb100.runtimeterror.commons.datos;

/**
 * Lo que se puede programar en una {@link Agenda} para que pase en un paso
 * futuro (una acción). Se llama por lo que puede hacer, igual que {@link Celdeable}:
 * la Agenda es la cosa; esto es lo que se anota en ella.
 *
 * <p>Cada acción sabe ejecutarse sola: la agenda no pregunta de qué tipo es.
 * Es genérica en el contexto que recibe: en la mazmorra es la partida
 * (ContextoDeJuego); en otro juego, lo que ese juego necesite.</p>
 *
 * @param <C> lo que recibe la acción al ejecutarse
 */
public interface Programable<C> {

    /**
     * Hace lo que la acción tiene que hacer cuando llega su paso.
     *
     * @param contexto el juego en curso
     */
    void ejecutar(C contexto);

    /**
     * @return el nombre con el que se guarda y se vuelve a armar
     */
    String tipo();
}
