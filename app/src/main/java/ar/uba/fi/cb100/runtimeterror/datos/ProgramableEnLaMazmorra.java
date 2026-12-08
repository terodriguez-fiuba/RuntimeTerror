package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Programable;

import java.util.Optional;

/**
 * Lo que se puede programar en la agenda de la mazmorra (QuitarEfecto,
 * DespertarMonstruo, DespertarTodos): recibe la partida al ejecutarse.
 *
 * <p>Suma a la {@link Programable} genérica las dos preguntas que la mazmorra les
 * hace a todas sus acciones, para no preguntar de qué clase es cada una:</p>
 * <ul>
 *   <li>{@link #quitaElEfecto}: para mostrar cuántos pasos le quedan a un efecto.</li>
 *   <li>{@link #referencia}: a qué apunta, para guardarla.</li>
 * </ul>
 */
public interface ProgramableEnLaMazmorra extends Programable<ContextoDeJuego> {

    /**
     * Por defecto, false. La redefine solo la acción que quita efectos.
     *
     * @param efecto el efecto por el que se pregunta
     * @return true si esta acción quita justo ese efecto (el mismo objeto)
     */
    default boolean quitaElEfecto(Efecto efecto) {
        return false;
    }

    /**
     * A qué apunta esta acción, con números, para guardarla.
     *
     * @param heroe    el héroe de la partida (dueño de los efectos)
     * @param mazmorra la mazmorra (dueña de los planos y sus monstruos)
     * @return la referencia, o vacío si lo que apuntaba ya no está (por ejemplo, un
     *         efecto que ya se quitó): entonces no hace falta guardarla
     */
    Optional<Referencia> referencia(Heroe heroe, Mazmorra mazmorra);
}
