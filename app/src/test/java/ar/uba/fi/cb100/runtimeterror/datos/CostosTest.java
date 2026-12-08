package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CostosTest {

    @Test
    void permiteCostosNoNegativosIncluidoCero() {
        assertDoesNotThrow(() -> new Costos(0, 3, 8));
    }

    @Test
    void rechazaCostoNegativoEnCualquierTerreno() {
        assertThrows(IllegalArgumentException.class, () -> new Costos(-1, 3, 8));
        assertThrows(IllegalArgumentException.class, () -> new Costos(1, -1, 8));
        assertThrows(IllegalArgumentException.class, () -> new Costos(1, 3, -1));
    }
}
