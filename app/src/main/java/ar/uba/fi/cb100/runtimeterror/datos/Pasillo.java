package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Celda que conecta este plano con otro tablero y puede estar cerrada.
 *
 * <p>Cerrado, frena a quien cruza conexiones (el héroe) hasta que se lo abra
 * con la Llave. A los monstruos no los frena: nunca cambian de plano.</p>
 */
public class Pasillo extends CeldaDeConexion implements Abrible {

    public static final char SIMBOLO_ABIERTO = 'P';
    public static final char SIMBOLO_CERRADO = 'X';

    private boolean abierto;

    public Pasillo(int costo, Conexion conexion, boolean abierto) {
        super(costo, conexion);
        this.abierto = abierto;
    }

    /** Abierto, pasa cualquiera; cerrado, solo quien no cruza conexiones. */
    @Override
    public boolean admite(CeldeableDeMazmorra quien) {
        ValidacionesUtiles.validarDistintoDeNull(quien, "quien");
        return abierto || !quien.cruzaConexiones();
    }

    @Override
    public boolean estaAbierto() {
        return abierto;
    }

    @Override
    public void abrir() {
        abierto = true;
    }

    @Override
    public char simbolo() {
        return abierto ? SIMBOLO_ABIERTO : SIMBOLO_CERRADO;
    }

    @Override
    public boolean equals(Object objeto) {
        if (!super.equals(objeto)) {
            return false;
        }
        return abierto == ((Pasillo) objeto).abierto;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + Boolean.hashCode(abierto);
    }

    @Override
    public String toString() {
        return "Pasillo[costo=" + getCosto()
                + ", conexion=" + getConexion()
                + ", abierto=" + abierto
                + "]";
    }
}
