package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Celda de pared: solo la pisa quien atraviesa paredes (el héroe con el
 * Escalador). Si la pisa, le cuesta como el piso.
 */
public class Pared extends CeldaDeMazmorra {

    private static final char SIMBOLO = '#';

    /**
     * @param costoPiso lo que cuesta pisarla sin efectos
     * @throws IllegalArgumentException si es negativo
     */
    public Pared(int costoPiso) {
        super(costoPiso);
    }

    @Override
    public boolean admite(CeldeableDeMazmorra quien) {
        ValidacionesUtiles.validarDistintoDeNull(quien, "quien");
        return quien.atraviesaParedes();
    }

    @Override
    public char simbolo() {
        return SIMBOLO;
    }
}
