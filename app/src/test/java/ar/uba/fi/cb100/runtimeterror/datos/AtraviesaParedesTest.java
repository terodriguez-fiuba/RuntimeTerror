package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class AtraviesaParedesTest {

    @Test
    void elHeroeAtraviesaParedesSoloMientrasTieneElEfecto() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto efecto = new AtraviesaParedes();
        assertFalse(heroe.atraviesaParedes());

        heroe.agregarEfecto(efecto);
        assertTrue(heroe.atraviesaParedes());
        assertEquals("ESCALADOR", efecto.tipo());

        heroe.quitarEfecto(efecto);
        assertFalse(heroe.atraviesaParedes());
    }

    @Test
    void noModificaLosCostosNiAbsorbeGolpes() {
        Efecto efecto = new AtraviesaParedes();

        assertEquals(3, efecto.costoAgua(3));
        assertFalse(efecto.absorbeGolpe());
    }

    @Test
    void lasActivacionesSePuedenQuitarPorSeparado() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto primero = new AtraviesaParedes();
        Efecto segundo = new AtraviesaParedes();
        heroe.agregarEfecto(primero);
        heroe.agregarEfecto(segundo);

        heroe.quitarEfecto(segundo);

        assertEquals(1, heroe.getEfectos().size());
        assertSame(primero, heroe.getEfectos().getFirst());
        assertTrue(heroe.atraviesaParedes());
    }
}
