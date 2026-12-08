package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Comportamiento común de las celdas que conectan ubicaciones de la mazmorra
 * (Escalera y Pasillo): al entrar, el héroe pasa al destino de la conexión.
 */
public abstract class CeldaDeConexion extends CeldaDeMazmorra {

    private final Conexion conexion;

    /**
     * @param costo    lo que cuesta pisarla sin efectos
     * @param conexion a dónde lleva
     * @throws IllegalArgumentException si el costo es negativo
     * @throws IllegalArgumentException si la conexión es null
     */
    protected CeldaDeConexion(int costo, Conexion conexion) {
        super(costo);
        ValidacionesUtiles.validarDistintoDeNull(conexion, "conexion");
        this.conexion = conexion;
    }

    /** Por defecto, la pisan todos. El Pasillo cerrado lo redefine. */
    @Override
    public boolean admite(CeldeableDeMazmorra quien) {
        ValidacionesUtiles.validarDistintoDeNull(quien, "quien");
        return true;
    }

    /** El héroe pasa al otro lado de la conexión. */
    @Override
    public void alEntrar(ContextoDeJuego ctx) {
        ValidacionesUtiles.validarDistintoDeNull(ctx, "ctx");
        ctx.moverHeroeA(conexion.destino());
    }

    public Conexion getConexion() {
        return conexion;
    }

    @Override
    public boolean equals(Object objeto) {
        if (!super.equals(objeto)) {
            return false;
        }
        return conexion.equals(((CeldaDeConexion) objeto).conexion);
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + conexion.hashCode();
    }

    @Override
    public String toString() {
        return getClass().getSimpleName()
                + "[costo=" + getCosto()
                + ", conexion=" + conexion
                + "]";
    }
}
