package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EscudoTest {

    @Test
    void absorbeUnGolpeYDespuesSeConsume() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto escudo = new Escudo();
        heroe.agregarEfecto(escudo);

        heroe.recibirGolpe(30);

        assertEquals(100, heroe.getEnergia());
        assertTrue(heroe.getEfectos().isEmpty());
        assertEquals("ESCUDO", escudo.tipo());

        heroe.recibirGolpe(30);
        assertEquals(70, heroe.getEnergia());
    }

    @Test
    void cadaEscudoAbsorbeUnGolpeSinConsumirOtrosEfectos() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto agua = new AguaComoPiso(1);
        Efecto segundo = new Escudo();
        heroe.agregarEfecto(agua);
        heroe.agregarEfecto(new Escudo());
        heroe.agregarEfecto(segundo);

        heroe.recibirGolpe(30);
        assertEquals(100, heroe.getEnergia());
        assertEquals(java.util.List.of(agua, segundo), heroe.getEfectos());

        heroe.recibirGolpe(30);
        assertEquals(100, heroe.getEnergia());
        assertEquals(java.util.List.of(agua), heroe.getEfectos());

        heroe.recibirGolpe(30);
        assertEquals(70, heroe.getEnergia());
        assertEquals(1, heroe.costoEnAgua(3));
    }

    @Test
    void noModificaLosTerrenos() {
        Efecto escudo = new Escudo();

        assertEquals(3, escudo.costoAgua(3));
        assertFalse(escudo.atraviesaParedes());
    }

    @Test
    void elGastoDeEnergiaDirectoNoConsumeElEscudo() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto escudo = new Escudo();
        heroe.agregarEfecto(escudo);

        heroe.gastarEnergia(10);

        assertEquals(90, heroe.getEnergia());
        assertSame(escudo, heroe.getEfectos().getFirst());

        heroe.recibirGolpe(30);
        assertEquals(90, heroe.getEnergia());
        assertTrue(heroe.getEfectos().isEmpty());
    }
}
