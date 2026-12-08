package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LavaTest {
    @Test
    void esTransitableYExponeElCostoBaseYElSimbolo() {
        Lava lava = new Lava(8);

        assertTrue(lava.admite(CeldeableDeMazmorra.COMUN));
        assertEquals(8, lava.costoBase());
        assertEquals('^', lava.simbolo());
        assertThrows(IllegalArgumentException.class, () -> lava.admite(null));
        assertThrows(IllegalArgumentException.class, () -> lava.costoPara(null));
    }

    @Test
    void rechazaUnCostoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Lava(-1));
    }

    @Test
    void entrarALaLavaNoProduceEfectos() {
        assertThrows(IllegalArgumentException.class, () -> new Lava(8).alEntrar(null));
    }
}
