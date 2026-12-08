package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ParametrosDificultadTest {

    @Test
    void permiteDimensionesPositivasYCantidadesNulas() {
        assertDoesNotThrow(() -> new ParametrosDificultad(1, 1, 5, 5, 0, 0));
    }

    @Test
    void rechazaDimensionesNoPositivas() {
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosDificultad(0, 1, 5, 5, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosDificultad(1, 0, 5, 5, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosDificultad(1, 1, 0, 5, 1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosDificultad(1, 1, 5, -1, 1, 1));
    }

    @Test
    void rechazaCantidadesNegativas() {
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosDificultad(1, 1, 5, 5, -1, 1));
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosDificultad(1, 1, 5, 5, 1, -1));
    }
}
