package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EscudoTest {
    @Test
    void aplicarGuardaElEjemplarSinProtegerAlHeroe() {
        var partida = PartidasDeContenidos.partida();
        var escudo = new Escudo();
        escudo.aplicar(partida);
        partida.heroe().recibirGolpe(7);

        assertEquals(93, partida.heroe().getEnergia());
        assertTrue(partida.heroe().getEfectos().isEmpty());
        assertTrue(partida.agenda().estaVacia());
        assertEquals(1, partida.mochila().cantidad("ESCUDO"));
        assertSame(escudo, partida.mochila().sacar("ESCUDO"));
    }

    @Test
    void usarAbsorbeSoloElProximoGolpeSinVencimientoNiRetiroDeMochila() {
        var partida = PartidasDeContenidos.partida();
        var escudo = new Escudo();
        escudo.aplicar(partida);
        escudo.usar(partida);

        assertInstanceOf(ar.uba.fi.cb100.runtimeterror.datos.Escudo.class,
                partida.heroe().getEfectos().getFirst());
        assertEquals(1, partida.mochila().cantidad("ESCUDO"));
        assertTrue(partida.agenda().estaVacia());
        partida.agenda().ejecutarVencidos(1000, partida);
        partida.heroe().recibirGolpe(7);
        assertEquals(100, partida.heroe().getEnergia());
        assertTrue(partida.heroe().getEfectos().isEmpty());
        partida.heroe().recibirGolpe(7);
        assertEquals(93, partida.heroe().getEnergia());
    }

    @Test
    void dosUsosAgreganDosProteccionesIndependientes() {
        var partida = PartidasDeContenidos.partida();
        var escudo = new Escudo();
        escudo.usar(partida);
        escudo.usar(partida);

        assertNotSame(partida.heroe().getEfectos().get(0), partida.heroe().getEfectos().get(1));
        partida.heroe().recibirGolpe(7);
        assertEquals(100, partida.heroe().getEnergia());
        assertEquals(1, partida.heroe().getEfectos().size());
        partida.heroe().recibirGolpe(7);
        assertEquals(100, partida.heroe().getEnergia());
        partida.heroe().recibirGolpe(7);
        assertEquals(93, partida.heroe().getEnergia());
        assertTrue(partida.agenda().estaVacia());
    }

    @Test
    void identificaElContenidoParaLaMochilaYPersistencia() {
        var escudo = new Escudo();
        assertEquals("ESCUDO", escudo.tipo());
        assertEquals(escudo.tipo(), escudo.id());
    }

    @Test
    void rechazaContextoNulo() {
        var escudo = new Escudo();
        assertThrows(IllegalArgumentException.class, () -> escudo.aplicar(null));
        assertThrows(IllegalArgumentException.class, () -> escudo.usar(null));
    }
}
