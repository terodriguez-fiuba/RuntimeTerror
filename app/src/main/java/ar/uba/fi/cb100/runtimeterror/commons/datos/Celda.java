package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Un casillero de un {@link Tablero}, con lo que tiene arriba.
 *
 * <p>Puede tener varias cosas a la vez (en la mazmorra, un monstruo parado
 * sobre un cofre). Si un juego permite una sola, como el tateti, lo controla
 * la regla de ese juego, no la celda.</p>
 *
 * <p>La celda no sabe en qué posición está: eso lo sabe el tablero. Cada juego
 * puede tener sus propios tipos de celda extendiendo esta clase (en la
 * mazmorra: piso, agua, lava, pared…).</p>
 *
 * @param <T> lo que se puede poner arriba
 */
public class Celda<T extends Celdeable> {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    /** Lo que está arriba, en el orden en que llegó. */
    private final List<T> contenido;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Post: la celda queda vacía.
     */
    public Celda() {
        this.contenido = new ArrayList<>();
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Pone algo arriba de la celda.
     *
     * @param algo lo que se pone
     * @throws IllegalArgumentException si es null
     * @throws IllegalArgumentException si ya está en esta celda
     */
    public void poner(T algo) {
        ValidacionesUtiles.validarDistintoDeNull(algo, "algo");
        ValidacionesUtiles.validarFalso(contiene(algo), "Ya está en esta celda: " + algo);
        contenido.add(algo);
    }

    /**
     * Saca algo de arriba de la celda. Busca ese mismo objeto (con ==), no uno
     * igual: dos cofres con el mismo contenido son cofres distintos.
     *
     * @param algo lo que se saca
     * @return true si estaba y se sacó; false si no estaba
     */
    public boolean quitar(T algo) {
        for (int i = 0; i < contenido.size(); i++) {
            if (contenido.get(i) == algo) {
                contenido.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * @return true si ese mismo objeto (con ==) está arriba de esta celda
     */
    public boolean contiene(T algo) {
        for (T elemento : contenido) {
            if (elemento == algo) {
                return true;
            }
        }
        return false;
    }

    /**
     * @return true si no hay nada arriba
     */
    public boolean estaVacia() {
        return contenido.isEmpty();
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------
    /**
     * @return una copia de lo que está arriba, en el orden en que llegó
     */
    public List<T> getContenido() {
        return List.copyOf(contenido);
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * Dos celdas son iguales si son de la misma clase y tienen lo mismo arriba.
     * Las subclases que guardan más datos (un costo, si está abierta) los suman.
     */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        Celda<?> otra = (Celda<?>) objeto;
        return contenido.equals(otra.contenido);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), contenido);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + contenido;
    }
}
