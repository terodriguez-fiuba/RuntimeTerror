package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * La "prueba del ajedrez" del profe, con un tateti: el mismo Tablero y la misma
 * Celda de commons sirven para otro juego sin tocar nada de la mazmorra.
 *
 * <p>Este archivo no importa nada de la mazmorra: solo commons.</p>
 */
class TatetiTest {

    /** Una ficha del tateti. Cada ficha es un objeto: puede haber cinco X en el tablero. */
    private static final class Ficha implements Celdeable {
        private final char simbolo;

        Ficha(char simbolo) {
            this.simbolo = simbolo;
        }

        char simbolo() {
            return simbolo;
        }
    }

    /** La regla del tateti (una ficha por celda) es del juego, no de la celda. */
    private static boolean sePuedeJugarEn(Tablero<Celda<Ficha>, Ficha> tablero, Posicion posicion) {
        return tablero.celdaEn(posicion).estaVacia();
    }

    /** Ganó si las tres celdas de una fila tienen el mismo símbolo. */
    private static boolean filaCompleta(Tablero<Celda<Ficha>, Ficha> tablero, int fila, char simbolo) {
        for (int columna = 1; columna <= 3; columna++) {
            List<Ficha> contenido = tablero.contenidoEn(new Posicion(fila, columna));
            if (contenido.isEmpty() || contenido.get(0).simbolo() != simbolo) {
                return false;
            }
        }
        return true;
    }

    @Test
    void seJuegaUnTatetiConElMismoTablero() {
        Tablero<Celda<Ficha>, Ficha> tateti = new Tablero<>(3, 3, Celda::new);
        Ficha primeraX = new Ficha('X');

        tateti.poner(primeraX, new Posicion(1, 1));
        tateti.poner(new Ficha('O'), new Posicion(2, 2));
        tateti.poner(new Ficha('X'), new Posicion(1, 2));
        tateti.poner(new Ficha('O'), new Posicion(3, 3));
        tateti.poner(new Ficha('X'), new Posicion(1, 3));

        assertTrue(filaCompleta(tateti, 1, 'X'));
        assertFalse(filaCompleta(tateti, 2, 'O'));
        assertEquals(new Posicion(1, 1), tateti.posicionDe(primeraX));
    }

    @Test
    void laReglaDeUnaFichaPorCeldaLaPoneElJuego() {
        Tablero<Celda<Ficha>, Ficha> tateti = new Tablero<>(3, 3, Celda::new);
        tateti.poner(new Ficha('X'), new Posicion(2, 2));

        assertFalse(sePuedeJugarEn(tateti, new Posicion(2, 2)));
        assertTrue(sePuedeJugarEn(tateti, new Posicion(1, 1)));
    }
}
