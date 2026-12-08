package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Celda;


/**
 * Una celda de un plano de la mazmorra: el padre de Piso, Agua, Lava, Pared,
 * Salida, Escalera y Pasillo.
 *
 * <p>Acá va solo lo que tienen <b>todas</b>: un costo, decir si dejan entrar a
 * alguien, cuánto le cuesta al héroe, qué pasa al entrar y su símbolo. Lo que
 * es de una sola (la conexión de la escalera, si el pasillo está abierto) va
 * en esa clase.</p>
 *
 * <p>Arriba puede tener {@link CeldeableDeMazmorra}s (monstruos y cofres): eso
 * lo maneja la {@link Celda} de commons.</p>
 */
public abstract class CeldaDeMazmorra extends Celda<CeldeableDeMazmorra> {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    /** Lo que cuesta pisarla sin ningún efecto (Dijkstra de los monstruos). La pared guarda el del piso. */
    private final int costo;
    /** Si el héroe ya pasó por acá (o el Mapa la mostró). No cuenta para equals: cambia durante la partida. */
    private boolean visitada;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @param costo lo que cuesta pisarla sin efectos
     * @throws IllegalArgumentException si es negativo
     */
    protected CeldaDeMazmorra(int costo) {
        ValidacionesUtiles.validarFalso(costo < 0, "El costo no puede ser negativo");
        this.costo = costo;
    }

//METODOS ABSTRACTOS --------------------------------------------------------------------------------------
    /**
     * Si deja entrar a alguien. La celda le pregunta al que quiere entrar lo que
     * necesita saber (por ejemplo, si atraviesa paredes), sin preguntar qué es.
     *
     * @param quien el héroe, un monstruo o {@link CeldeableDeMazmorra#COMUN}
     * @throws IllegalArgumentException si quien es null
     */
    public abstract boolean admite(CeldeableDeMazmorra quien);

    /**
     * @return el carácter con que se dibuja y se guarda
     */
    public abstract char simbolo();

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * @return lo que cuesta pisarla sin ningún efecto
     */
    public int costoBase() {
        return costo;
    }

    /**
     * Lo que le cuesta al héroe, con sus efectos. Por defecto, el costo base;
     * el agua y la lava lo pasan por los efectos del héroe.
     *
     * @throws IllegalArgumentException si el héroe es null
     */
    public int costoPara(Heroe heroe) {
        ValidacionesUtiles.validarDistintoDeNull(heroe, "heroe");
        return costo;
    }

    /**
     * Lo que pasa cuando el héroe entra. Por defecto, nada; la salida gana y
     * las conexiones lo llevan a otro plano.
     *
     * @throws IllegalArgumentException si el contexto es null
     */
    public void alEntrar(ContextoDeJuego ctx) {
        ValidacionesUtiles.validarDistintoDeNull(ctx, "ctx");
    }

    /**
     * Cómo queda esta celda si se seca el agua del plano (el truco de Ctrl+F).
     * Casi todas quedan igual; el {@link Agua} la redefine y se vuelve piso.
     * Así nadie pregunta qué celda es.
     *
     * @return esta misma celda
     */
    public CeldaDeMazmorra secada() {
        return this;
    }

    /**
     * El héroe pasó por acá (o el Mapa la mostró).
     */
    public void marcarVisitada() {
        visitada = true;
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------
    public int getCosto() {
        return costo;
    }

    public boolean fueVisitada() {
        return visitada;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * Iguales si son de la misma clase, tienen lo mismo arriba y el mismo costo.
     */
    @Override
    public boolean equals(Object objeto) {
        if (!super.equals(objeto)) {
            return false;
        }
        return costo == ((CeldaDeMazmorra) objeto).costo;
    }

    @Override
    public int hashCode() {
        return 31 * super.hashCode() + costo;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[costo=" + costo + ", contenido=" + getContenido() + "]";
    }
}
