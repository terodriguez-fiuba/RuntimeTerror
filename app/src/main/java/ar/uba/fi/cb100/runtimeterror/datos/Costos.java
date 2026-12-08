package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Costos de movimiento según el terreno.
 * @param piso costo de moverse por piso
 * @param agua costo de moverse por agua
 * @param lava costo de moverse por lava
 */
public record Costos(int piso, int agua, int lava) {

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Rechaza costos negativos; un costo cero es válido.
     * @throws IllegalArgumentException si algún costo es negativo
     */
    public Costos {
        ValidacionesUtiles.validarFalso(piso < 0 || agua < 0 || lava < 0, "Los costos no pueden ser negativos");
    }
}
