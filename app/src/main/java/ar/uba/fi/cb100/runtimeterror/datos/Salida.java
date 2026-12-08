package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Celda de salida: al entrar en ella, el héroe gana la partida.
 */
public class Salida extends CeldaDeMazmorra {

    private static final char SIMBOLO = 'S';

    /**
     * @param costo lo que cuesta pisarla sin efectos
     * @throws IllegalArgumentException si es negativo
     */
    public Salida(int costo) {
        super(costo);
    }

    @Override
    public boolean admite(CeldeableDeMazmorra quien) {
        ValidacionesUtiles.validarDistintoDeNull(quien, "quien");
        return true;
    }

    /** Pisar la salida es ganar. */
    @Override
    public void alEntrar(ContextoDeJuego ctx) {
        ValidacionesUtiles.validarDistintoDeNull(ctx, "ctx");
        ctx.ganar();
    }

    @Override
    public char simbolo() {
        return SIMBOLO;
    }
}
