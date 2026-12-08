package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ParametrosDeMonstruosTest {

    @Test
    void aceptaUnRadioPositivo() {
        assertDoesNotThrow(() -> new ParametrosDeMonstruos(3));
    }

    @Test
    void rechazaUnRadioQueNoSeaPositivo() {
        assertThrows(IllegalArgumentException.class, () -> new ParametrosDeMonstruos(0));
        assertThrows(IllegalArgumentException.class, () -> new ParametrosDeMonstruos(-2));
    }
}
