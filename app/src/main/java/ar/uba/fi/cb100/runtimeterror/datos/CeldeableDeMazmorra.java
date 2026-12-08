package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Celdeable;

/**
 * Lo que se puede poner en una celda de la mazmorra: el héroe, los monstruos y
 * los cofres. Es el {@link Celdeable} de este juego.
 *
 * <p>Tiene las preguntas que una celda le hace a quien quiere entrar
 * ({@link CeldaDeMazmorra#admite}). Cada elemento contesta lo suyo, así la
 * celda no pregunta de qué clase es. Las respuestas por defecto son las de
 * alguien sin habilidades especiales.</p>
 *
 * <p>Un elemento no sabe dónde está: lo sabe el plano (o, para el héroe, la partida).</p>
 */
public interface CeldeableDeMazmorra extends Celdeable {

    /**
     * Alguien sin habilidades especiales: no atraviesa paredes ni cruza
     * conexiones. Es lo que puede pisar cualquier monstruo, y se usa para armar
     * el grafo de los monstruos y para la alcanzabilidad.
     */
    CeldeableDeMazmorra COMUN = new CeldeableDeMazmorra() {
        @Override
        public String toString() {
            return "CeldeableDeMazmorra.COMUN";
        }
    };

    /**
     * La pregunta de la {@link Pared}.
     * @return true si puede pararse arriba de una pared (el héroe con el Escalador)
     */
    default boolean atraviesaParedes() {
        return false;
    }

    /**
     * La pregunta del {@link Pasillo} cerrado: a quien cruza conexiones lo frena;
     * a quien no (los monstruos, que nunca cambian de plano), lo deja pasar.
     * @return true si usa las escaleras y los pasillos para cambiar de plano (el héroe)
     */
    default boolean cruzaConexiones() {
        return false;
    }
}
