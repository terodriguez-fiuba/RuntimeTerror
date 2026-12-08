package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DesgasteTest {

    @Test
    void sinDesgasteNuncaCansa() {
        for (int movimiento = 1; movimiento <= 50; movimiento++) {
            assertFalse(Desgaste.NINGUNO.cansaEn(movimiento));
        }
    }

    @Test
    void cansaEnCadaMultiplo() {
        Desgaste cadaCinco = new Desgaste(5);

        assertFalse(cadaCinco.cansaEn(4));
        assertTrue(cadaCinco.cansaEn(5));
        assertFalse(cadaCinco.cansaEn(6));
        assertTrue(cadaCinco.cansaEn(10));
    }

    @Test
    void noPuedeSerNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Desgaste(-1));
    }
}
