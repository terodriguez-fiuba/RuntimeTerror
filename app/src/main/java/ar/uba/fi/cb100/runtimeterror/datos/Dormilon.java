
package ar.uba.fi.cb100.runtimeterror.datos;

import java.util.Map;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.commons.funcional.CaminoMinimo;

/**
 * Monstruo que permanece dormido hasta detectar al heroe
 * a una distancia de tres celdas o menos.
 *
 * Al detectarlo, programa su despertar para el siguiente
 * paso. Una vez despierto, lo persigue por el camino de
 * menor costo.
 */
public class Dormilon extends Monstruo {

    private static final int DISTANCIA_DESPERTAR = 3;

    /** La clave con la que se guarda si espera al héroe. */
    private static final String ESPERANDO_PROXIMIDAD = "esperandoProximidad";
    private boolean esperandoProximidad;

    /**
     * Crea un monstruo inicialmente dormido.
     */
    public Dormilon() {
        dormir();
        esperandoProximidad = true;
    }

    /**
     * Comprueba si el heroe esta suficientemente cerca
     * para programar el despertar del monstruo.
     *
     * La deteccion se realiza incluso mientras duerme.
     *
     * @param ctx contexto actual de la partida
     */
    @Override
    protected void antesDeActuar(ContextoDeJuego ctx) {
        if (tieneSuenoTemporal()) {
            return;
        }

        if (!estaDormido()) {
            esperandoProximidad = false;
            return;
        }

        if (!esperandoProximidad) {
            return;
        }

        Plano plano = ctx.planoActual();
        Posicion actual = plano.monstruos().posicionDe(this);
        Posicion heroe = ctx.ubicacionHeroe().posicion();

        if (actual.distancia(heroe) <= DISTANCIA_DESPERTAR) {
            ctx.agenda().programar(
                    ctx.pasoActual() + 1,
                    new DespertarMonstruo(this));

            esperandoProximidad = false;
        }
    }

    /**
     * Persigue al heroe utilizando el camino de menor costo.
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
     * Quita energia al heroe y devuelve al monstruo
     * a su posicion inicial.
     *
     * @param ctx contexto actual de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(ContextoDeJuego ctx) {
        golpearYVolverAlInicio(ctx);
    }

    /**
     * @return true si todavía espera que el héroe se acerque para despertarse
     */
    public boolean estaEsperandoProximidad() {
        return esperandoProximidad;
    }

    /**
     * Para el guardado: si todavía espera al héroe. Solo el Dormilón tiene esto.
     */
    @Override
    public Map<String, String> estadoPropio() {
        return Map.of(ESPERANDO_PROXIMIDAD, String.valueOf(esperandoProximidad));
    }

    /**
     * Al cargar: el catálogo lo crea esperando, y acá se le pisa lo que tenía al guardar.
     */
    @Override
    public void restaurarEstadoPropio(Map<String, String> estado) {
        super.restaurarEstadoPropio(estado);
        if (estado.containsKey(ESPERANDO_PROXIMIDAD)) {
            this.esperandoProximidad = Boolean.parseBoolean(estado.get(ESPERANDO_PROXIMIDAD));
        }
    }

    /**
     * Identifica el tipo de monstruo.
     *
     * @return identificador DORMILON
     */
    @Override
    public String tipo() {
        return "DORMILON";
    }
}
