package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class CeldaTest {

    private static final class Pieza implements Celdeable { }

    @Test
    void empiezaVacia() {
        assertTrue(new Celda<Pieza>().estaVacia());
    }

    @Test
    void guardaLoQueSePoneEnOrden() {
        Celda<Pieza> celda = new Celda<>();
        Pieza primera = new Pieza();
        Pieza segunda = new Pieza();

        celda.poner(primera);
        celda.poner(segunda);

        assertEquals(List.of(primera, segunda), celda.getContenido());
        assertFalse(celda.estaVacia());
    }

    @Test
    void quitarSacaEseMismoObjeto() {
        Celda<Pieza> celda = new Celda<>();
        Pieza pieza = new Pieza();
        celda.poner(pieza);

        assertTrue(celda.quitar(pieza));
        assertFalse(celda.quitar(pieza));
        assertTrue(celda.estaVacia());
    }

    @Test
    void noAceptaNullNiLoMismoDosVeces() {
        Celda<Pieza> celda = new Celda<>();
        Pieza pieza = new Pieza();
        celda.poner(pieza);

        assertThrows(IllegalArgumentException.class, () -> celda.poner(null));
        assertThrows(IllegalArgumentException.class, () -> celda.poner(pieza));
    }

    @Test
    void elContenidoQueDevuelveEsUnaCopia() {
        Celda<Pieza> celda = new Celda<>();

        assertThrows(UnsupportedOperationException.class, () -> celda.getContenido().add(new Pieza()));
    }

    @Test
    void dosCeldasVaciasDeLaMismaClaseSonIguales() {
        assertEquals(new Celda<Pieza>(), new Celda<Pieza>());
        Celda<Pieza> conAlgo = new Celda<>();
        conAlgo.poner(new Pieza());
        assertNotEquals(new Celda<Pieza>(), conAlgo);
    }
}
