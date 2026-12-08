package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Tablero;

import java.util.List;
import java.util.Objects;

/**
 * Un piso de un tablero de la mazmorra: una grilla de celdas, con su entrada
 * y en qué tablero y piso está.
 *
 * <p>Es un {@link Tablero} (de commons): tiene sus celdas y sabe dónde está
 * cada monstruo y cada cofre. Lo demás lo hace una pieza para cada cosa:</p>
 * <ul>
 *   <li>{@link #monstruos()}: cuáles son, dónde empezó cada uno.</li>
 *   <li>{@link #cofres()}: cuáles quedan.</li>
 *   <li>{@link #grafo()}: el grafo para los caminos de los monstruos.</li>
 * </ul>
 * <p>Si el héroe visitó una celda lo sabe cada celda.</p>
 */
public class Plano extends Tablero<CeldaDeMazmorra, CeldeableDeMazmorra> {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final int tablero;
    private final int piso;
    private final Posicion entrada;
    private final MonstruosDelPlano monstruos;
    private final CofresDelPlano cofres;
    private final GrafoDelPlano grafo;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Crea un plano sin celdas (se ponen después con {@link #poner}).
     *
     * @param tablero índice del tablero al que pertenece
     * @param piso    índice del piso dentro del tablero
     * @param entrada posición de entrada del héroe
     * @throws IllegalArgumentException si un índice es negativo
     * @throws IndexOutOfBoundsException si la entrada queda fuera de la grilla
     * @throws IllegalArgumentException si la entrada es {@code null}
     */
    public Plano(int filas, int columnas, int tablero, int piso, Posicion entrada) {
        super(filas, columnas);
        ValidacionesUtiles.validarFalso(tablero < 0, "El índice del tablero no puede ser negativo");
        ValidacionesUtiles.validarFalso(piso < 0, "El índice del piso no puede ser negativo");
        ValidacionesUtiles.validarDistintoDeNull(entrada, "entrada");
        this.entrada = entrada;
        if (!estaDentro(entrada)) {
            throw new IndexOutOfBoundsException("La entrada debe estar dentro del plano");
        }
        this.tablero = tablero;
        this.piso = piso;
        this.monstruos = new MonstruosDelPlano(this);
        this.cofres = new CofresDelPlano(this);
        this.grafo = new GrafoDelPlano(this);
    }

//LAS CELDAS ----------------------------------------------------------------------------------------------
    /**
     * @return la celda de esa posición, o {@code null} si todavía no se cargó
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    @Override
    public CeldaDeMazmorra celdaEn(Posicion posicion) {
        return tieneCelda(posicion) ? super.celdaEn(posicion) : null;
    }

    /**
     * Pone (o cambia) la celda de una posición. Lo que tenía arriba pasa a la
     * nueva, y el grafo de los monstruos se vuelve a armar.
     */
    @Override
    public void ponerCelda(Posicion posicion, CeldaDeMazmorra celda) {
        super.ponerCelda(posicion, celda);
        grafo.invalidar();
    }

    /** Lo mismo que {@link #ponerCelda}: así lo llaman la fábrica y el constructor. */
    public void poner(Posicion posicion, CeldaDeMazmorra celda) {
        ponerCelda(posicion, celda);
    }

    /** El héroe pasó por esa posición. */
    public void marcarVisitada(Posicion posicion) {
        celdaCargada(posicion).marcarVisitada();
    }

    /** El Mapa muestra todo el plano. */
    public void marcarTodoVisitado() {
        for (int fila = 1; fila <= getFilas(); fila++) {
            for (int columna = 1; columna <= getColumnas(); columna++) {
                CeldaDeMazmorra celda = celdaEn(new Posicion(fila, columna));
                if (celda != null) {
                    celda.marcarVisitada();
                }
            }
        }
    }

    public boolean fueVisitada(Posicion posicion) {
        CeldaDeMazmorra celda = celdaEn(posicion);
        return celda != null && celda.fueVisitada();
    }

    /**
     * @return la dirección completa (tablero, piso y posición) de una posición de este plano
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    public Ubicacion ubicacionDe(Posicion posicion) {
        validarPosicion(posicion);
        return new Ubicacion(tablero, piso, posicion);
    }

//LAS PIEZAS ----------------------------------------------------------------------------------------------
    public MonstruosDelPlano monstruos() {
        return monstruos;
    }

    public CofresDelPlano cofres() {
        return cofres;
    }

    public GrafoDelPlano grafo() {
        return grafo;
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------
    public Posicion getEntrada() {
        return entrada;
    }

    public int getTablero() {
        return tablero;
    }

    public int getPiso() {
        return piso;
    }

//PARA LAS PIEZAS -----------------------------------------------------------------------------------------
    /**
     * @throws IllegalArgumentException si la posición es null
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    void validarPosicion(Posicion posicion) {
        ValidacionesUtiles.validarDistintoDeNull(posicion, "posicion");
        if (!estaDentro(posicion)) {
            throw new IndexOutOfBoundsException("La posición " + posicion + " está fuera de este plano");
        }
    }

    /**
     * Lo primero que está arriba de esa celda y es de la lista (por ejemplo, el
     * monstruo de esa posición). Compara con == porque la celda tiene esos mismos
     * objetos: así no hace falta preguntar qué clase es cada cosa.
     *
     * @return el elemento, o null si no hay ninguno de la lista (o la celda no se cargó)
     */
    <E extends CeldeableDeMazmorra> E primeroDe(List<E> lista, Posicion posicion) {
        if (!tieneCelda(posicion)) {
            return null;
        }
        for (CeldeableDeMazmorra arriba : contenidoEn(posicion)) {
            for (E elemento : lista) {
                if (elemento == arriba) {
                    return elemento;
                }
            }
        }
        return null;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * Dos planos son iguales si son el mismo lugar de la mazmorra (tablero, piso,
     * tamaño y entrada): su contenido cambia durante la partida.
     */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        Plano otro = (Plano) objeto;
        return tablero == otro.tablero && piso == otro.piso
                && getFilas() == otro.getFilas() && getColumnas() == otro.getColumnas()
                && entrada.equals(otro.entrada);
    }

    @Override
    public int hashCode() {
        return Objects.hash(tablero, piso, getFilas(), getColumnas(), entrada);
    }

    @Override
    public String toString() {
        return "Plano[tablero=" + tablero + ", piso=" + piso + ", entrada=" + entrada
                + ", monstruos=" + monstruos + ", cofres=" + cofres + ", grilla=" + super.toString() + "]";
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    private CeldaDeMazmorra celdaCargada(Posicion posicion) {
        validarPosicion(posicion);
        CeldaDeMazmorra celda = celdaEn(posicion);
        ValidacionesUtiles.validarFalso(celda == null, "La celda " + posicion + " todavía no se armó");
        return celda;
    }
}
