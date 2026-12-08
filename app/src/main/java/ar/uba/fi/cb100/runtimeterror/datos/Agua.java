package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Celda de agua: la pisan todos, y al héroe le cuesta según sus efectos (con los
 * zapatos, como el piso).
 */
public class Agua extends CeldaDeMazmorra {

    private static final char SIMBOLO = '~';
    /** Lo que cuesta el piso en el que se convierte (el mismo que usa FabricaDePartidas). */
    private static final int COSTO_DEL_PISO = 0;

    /**
     * @param costo lo que cuesta pisarla sin efectos
     * @throws IllegalArgumentException si es negativo
     */
    public Agua(int costo) {
        super(costo);
    }

    @Override
    public boolean admite(CeldeableDeMazmorra quien) {
        ValidacionesUtiles.validarDistintoDeNull(quien, "quien");
        return true;
    }

    /** El costo pasa por los efectos del héroe (por ejemplo, los zapatos de agua). */
    @Override
    public int costoPara(Heroe heroe) {
        ValidacionesUtiles.validarDistintoDeNull(heroe, "heroe");
        return heroe.costoEnAgua(costoBase());
    }

    /**
     * Seca, el agua es piso común. El piso no cuesta energía (caminar cansa por el
     * {@link Desgaste}, decisión del grupo), igual que el que arma la fábrica. Si ya
     * se había visto, el piso nuevo también.
     */
    @Override
    public CeldaDeMazmorra secada() {
        Piso piso = new Piso(COSTO_DEL_PISO);
        if (fueVisitada()) {
            piso.marcarVisitada();
        }
        return piso;
    }

    @Override
    public char simbolo() {
        return SIMBOLO;
    }
}
