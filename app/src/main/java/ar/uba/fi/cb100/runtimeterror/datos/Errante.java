package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import java.util.List;
import java.util.Random;

/**
 * Monstruo que se desplaza aleatoriamente entre las
 * posiciones vecinas transitables de su plano.
 */
public class Errante extends Monstruo {

    private final Random random;

    /**
     * Crea un errante con el generador aleatorio indicado.
     *
     * @param random generador utilizado para elegir movimientos
     */
    public Errante(Random random) {
        ValidacionesUtiles.validarDistintoDeNull(random, "random");
        this.random = random;
    }

    /**
     * Elige aleatoriamente una posicion vecina transitable.
     * Si no hay vecinos disponibles, permanece en su posicion.
     *
     * @param plano plano donde se encuentra el monstruo
     * @param heroe posicion del heroe, que el errante ignora
     * @return posicion elegida para el movimiento
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        Posicion actual = plano.monstruos().posicionDe(this);
        List<Posicion> vecinos = plano.grafo().vecinosTransitables(actual);

        if (vecinos.isEmpty()) {
            return actual;
        }

        int indice = random.nextInt(vecinos.size());
        return vecinos.get(indice);
    }

    /**
     * Devuelve el tipo de monstruo.
     *
     * @return nombre del tipo
     */
    @Override
    public String tipo() {
        return "ERRANTE";
    }

    /**
     * Descuenta 30 puntos de energia al heroe y devuelve
     * al errante a su posicion inicial.
     *
     * @param ctx contexto de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(ContextoDeJuego ctx) {
        golpearYVolverAlInicio(ctx);
    }
}
