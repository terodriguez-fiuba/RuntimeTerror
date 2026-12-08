package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PisoTest {
    @Test
    void esTransitableYDevuelveSuCostoYSimbolo() {
        Piso piso = new Piso(1);

        assertTrue(piso.admite(CeldeableDeMazmorra.COMUN));
        assertEquals(1, piso.costoBase());
        assertEquals('.', piso.simbolo());
        assertThrows(IllegalArgumentException.class, () -> piso.admite(null));
        assertThrows(IllegalArgumentException.class, () -> piso.costoPara(null));
    }

    @Test
    void rechazaUnCostoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Piso(-1));
    }

    @Test
    void igualdadHashcodeYToStringRepresentanElCosto() {
        Piso piso = new Piso(1);
        Piso igual = new Piso(1);

        assertEquals(piso, igual);
        assertEquals(piso.hashCode(), igual.hashCode());
        assertTrue(piso.toString().contains("costo=1"));
    }

    @Test
    void entrarAlPisoNoProduceEfectos() {
        assertThrows(IllegalArgumentException.class, () -> new Piso(1).alEntrar(null));
    }
}
