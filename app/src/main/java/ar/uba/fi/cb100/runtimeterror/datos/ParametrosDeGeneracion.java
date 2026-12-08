package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Parámetros necesarios para generar y validar un plano de mazmorra.
 *
 * @param dificultad dificultad para la que se genera el plano
 * @param filas cantidad de filas del plano
 * @param columnas cantidad de columnas del plano
 * @param semilla semilla para reproducir la generación, o {@code null} para
 *        utilizar una semilla no especificada
 * @param cofres cantidad de cofres que debe contener el plano
 * @param monstruos cantidad de monstruos que debe contener el plano
 * @param conSalida indica si el plano debe contener una salida
 */
public record ParametrosDeGeneracion(
        Dificultad dificultad,
        int filas,
        int columnas,
        Long semilla,
        int cofres,
        int monstruos,
        boolean conSalida) {

    /**
     * Valida los parámetros de generación.
     *
     * <p>Precondición: ninguna.</p>
     * <p>Postcondición: los parámetros describen dimensiones positivas,
     * cantidades no negativas y una dificultad definida.</p>
     *
     * @throws IllegalArgumentException si {@code dificultad} es {@code null}
     * @throws IllegalArgumentException si las dimensiones no son positivas o
     *         si las cantidades de cofres o monstruos son negativas
     */
    public ParametrosDeGeneracion {
        ValidacionesUtiles.validarDistintoDeNull(dificultad, "dificultad");

        ValidacionesUtiles.validarFalso(filas <= 0 || columnas <= 0,
                "Las filas y columnas deben ser positivas");
        ValidacionesUtiles.validarFalso(cofres < 0 || monstruos < 0,
                "Las cantidades de cofres y monstruos no pueden ser negativas");
    }
}
