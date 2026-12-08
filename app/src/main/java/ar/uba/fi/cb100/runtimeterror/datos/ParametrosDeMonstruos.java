package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Los números de los monstruos: el bloque "monstruos" de configuracion.json.
 *
 * @param radioGuardian cuántas celdas se aleja el Guardián de donde nace
 */
public record ParametrosDeMonstruos(int radioGuardian) {

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @throws IllegalArgumentException si el radio no es mayor que cero
     */
    public ParametrosDeMonstruos {
        ValidacionesUtiles.esMayorQueCero(radioGuardian, "radioGuardian");
    }
}
