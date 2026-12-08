
package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Random;

import org.junit.jupiter.api.Test;

class DespertarMonstruoTest {

    @Test
    void despiertaAlMonstruo() {
        Monstruo monstruo = new Errante(new Random(1));
        monstruo.dormir();

        ProgramableEnLaMazmorra accion = new DespertarMonstruo(monstruo);
        accion.ejecutar(null);

        assertFalse(monstruo.estaDormido());
    }

    @Test
    void despertarUnMonstruoDespiertoNoProduceErrores() {
        Monstruo monstruo = new Errante(new Random(1));

        ProgramableEnLaMazmorra accion = new DespertarMonstruo(monstruo);
        accion.ejecutar(null);

        assertFalse(monstruo.estaDormido());
    }

    @Test
    void rechazaUnMonstruoNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> new DespertarMonstruo(null));
    }

    @Test
    void identificaCorrectamenteSuTipo() {
        Monstruo monstruo = new Errante(new Random(1));
        ProgramableEnLaMazmorra accion = new DespertarMonstruo(monstruo);

        assertEquals("DESPERTAR_MONSTRUO", accion.tipo());
    }
}
