package ar.uba.fi.cb100.runtimeterror.commons.datos;

/**
 * Algo que se puede poner arriba de una {@link Celda}: en la mazmorra, un
 * monstruo o un cofre; en un tateti, una ficha.
 *
 * <p>No tiene métodos: solo marca qué cosas pueden ir en un tablero. Lo que
 * cada juego le pregunte a lo que está arriba va en su propia interfaz, que
 * extiende a esta (por ejemplo, CeldeableDeMazmorra).</p>
 *
 * <p>Lo que se pone en una celda <b>no sabe dónde está</b>: eso lo sabe el
 * {@link Tablero}.</p>
 */
public interface Celdeable {
}
