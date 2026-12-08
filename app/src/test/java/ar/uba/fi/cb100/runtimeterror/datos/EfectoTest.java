package ar.uba.fi.cb100.runtimeterror.datos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EfectoTest {

    /** Verifica que un efecto básico no modifica ninguna regla del héroe. */
    @Test
    void losValoresPorDefectoNoModificanLasReglas() {
        Efecto efecto = new Efecto() {
            @Override
            public String tipo() {
                return "sin-efecto";
            }
        };

        assertEquals("sin-efecto", efecto.tipo());
        assertEquals(3, efecto.costoAgua(3));
        assertFalse(efecto.atraviesaParedes());
        assertFalse(efecto.absorbeGolpe());
    }
}
