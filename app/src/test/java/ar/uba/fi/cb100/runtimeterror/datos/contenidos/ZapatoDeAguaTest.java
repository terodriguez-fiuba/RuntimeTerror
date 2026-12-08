package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.datos.AguaComoPiso;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZapatoDeAguaTest {
    @Test
    void aplicarGuardaElEjemplarSinActivarlo() {
        var partida = PartidasDeContenidos.partida();
        var zapato = new ZapatoDeAgua(2);

        zapato.aplicar(partida);

        assertEquals(1, partida.mochila().cantidad("ZAPATOS_DE_AGUA"));
        assertEquals(9, partida.heroe().costoEnAgua(9));
        assertTrue(partida.agenda().estaVacia());
        assertSame(zapato, partida.mochila().sacar("ZAPATOS_DE_AGUA"));
    }

    @Test
    void usarCambiaElCostoDuranteVeintePasosSinRetirarLaMochila() {
        var partida = PartidasDeContenidos.partida();
        partida.avanzarPaso();
        var zapato = new ZapatoDeAgua(2);
        zapato.aplicar(partida);

        zapato.usar(partida);

        assertEquals(1, partida.mochila().cantidad("ZAPATOS_DE_AGUA"));
        assertEquals(2, partida.heroe().costoEnAgua(9));
        var efecto = assertInstanceOf(AguaComoPiso.class, partida.heroe().getEfectos().getFirst());
        assertEquals(21, partida.agenda().pasoEnQueSeQuita(efecto));
        assertEquals(0, partida.agenda().ejecutarVencidos(20, partida));
        assertEquals(2, partida.heroe().costoEnAgua(9));
        assertEquals(1, partida.agenda().ejecutarVencidos(21, partida));
        assertEquals(9, partida.heroe().costoEnAgua(9));
    }

    @Test
    void dosUsosDelMismoObjetoVencenPorSeparado() {
        var partida = PartidasDeContenidos.partida();
        var zapato = new ZapatoDeAgua(0);
        zapato.usar(partida);
        var primero = partida.heroe().getEfectos().getFirst();
        partida.avanzarPaso();
        zapato.usar(partida);
        var segundo = partida.heroe().getEfectos().get(1);

        assertNotSame(primero, segundo);
        assertEquals(1, partida.agenda().ejecutarVencidos(20, partida));
        assertEquals(1, partida.heroe().getEfectos().size());
        assertSame(segundo, partida.heroe().getEfectos().getFirst());
        assertEquals(0, partida.heroe().costoEnAgua(9));
        assertEquals(1, partida.agenda().ejecutarVencidos(21, partida));
        assertEquals(9, partida.heroe().costoEnAgua(9));
    }

    @Test
    void validaCostoYExponeLosDatosDePersistencia() {
        assertThrows(IllegalArgumentException.class, () -> new ZapatoDeAgua(-1));
        var zapato = new ZapatoDeAgua(0);
        assertEquals(0, zapato.getCostoPiso());
        assertEquals("ZAPATOS_DE_AGUA", zapato.tipo());
        assertEquals(zapato.tipo(), zapato.id());
        assertEquals(20, ZapatoDeAgua.DURACION);
    }

    @Test
    void rechazaContextoNulo() {
        var zapato = new ZapatoDeAgua(1);
        assertThrows(IllegalArgumentException.class, () -> zapato.aplicar(null));
        assertThrows(IllegalArgumentException.class, () -> zapato.usar(null));
    }

    @Test
    void desbordeNoAgregaEfectosNiEventos() {
        var base = PartidasDeContenidos.partida();
        var partida = new PartidaDeMazmorra(base.heroe(), base.getDificultad(), base.mazmorra(),
                base.ubicacionHeroe(), base.mochila(), base.agenda(), base.bitacora(), base.random(),
                Integer.MAX_VALUE, 0);

        assertThrows(ArithmeticException.class, () -> new ZapatoDeAgua(1).usar(partida));
        assertTrue(partida.heroe().getEfectos().isEmpty());
        assertTrue(partida.agenda().estaVacia());
    }
}
