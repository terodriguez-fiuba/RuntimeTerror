package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SalidaTest {
    @Test
    void esTransitableYExponeElCostoYElSimbolo() {
        Salida salida = new Salida(1);

        assertTrue(salida.admite(CeldeableDeMazmorra.COMUN));
        assertEquals(1, salida.costoBase());
        assertEquals('S', salida.simbolo());
        assertThrows(IllegalArgumentException.class, () -> salida.admite(null));
        assertThrows(IllegalArgumentException.class, () -> salida.costoPara(null));
        assertThrows(IllegalArgumentException.class, () -> salida.alEntrar(null));
    }

    @Test
    void rechazaUnCostoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Salida(-1));
    }
}
