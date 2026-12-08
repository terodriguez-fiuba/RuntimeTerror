package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.commons.funcional.CaminoMinimo;

/**
 * Monstruo que persigue al heroe por el camino de menor costo.
 */
public class Cazador extends Monstruo {

    /**
     * Calcula el siguiente paso del camino minimo hacia el heroe.
     *
     * @param plano plano donde se encuentra el monstruo
     * @param heroe posicion actual del heroe
     * @return siguiente posicion del camino minimo
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        Posicion actual = plano.monstruos().posicionDe(this);

        return CaminoMinimo.siguientePaso(
                plano.grafo().comoGrafo(), actual, heroe);
    }

    /**
     * Quita 30 puntos de energia al heroe y vuelve al inicio.
     *
     * @param ctx contexto de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(ContextoDeJuego ctx) {
        golpearYVolverAlInicio(ctx);
    }

    /**
     * @return identificador del tipo de monstruo
     */
    @Override
    public String tipo() {
        return "CAZADOR";
    }
}
