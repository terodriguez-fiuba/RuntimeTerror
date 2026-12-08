package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * El tablero genérico, con una cosa de prueba (Pieza) arriba de celdas comunes.
 */
class TableroTest {

    /** Algo para poner arriba. Es una clase (no un record): dos piezas con el mismo nombre son distintas. */
    private static final class Pieza implements Celdeable {
        private final String nombre;

        Pieza(String nombre) {
            this.nombre = nombre;
        }

        @Override
        public String toString() {
            return nombre;
        }
    }

    /** Un tipo de celda propio, como harían los juegos (en la mazmorra: Piso, Pared…). */
    private static final class Baldosa extends Celda<Pieza> { }

    private Tablero<Celda<Pieza>, Pieza> tableroDe(int filas, int columnas) {
        return new Tablero<>(filas, columnas, Celda::new);
    }

    // ---------- dimensiones ----------

    @Test
    void creaUnTableroConLasDimensionesIndicadas() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(3, 5);

        assertEquals(3, tablero.getFilas());
        assertEquals(5, tablero.getColumnas());
    }

    @Test
    void rechazaDimensionesNoPositivas() {
        assertThrows(IllegalArgumentException.class, () -> new Tablero<Celda<Pieza>, Pieza>(0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Tablero<Celda<Pieza>, Pieza>(3, 0));
        assertThrows(IllegalArgumentException.class, () -> new Tablero<Celda<Pieza>, Pieza>(-1, 5));
    }

    @Test
    void detectaPosicionesDentroYFueraDelTablero() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(3, 5);

        assertTrue(tablero.estaDentro(new Posicion(1, 1)));
        assertTrue(tablero.estaDentro(new Posicion(3, 5)));
        assertFalse(tablero.estaDentro(new Posicion(4, 5)));
        assertFalse(tablero.estaDentro(new Posicion(3, 6)));
    }

    // ---------- celdas ----------

    @Test
    void conElArmadorTodasLasCeldasEmpiezanVacias() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(2, 2);

        assertTrue(tablero.celdaEn(new Posicion(1, 1)).estaVacia());
        assertTrue(tablero.celdaEn(new Posicion(2, 2)).estaVacia());
    }

    @Test
    void cadaPosicionPuedeTenerSuPropioTipoDeCelda() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(2, 2);
        Baldosa baldosa = new Baldosa();

        tablero.ponerCelda(new Posicion(1, 2), baldosa);

        assertSame(baldosa, tablero.celdaEn(new Posicion(1, 2)));
    }

    @Test
    void sinArmadorUnaCeldaQueNoSePusoAvisa() {
        Tablero<Celda<Pieza>, Pieza> tablero = new Tablero<>(2, 2);

        assertThrows(IllegalStateException.class, () -> tablero.celdaEn(new Posicion(1, 1)));
    }

    @Test
    void cambiarUnaCeldaNoSacaLoQueTeniaArriba() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(2, 2);
        Pieza pieza = new Pieza("a");
        Posicion posicion = new Posicion(2, 1);
        tablero.poner(pieza, posicion);

        tablero.ponerCelda(posicion, new Baldosa());

        assertTrue(tablero.celdaEn(posicion).contiene(pieza));
        assertEquals(posicion, tablero.posicionDe(pieza));
    }

    // ---------- lo que va arriba ----------

    @Test
    void elTableroSabeDondeEstaCadaCosa() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(3, 3);
        Pieza pieza = new Pieza("a");

        tablero.poner(pieza, new Posicion(2, 3));

        assertEquals(new Posicion(2, 3), tablero.posicionDe(pieza));
        assertEquals(List.of(pieza), tablero.contenidoEn(new Posicion(2, 3)));
        assertTrue(tablero.contiene(pieza));
    }

    @Test
    void moverLaSacaDeSuCeldaYLaPoneEnLaOtra() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(3, 3);
        Pieza pieza = new Pieza("a");
        tablero.poner(pieza, new Posicion(1, 1));

        tablero.mover(pieza, new Posicion(3, 2));

        assertTrue(tablero.contenidoEn(new Posicion(1, 1)).isEmpty());
        assertEquals(List.of(pieza), tablero.contenidoEn(new Posicion(3, 2)));
        assertEquals(new Posicion(3, 2), tablero.posicionDe(pieza));
    }

    @Test
    void quitarLaSacaDelTablero() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(3, 3);
        Pieza pieza = new Pieza("a");
        tablero.poner(pieza, new Posicion(1, 1));

        tablero.quitar(pieza);

        assertNull(tablero.posicionDe(pieza));
        assertFalse(tablero.contiene(pieza));
        assertTrue(tablero.celdaEn(new Posicion(1, 1)).estaVacia());
    }

    @Test
    void puedeHaberVariasCosasEnLaMismaCelda() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(2, 2);
        Pieza abajo = new Pieza("cofre");
        Pieza arriba = new Pieza("monstruo");

        tablero.poner(abajo, new Posicion(1, 1));
        tablero.poner(arriba, new Posicion(1, 1));

        assertEquals(List.of(abajo, arriba), tablero.contenidoEn(new Posicion(1, 1)));
    }

    @Test
    void dosCosasIgualesSonDistintasParaElTablero() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(2, 2);
        Pieza una = new Pieza("x");
        Pieza otra = new Pieza("x");

        tablero.poner(una, new Posicion(1, 1));
        tablero.poner(otra, new Posicion(2, 2));

        assertEquals(new Posicion(1, 1), tablero.posicionDe(una));
        assertEquals(new Posicion(2, 2), tablero.posicionDe(otra));
    }

    @Test
    void noSePuedePonerDosVecesLoMismo() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(2, 2);
        Pieza pieza = new Pieza("a");
        tablero.poner(pieza, new Posicion(1, 1));

        assertThrows(IllegalArgumentException.class, () -> tablero.poner(pieza, new Posicion(2, 2)));
    }

    @Test
    void moverOQuitarAlgoQueNoEstaAvisa() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(2, 2);
        Pieza pieza = new Pieza("a");

        assertThrows(IllegalArgumentException.class, () -> tablero.mover(pieza, new Posicion(1, 1)));
        assertThrows(IllegalArgumentException.class, () -> tablero.quitar(pieza));
    }

    // ---------- validaciones ----------

    @Test
    void rechazaPosicionesFueraDelTablero() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(3, 5);
        Posicion fuera = new Posicion(4, 1);

        assertThrows(IndexOutOfBoundsException.class, () -> tablero.celdaEn(fuera));
        assertThrows(IndexOutOfBoundsException.class, () -> tablero.ponerCelda(fuera, new Celda<>()));
        assertThrows(IndexOutOfBoundsException.class, () -> tablero.poner(new Pieza("a"), fuera));
    }

    @Test
    void metodosQueUsanPosicionRechazanNull() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(3, 5);

        assertThrows(IllegalArgumentException.class, () -> tablero.estaDentro(null));
        assertThrows(IllegalArgumentException.class, () -> tablero.celdaEn(null));
        assertThrows(IllegalArgumentException.class, () -> tablero.poner(new Pieza("a"), null));
        assertThrows(IllegalArgumentException.class, () -> tablero.ponerCelda(new Posicion(1, 1), null));
    }

    // ---------- igualdad ----------

    @Test
    void igualdadHashcodeYToStringIncluyenLasCeldas() {
        Tablero<Celda<Pieza>, Pieza> tablero = tableroDe(2, 2);
        Tablero<Celda<Pieza>, Pieza> igual = tableroDe(2, 2);
        tablero.ponerCelda(new Posicion(1, 2), new Baldosa());
        igual.ponerCelda(new Posicion(1, 2), new Baldosa());

        assertEquals(tablero, igual);
        assertEquals(tablero.hashCode(), igual.hashCode());
        assertNotEquals(tablero, tableroDe(1, 2));
        assertTrue(tablero.toString().contains("Baldosa"));
    }
}
