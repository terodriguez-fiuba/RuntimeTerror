package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ParametrosDeCofresTest {

    @Test
    void aceptaValoresPositivos() {
        assertDoesNotThrow(() -> new ParametrosDeCofres(20, 25, 10, 10));
    }

    @Test
    void rechazaCualquierValorQueNoSeaPositivo() {
        assertThrows(IllegalArgumentException.class, () -> new ParametrosDeCofres(0, 25, 10, 10));
        assertThrows(IllegalArgumentException.class, () -> new ParametrosDeCofres(20, -1, 10, 10));
        assertThrows(IllegalArgumentException.class, () -> new ParametrosDeCofres(20, 25, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new ParametrosDeCofres(20, 25, 10, 0));
    }
}
