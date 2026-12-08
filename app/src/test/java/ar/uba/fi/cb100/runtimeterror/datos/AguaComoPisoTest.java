package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AguaComoPisoTest {

    @Test
    void elAguaCuestaLoMismoQueElPisoConfigurado() {
        Heroe heroe = new Heroe("Manu", 100);
        heroe.agregarEfecto(new AguaComoPiso(2));

        assertEquals(2, heroe.costoEnAgua(8));
        assertEquals("ZAPATOS_DE_AGUA", heroe.getEfectos().getFirst().tipo());
    }

    @Test
    void permiteUnCostoDePisoCero() {
        assertEquals(0, new AguaComoPiso(0).costoAgua(3));
    }

    @Test
    void rechazaUnCostoDePisoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new AguaComoPiso(-1));
    }

    @Test
    void noModificaLavaParedesNiGolpes() {
        Efecto efecto = new AguaComoPiso(1);
        assertFalse(efecto.atraviesaParedes());
        assertFalse(efecto.absorbeGolpe());
    }

    @Test
    void alQuitarloSeRecuperaElCostoOriginalDelAgua() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto efecto = new AguaComoPiso(1);
        heroe.agregarEfecto(efecto);

        assertTrue(heroe.quitarEfecto(efecto));
        assertEquals(3, heroe.costoEnAgua(3));
    }

    @Test
    void quitarUnaActivacionNoQuitaOtraConElMismoCosto() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto primero = new AguaComoPiso(1);
        Efecto segundo = new AguaComoPiso(1);
        heroe.agregarEfecto(primero);
        heroe.agregarEfecto(segundo);

        heroe.quitarEfecto(segundo);

        assertEquals(1, heroe.getEfectos().size());
        assertSame(primero, heroe.getEfectos().getFirst());
        assertEquals(1, heroe.costoEnAgua(3));
    }
}
