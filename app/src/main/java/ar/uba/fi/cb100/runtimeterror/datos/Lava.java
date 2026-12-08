package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Celda de lava: la pisan todos y cuesta lo mismo para cualquiera (ningún efecto la cambia).
 */
public class Lava extends CeldaDeMazmorra {

    private static final char SIMBOLO = '^';

    /**
     * @param costo lo que cuesta pisarla sin efectos
     * @throws IllegalArgumentException si es negativo
     */
    public Lava(int costo) {
        super(costo);
    }

    @Override
    public boolean admite(CeldeableDeMazmorra quien) {
        ValidacionesUtiles.validarDistintoDeNull(quien, "quien");
        return true;
    }

    @Override
    public char simbolo() {
        return SIMBOLO;
    }
}
