package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Parámetros de generación para una dificultad.
 * @param tableros cantidad de tableros
 * @param pisos cantidad de pisos por tablero
 * @param filas filas de cada plano
 * @param columnas columnas de cada plano
 * @param cofres cantidad de cofres
 * @param monstruos cantidad de monstruos
 */
public record ParametrosDificultad(int tableros, int pisos, int filas, int columnas, int cofres, int monstruos) {

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Valida dimensiones positivas y cantidades no negativas.
     * @throws IllegalArgumentException si las dimensiones no son positivas
     *         o si cofres o monstruos son negativos
     */
    public ParametrosDificultad {
        ValidacionesUtiles.esMayorQueCero(tableros, "tableros");
        ValidacionesUtiles.esMayorQueCero(pisos, "pisos");
        ValidacionesUtiles.esMayorQueCero(filas, "filas");
        ValidacionesUtiles.esMayorQueCero(columnas, "columnas");
        ValidacionesUtiles.validarFalso(cofres < 0, "Los cofres no pueden ser negativos");
        ValidacionesUtiles.validarFalso(monstruos < 0, "Los monstruos no pueden ser negativos");
    }
}
