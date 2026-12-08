package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Representa una conexión dirigida entre dos ubicaciones de la mazmorra.
 *
 * @param origen ubicación desde la que parte la conexión
 * @param destino ubicación a la que llega la conexión
 * @throws IllegalArgumentException si el origen o el destino es {@code null}
 */
public record Conexion(Ubicacion origen, Ubicacion destino) {
    public Conexion {
        ValidacionesUtiles.validarDistintoDeNull(origen, "origen");
        ValidacionesUtiles.validarDistintoDeNull(destino, "destino");
    }
}
