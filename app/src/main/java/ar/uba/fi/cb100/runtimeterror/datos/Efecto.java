package ar.uba.fi.cb100.runtimeterror.datos;

/**
 * Un efecto activo del héroe (los zapatos, el Escalador, el Escudo): cambia una
 * regla puntual mientras dura.
 *
 * <p>Es una clase y no una interfaz porque es una cosa, no un "puede hacer"
 * (igual que la celda). Tiene las preguntas que el héroe les hace a todos sus
 * efectos, con la respuesta de un efecto que no cambia nada; cada efecto
 * redefine solo la regla que altera. Así ni el agua ni la pared saben qué es
 * un zapato o un Escalador.</p>
 */
public abstract class Efecto {

    /**
     * Identifica el tipo concreto para guardarlo y reconstruirlo.
     *
     * @return nombre estable del tipo de efecto
     */
    public abstract String tipo();

    /**
     * Cuánto cuesta el agua con este efecto. Por defecto, lo mismo.
     *
     * @param costo costo que venía (de la celda o de otro efecto)
     * @return costo que debe pagar el héroe
     */
    public int costoAgua(int costo) {
        return costo;
    }

    /**
     * Si con este efecto el héroe puede pararse arriba de una pared. Por defecto, no.
     *
     * @return true cuando el efecto permite atravesarlas
     */
    public boolean atraviesaParedes() {
        return false;
    }

    /**
     * Si este efecto se gasta en lugar de que el héroe pierda energía por un golpe. Por defecto, no.
     *
     * @return true cuando el golpe debe ser absorbido
     */
    public boolean absorbeGolpe() {
        return false;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * No redefine equals ni hashCode: dos efectos iguales activos a la vez son
     * distintos (la agenda quita cada uno en su paso).
     */
    @Override
    public String toString() {
        return tipo();
    }
}
