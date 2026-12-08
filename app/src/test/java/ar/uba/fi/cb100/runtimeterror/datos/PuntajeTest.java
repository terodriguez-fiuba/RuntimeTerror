package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PuntajeTest {

    @Test
    void totalEsCofresPor100MasEnergiaPor2() {
        assertEquals(3 * 100 + 40 * 2, new Puntaje(3, 40, 57).total());
    }

    @Test
    void sinCofresNiEnergiaNiPasosDaCero() {
        assertEquals(0, new Puntaje(0, 0, 0).total());
    }

    @Test
    void losPasosNoRestan() {
        assertEquals(0, new Puntaje(0, 0, 200).total());   // los pasos no restan
    }

    @Test
    void rechazaValoresNegativos() {
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(0, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Puntaje(0, 0, -1));
    }
}
