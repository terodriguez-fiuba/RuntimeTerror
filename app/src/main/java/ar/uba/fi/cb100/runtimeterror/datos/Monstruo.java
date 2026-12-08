package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import java.util.Map;

/**
 * Clase base de los distintos tipos de monstruos de la mazmorra.
 * Cada monstruo mantiene su propio estado de sueno.
 * Las posiciones son administradas por el plano.
 */
public abstract class Monstruo implements CeldeableDeMazmorra {

    private static final int DANIO_POR_ENCUENTRO = 30;

    private boolean dormido;
    private int suspensionesTemporales;
    private Integer ultimoPasoDeEncuentro;

    /**
     * Ejecuta el turno del monstruo.
     * Si esta dormido, no realiza ningun movimiento.
     * Si alcanza al heroe, aplica el efecto correspondiente a su tipo.
     *
     * @param ctx contexto de la partida
     */
    public final void actuar(ContextoDeJuego ctx) {
        ValidacionesUtiles.validarDistintoDeNull(ctx, "ctx");

        antesDeActuar(ctx);

        if (estaDormido()) {
            return;
        }

        Plano plano = ctx.planoActual();
        Posicion heroe = ctx.ubicacionHeroe().posicion();

        Posicion destino = decidirMovimiento(plano, heroe);

        plano.monstruos().mover(this, destino);

        if (plano.monstruos().posicionDe(this).equals(heroe)) {
            encontrarseConHeroe(ctx);
        }
    }

    /**
     * Resuelve el encuentro cuando el heroe entra en la
     * posicion ocupada por este monstruo.
     *
     * @param ctx contexto de la partida
     */
    public final void encontrarseConHeroe(ContextoDeJuego ctx) {
        ValidacionesUtiles.validarDistintoDeNull(ctx, "ctx");

        if (estaDormido()) {
            return;
        }

        int pasoActual = ctx.pasoActual();

        if (ultimoPasoDeEncuentro != null
                && ultimoPasoDeEncuentro == pasoActual) {
            return;
        }

        ultimoPasoDeEncuentro = pasoActual;
        alAlcanzarAlHeroe(ctx);
    }

    /**
     * Cambia el estado del monstruo a dormido.
     */
    public void dormir() {
        dormido = true;
    }

    /**
     * Cambia el estado del monstruo a despierto.
     */
    public void despertar() {
        dormido = false;
    }

    /**
     * Indica si el monstruo se encuentra dormido.
     *
     * @return true si esta dormido, false en caso contrario
     */
    public final boolean estaDormido() {
        return dormido || suspensionesTemporales > 0;
    }


    /**
     * Suspende temporalmente al monstruo.
     * Cada aplicacion debe tener su propio evento de finalizacion.
     */
    public final void aplicarSuenoTemporal() {
        suspensionesTemporales++;
    }

    /**
     * Finaliza una suspension temporal.
     * No modifica el estado de sueno natural.
     */
    public final void finalizarSuenoTemporal() {
        if (suspensionesTemporales > 0) {
            suspensionesTemporales--;
        }
    }

    /**
     * Indica si existe alguna suspension temporal vigente.
     *
     * @return true si el monstruo esta suspendido temporalmente
     */
    public final boolean tieneSuenoTemporal() {
        return suspensionesTemporales > 0;
    }

    /**
     * Indica si el monstruo se encuentra dormido por su
     * estado natural, independientemente de los efectos temporales.
     *
     * @return true si esta dormido naturalmente
     */
    public final boolean estaDormidoNaturalmente() {
        return dormido;
    }

    /**
     * Devuelve la cantidad de suspensiones temporales activas.
     *
     * @return cantidad de suspensiones
     */
    public final int cantidadSuspensionesTemporales() {
        return suspensionesTemporales;
    }

    /**
     * Restaura el estado de sueno de un monstruo.
     *
     * @param dormidoNaturalmente estado de sueno natural
     * @param suspensiones cantidad de suspensiones temporales activas
     */
    public final void restaurarEstadoDeSueno(
            boolean dormidoNaturalmente, int suspensiones) {

        ValidacionesUtiles.validarFalso(suspensiones < 0, "Las suspensiones no pueden ser negativas");

        this.dormido = dormidoNaturalmente;
        this.suspensionesTemporales = suspensiones;
    }

    /**
     * Lo que un tipo de monstruo necesita guardar además de lo que tienen todos
     * (posición, sueño). Por defecto, nada. El guardado lo pide sin preguntar
     * de qué tipo es el monstruo.
     *
     * @return claves y valores como texto (copia no modificable)
     */
    public Map<String, String> estadoPropio() {
        return Map.of();
    }

    /**
     * Vuelve a poner lo que devolvió {@link #estadoPropio()} al guardar. Por
     * defecto no hace nada. Si falta una clave (por ejemplo, una partida
     * guardada antes de agregarla), se queda con lo que tenía.
     *
     * @param estado lo guardado; puede estar vacío pero no ser null
     */
    public void restaurarEstadoPropio(Map<String, String> estado) {
        ValidacionesUtiles.validarDistintoDeNull(estado, "estado");
    }

    /**
     * Permite que cada tipo de monstruo realice acciones previas
     * a su movimiento, incluso cuando esta dormido.
     *
     * Por defecto no realiza ninguna accion.
     *
     * @param ctx contexto actual de la partida
     */
    protected void antesDeActuar(ContextoDeJuego ctx) {
        // No requiere preparacion por defecto.
    }

    /**
     * Decide la posicion a la que el monstruo intentara moverse.
     * Cada tipo de monstruo implementa su propia estrategia.
     *
     * @param plano plano donde se encuentra el monstruo
     * @param heroe posicion actual del heroe
     * @return siguiente posicion elegida
     */
    protected abstract Posicion decidirMovimiento(Plano plano, Posicion heroe);

    /**
     * Aplica el daño básico de un encuentro al héroe.
     *
     * @param ctx contexto de la partida
     */
    protected final void golpearHeroe(ContextoDeJuego ctx) {
        ctx.heroe().recibirGolpe(DANIO_POR_ENCUENTRO);
    }

    /**
     * Aplica el daño básico y devuelve al monstruo
     * a su posición inicial.
     *
     * @param ctx contexto de la partida
     */
    protected final void golpearYVolverAlInicio(ContextoDeJuego ctx) {
        golpearHeroe(ctx);
        ctx.planoActual().monstruos().devolverAlInicio(this);
    }

    /**
     * Aplica el efecto particular del monstruo al alcanzar al heroe.
     *
     * @param ctx contexto de la partida
     */
    protected abstract void alAlcanzarAlHeroe(ContextoDeJuego ctx);

    /**
     * Devuelve el identificador del tipo de monstruo.
     *
     * @return identificador del tipo
     */
    public abstract String tipo();

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * No redefine equals ni hashCode: dos monstruos del mismo tipo y en el mismo
     * estado son monstruos distintos (el plano los guarda en un mapa por identidad).
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[dormido=" + estaDormido()
                + ", suspensionesTemporales=" + suspensionesTemporales + "]";
    }
}
