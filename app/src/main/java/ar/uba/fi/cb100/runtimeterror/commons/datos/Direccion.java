package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Las cuatro direcciones en las que se puede mover un personaje dentro de un plano.
 * Cada una sabe cuánto cambian la fila y la columna al moverse en ese sentido,
 * así nadie tiene que preguntar "si es ARRIBA, restá una fila".
 */
public enum Direccion {
//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------

    ARRIBA(-1, 0),
    ABAJO(1, 0),
    IZQUIERDA(0, -1),
    DERECHA(0, 1);

//ATRIBUTOS -----------------------------------------------------------------------------------------------

    private final int dFila;
    private final int dColumna;

//CONSTRUCTORES -------------------------------------------------------------------------------------------

    /**
     * Pre: dFila y dColumna valen -1, 0 o 1, y exactamente uno de los dos es distinto de 0.
     * Post: la dirección queda creada con esos desplazamientos.
     */
    Direccion(int dFila, int dColumna) {
        this.dFila = dFila;
        this.dColumna = dColumna;
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------

    /**
     * Obtiene la posición vecina al aplicar esta dirección.
     *
     * @param posicion posición desde la que se calcula la vecina
     * @return posición desplazada una celda en esta dirección
     * @throws IllegalArgumentException si {@code posicion} es {@code null}
     * @throws ArithmeticException si una coordenada excede el rango de {@code int}
     * @throws IllegalArgumentException si el desplazamiento produce una coordenada menor que 1
     */
    public Posicion aplicar(Posicion posicion) {
        ValidacionesUtiles.validarDistintoDeNull(posicion, "posicion");
        return new Posicion(
                Math.addExact(posicion.fila(), dFila),
                Math.addExact(posicion.columna(), dColumna));
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------

    /**
     * Post: devuelve cuánto cambia la fila al moverse en esta dirección (-1, 0 o 1).
     */
    public int getDeltaFila() {
        return dFila;
    }

    /**
     * Post: devuelve cuánto cambia la columna al moverse en esta dirección (-1, 0 o 1).
     */
    public int getDeltaColumna() {
        return dColumna;
    }
}
