package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.commons.funcional.CaminoMinimo;

/**
 * Monstruo que persigue al heroe y roba objetos de su mochila.
 */
public class Ladron extends Monstruo {

    /**
     * Calcula el siguiente movimiento hacia el heroe.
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
     * Roba un objeto aleatorio. Si la mochila esta vacia,
     * aplica un golpe de 30 puntos de energia.
     * Finalmente, regresa a su posicion inicial.
     *
     * @param ctx contexto de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(ContextoDeJuego ctx) {
        if (ctx.mochila().estaVacia()) {
            golpearHeroe(ctx);
        } else {
            ctx.mochila().sacarAlAzar(ctx.random());
        }

        ctx.planoActual().monstruos().devolverAlInicio(this);
    }

    /**
     * @return identificador del tipo de monstruo
     */
    @Override
    public String tipo() {
        return "LADRON";
    }
}
