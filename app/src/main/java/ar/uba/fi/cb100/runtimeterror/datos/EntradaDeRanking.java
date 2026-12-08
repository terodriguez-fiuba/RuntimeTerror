package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Una entrada del ranking ordenable por puntaje.
 *
 * @param nombre nombre del jugador
 * @param puntaje puntaje obtenido
 * @param dificultad dificultad de la partida
 * @param fecha fecha asociada al resultado
 * @param conTrucos true si la partida se jugó con trucos (un ranking viejo sin el campo lo lee como false)
 */
public record EntradaDeRanking(String nombre, int puntaje, Dificultad dificultad, String fecha, boolean conTrucos)
        implements Comparable<EntradaDeRanking> {

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /** Una entrada de una partida jugada sin trucos. */
    public EntradaDeRanking(String nombre, int puntaje, Dificultad dificultad, String fecha) {
        this(nombre, puntaje, dificultad, fecha, false);
    }

//GETTERS -------------------------------------------------------------------------------------------------
    /**
     * @return el nombre como se muestra en la tabla: si se jugó con trucos, lo aclara
     */
    public String nombreParaMostrar() {
        return conTrucos ? nombre + " (con trucos)" : nombre;
    }

//METODOS GENERALES ---------------------------------------------------------------------------------------
    /**
     * Compara esta entrada con otra según su posición en el ranking. El criterio es, en orden:
     * puntaje (el mayor primero); si empatan, fecha (la más reciente primero, suponiendo formato
     * ISO {@code yyyy-MM-dd}); si empatan, nombre (alfabéticamente); si empatan, dificultad
     * (la más difícil primero); y si empatan, la partida sin trucos primero. Solo dos entradas
     * idénticas en los cinco campos dan cero: si no, el TreeSet del ranking descartaría una.
     *
     * @param otra entrada con la que se compara.
     * @return número negativo si esta entrada va antes que otra en el ranking, cero si son iguales,
     *         número positivo si va después.
     * @throws IllegalArgumentException si la entrada a comparar es nula.
     */
    @Override
    public int compareTo(EntradaDeRanking otra) {
        ValidacionesUtiles.validarDistintoDeNull(otra, "otra");
        if (this.puntaje != otra.puntaje) {
            return Integer.compare(otra.puntaje, this.puntaje);
        }
        if (!this.fecha.equals(otra.fecha)) {
            return otra.fecha.compareTo(this.fecha);
        }
        if (!this.nombre.equals(otra.nombre)) {
            return this.nombre.compareTo(otra.nombre);
        }
        if (this.dificultad != otra.dificultad) {
            return otra.dificultad.compareTo(this.dificultad);
        }
        // false va antes que true: la partida sin trucos queda más arriba.
        return Boolean.compare(this.conTrucos, otra.conTrucos);
    }
}
