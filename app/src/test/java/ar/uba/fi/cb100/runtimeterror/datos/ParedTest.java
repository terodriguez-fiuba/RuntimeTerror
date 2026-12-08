package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ParedTest {
    @Test
    void noEsTransitableParaMonstruosYExponeElCostoYSimbolo() {
        Pared pared = new Pared(1);

        assertFalse(pared.admite(CeldeableDeMazmorra.COMUN));
        assertEquals(1, pared.costoBase());
        assertEquals('#', pared.simbolo());
        assertThrows(IllegalArgumentException.class, () -> pared.admite(null));
        assertThrows(IllegalArgumentException.class, () -> pared.costoPara(null));
    }

    @Test
    void rechazaUnCostoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Pared(-1));
    }

    @Test
    void entrarALaParedNoProduceEfectos() {
        assertThrows(IllegalArgumentException.class, () -> new Pared(1).alEntrar(null));
    }
}
