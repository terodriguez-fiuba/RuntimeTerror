package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;


/**
 * Identifica una posición dentro de un tablero y uno de sus pisos.
 *
 * @param tablero índice del tablero
 * @param piso índice del piso
 * @param posicion posición dentro del plano
 * @throws IllegalArgumentException si el índice del tablero o del piso es negativo
 * @throws IllegalArgumentException si {@code posicion} es {@code null}
 */
public record Ubicacion(int tablero, int piso, Posicion posicion) {
    public Ubicacion {
        ValidacionesUtiles.validarFalso(tablero < 0, "El índice del tablero no puede ser negativo");
        ValidacionesUtiles.validarFalso(piso < 0, "El índice del piso no puede ser negativo");
        ValidacionesUtiles.validarDistintoDeNull(posicion, "posicion");
    }

    /**
     * Crea una ubicación en la misma planta con una posición diferente.
     *
     * @param nuevaPosicion posición que tendrá la ubicación resultante
     * @return una ubicación con el mismo tablero y piso que esta
     * @throws IllegalArgumentException si {@code nuevaPosicion} es {@code null}
     */
    public Ubicacion conPosicion(Posicion nuevaPosicion) {
        return new Ubicacion(tablero, piso, nuevaPosicion);
    }

    /**
     * Indica si esta ubicación y otra pertenecen al mismo tablero y piso.
     *
     * @param otra ubicación con la que se compara
     * @return {@code true} si ambas pertenecen al mismo plano
     * @throws IllegalArgumentException si {@code otra} es {@code null}
     */
    public boolean mismoPlano(Ubicacion otra) {
        ValidacionesUtiles.validarDistintoDeNull(otra, "otra");
        return tablero == otra.tablero && piso == otra.piso;
    }
}
