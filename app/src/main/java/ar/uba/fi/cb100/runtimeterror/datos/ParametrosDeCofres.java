package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Cuánto hace cada contenido de cofre que tiene un número: el bloque "cofres" de
 * configuracion.json.
 *
 * @param danioTrampa       energía que quita la Trampa
 * @param energiaRecuperada energía que devuelve el cofre de Energía
 * @param pasosEscalador    pasos que dura el Escalador (atravesar paredes)
 * @param pasosSomnifero    pasos que duermen los monstruos con el Somnífero
 */
public record ParametrosDeCofres(int danioTrampa, int energiaRecuperada, int pasosEscalador, int pasosSomnifero) {

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @throws IllegalArgumentException si algún valor no es mayor que cero
     */
    public ParametrosDeCofres {
        ValidacionesUtiles.esMayorQueCero(danioTrampa, "danioTrampa");
        ValidacionesUtiles.esMayorQueCero(energiaRecuperada, "energiaRecuperada");
        ValidacionesUtiles.esMayorQueCero(pasosEscalador, "pasosEscalador");
        ValidacionesUtiles.esMayorQueCero(pasosSomnifero, "pasosSomnifero");
    }
}
