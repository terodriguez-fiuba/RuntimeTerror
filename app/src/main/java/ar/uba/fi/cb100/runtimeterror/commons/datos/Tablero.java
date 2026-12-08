package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Una grilla de celdas, con posiciones que empiezan en 1.
 *
 * <p>El tablero <b>tiene</b> sus celdas, y sabe <b>dónde está</b> cada cosa que
 * se puso arriba de ellas. Las cosas no saben dónde están: se lo preguntan al
 * tablero ({@link #posicionDe}).</p>
 *
 * <p>Sirve para cualquier juego de grilla. Un tateti es un
 * {@code Tablero<Celda<Ficha>, Ficha>}; la mazmorra usa sus propios tipos de
 * celda (piso, agua, pared…) y pone monstruos y cofres arriba.</p>
 *
 * @param <C> el tipo de celda del juego
 * @param <T> lo que se pone arriba de las celdas
 */
public class Tablero<C extends Celda<T>, T extends Celdeable> {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final int filas;
    private final int columnas;
    /** La matriz almacena celdas del tipo concreto del tablero. */
    private final C[][] celdas;
    /**
     * Dónde está cada cosa, para no recorrer la grilla buscándola. Es por identidad
     * (==): dos fichas X del tateti, o dos cofres con el mismo contenido, son cosas distintas.
     */
    private final Map<T, Posicion> dondeEsta;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Crea un tablero sin celdas: cada una se pone después con {@link #ponerCelda}
     * (así lo arma la mazmorra, con una celda distinta en cada lugar).
     *
     * @param filas    cantidad de filas
     * @param columnas cantidad de columnas
     * @throws IllegalArgumentException si alguna dimensión es menor que 1
     */
    public Tablero(int filas, int columnas) {
        ValidacionesUtiles.validarFalso(filas < 1, "El tablero debe tener al menos una fila");
        ValidacionesUtiles.validarFalso(columnas < 1, "El tablero debe tener al menos una columna");
        this.filas = filas;
        this.columnas = columnas;
        // C se borra a Celda; las escrituras quedan limitadas a ponerCelda(C).
        @SuppressWarnings("unchecked")
        C[][] matriz = (C[][]) new Celda<?>[filas][columnas];
        this.celdas = matriz;
        this.dondeEsta = new IdentityHashMap<>();
    }

    /**
     * Crea un tablero con todas sus celdas iguales (así lo arma un tateti).
     *
     * @param celdaNueva crea una celda vacía cada vez que se la llama
     */
    public Tablero(int filas, int columnas, Supplier<C> celdaNueva) {
        this(filas, columnas);
        ValidacionesUtiles.validarDistintoDeNull(celdaNueva, "celdaNueva");
        for (int fila = 1; fila <= filas; fila++) {
            for (int columna = 1; columna <= columnas; columna++) {
                ponerCelda(new Posicion(fila, columna), celdaNueva.get());
            }
        }
    }

//METODOS DE LAS CELDAS -----------------------------------------------------------------------------------
    /**
     * Pone (o cambia) la celda de una posición. Si la celda anterior tenía algo
     * arriba, pasa a la nueva: cambiar el piso por una escalera no saca al
     * monstruo que estaba parado ahí.
     *
     * @throws IllegalArgumentException si la posición o la celda son null
     * @throws IndexOutOfBoundsException si la posición está fuera del tablero
     */
    public void ponerCelda(Posicion posicion, C celda) {
        validarPosicion(posicion);
        ValidacionesUtiles.validarDistintoDeNull(celda, "celda");
        C anterior = celdaSinValidar(posicion);
        if (anterior != null) {
            for (T algo : anterior.getContenido()) {
                celda.poner(algo);
            }
        }
        celdas[posicion.fila() - 1][posicion.columna() - 1] = celda;
    }

    /**
     * @return la celda de esa posición
     * @throws IndexOutOfBoundsException si la posición está fuera del tablero
     * @throws IllegalStateException si esa celda todavía no se puso
     */
    public C celdaEn(Posicion posicion) {
        return celdaArmada(posicion);
    }

    /**
     * @return true si la celda de esa posición ya se puso
     * @throws IndexOutOfBoundsException si la posición está fuera del tablero
     */
    public boolean tieneCelda(Posicion posicion) {
        validarPosicion(posicion);
        return celdaSinValidar(posicion) != null;
    }

    /**
     * @return true si la posición está dentro del tablero
     * @throws IllegalArgumentException si la posición es null
     */
    public boolean estaDentro(Posicion posicion) {
        ValidacionesUtiles.validarDistintoDeNull(posicion, "posicion");
        return posicion.fila() <= filas && posicion.columna() <= columnas;
    }

//METODOS DE LO QUE VA ARRIBA -----------------------------------------------------------------------------
    /**
     * Pone algo arriba de la celda de una posición.
     *
     * @throws IllegalArgumentException si ya está en el tablero (para cambiarlo de lugar, {@link #mover})
     */
    public void poner(T algo, Posicion posicion) {
        ValidacionesUtiles.validarDistintoDeNull(algo, "algo");
        C celda = celdaArmada(posicion);
        ValidacionesUtiles.validarFalso(dondeEsta.containsKey(algo),
                "Ya está en el tablero, en " + dondeEsta.get(algo) + ": " + algo);
        celda.poner(algo);
        dondeEsta.put(algo, posicion);
    }

    /**
     * Lo saca de su celda y lo pone en la del destino.
     *
     * @throws IllegalArgumentException si no está en el tablero
     */
    public void mover(T algo, Posicion destino) {
        C celdaDestino = celdaArmada(destino);
        Posicion origen = posicionDeQueEsta(algo);
        celdaArmada(origen).quitar(algo);
        celdaDestino.poner(algo);
        dondeEsta.put(algo, destino);
    }

    /**
     * Lo saca del tablero.
     *
     * @throws IllegalArgumentException si no está en el tablero
     */
    public void quitar(T algo) {
        Posicion posicion = posicionDeQueEsta(algo);
        celdaArmada(posicion).quitar(algo);
        dondeEsta.remove(algo);
    }

    /**
     * @return dónde está, o null si no está en el tablero
     */
    public Posicion posicionDe(T algo) {
        return dondeEsta.get(algo);
    }

    /**
     * @return true si está en el tablero
     */
    public boolean contiene(T algo) {
        return dondeEsta.containsKey(algo);
    }

    /**
     * @return una copia de lo que está arriba de la celda de esa posición
     */
    public List<T> contenidoEn(Posicion posicion) {
        return celdaArmada(posicion).getContenido();
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------
    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * Dos tableros son iguales si tienen las mismas dimensiones y celdas iguales
     * en cada posición (con lo mismo arriba).
     */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        Tablero<?, ?> otro = (Tablero<?, ?>) objeto;
        return filas == otro.filas
                && columnas == otro.columnas
                && Arrays.deepEquals(celdas, otro.celdas);
    }

    @Override
    public int hashCode() {
        return 31 * Objects.hash(filas, columnas) + Arrays.deepHashCode(celdas);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[filas=" + filas + ", columnas=" + columnas
                + ", celdas=" + Arrays.deepToString(celdas) + "]";
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    private void validarPosicion(Posicion posicion) {
        ValidacionesUtiles.validarDistintoDeNull(posicion, "posicion");
        if (!estaDentro(posicion)) {
            throw new IndexOutOfBoundsException(
                    "La posición " + posicion + " está fuera de un tablero de " + filas + "x" + columnas);
        }
    }

    /**
     * La celda de esa posición. Los métodos del tablero usan esta y no
     * {@link #celdaEn}, porque una subclase puede redefinir celdaEn (Plano
     * devuelve null si la celda no se cargó).
     */
    private C celdaArmada(Posicion posicion) {
        validarPosicion(posicion);
        C celda = celdaSinValidar(posicion);
        ValidacionesUtiles.validarEstadoFalso(celda == null, "La celda " + posicion + " todavía no se armó");
        return celda;
    }

    private C celdaSinValidar(Posicion posicion) {
        return celdas[posicion.fila() - 1][posicion.columna() - 1];
    }

    private Posicion posicionDeQueEsta(T algo) {
        ValidacionesUtiles.validarDistintoDeNull(algo, "algo");
        Posicion posicion = dondeEsta.get(algo);
        ValidacionesUtiles.validarFalso(posicion == null, "No está en el tablero: " + algo);
        return posicion;
    }
}
