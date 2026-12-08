package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.datos.AtraviesaParedes;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EscaladorTest {
    @Test
    void aplicarGuardaElEjemplarSinPermitirAtravesarParedes() {
        var partida = PartidasDeContenidos.partida();
        var escalador = new Escalador(3);
        escalador.aplicar(partida);

        assertFalse(partida.heroe().atraviesaParedes());
        assertTrue(partida.agenda().estaVacia());
        assertEquals(1, partida.mochila().cantidad("ESCALADOR"));
        assertSame(escalador, partida.mochila().sacar("ESCALADOR"));
    }

    @Test
    void usarPermiteAtravesarParedesHastaElVencimiento() {
        var partida = PartidasDeContenidos.partida();
        partida.avanzarPaso();
        var escalador = new Escalador(3);
        escalador.aplicar(partida);
        escalador.usar(partida);

        assertTrue(partida.heroe().atraviesaParedes());
        assertEquals(1, partida.mochila().cantidad("ESCALADOR"));
        var efecto = assertInstanceOf(AtraviesaParedes.class, partida.heroe().getEfectos().getFirst());
        assertEquals(4, partida.agenda().pasoEnQueSeQuita(efecto));
        assertEquals(0, partida.agenda().ejecutarVencidos(3, partida));
        assertTrue(partida.heroe().atraviesaParedes());
        assertEquals(1, partida.agenda().ejecutarVencidos(4, partida));
        assertFalse(partida.heroe().atraviesaParedes());
    }

    @Test
    void dosUsosDelMismoEjemplarConservanVencimientosIndependientes() {
        var partida = PartidasDeContenidos.partida();
        var escalador = new Escalador(3);
        escalador.usar(partida);
        var primero = partida.heroe().getEfectos().getFirst();
        partida.avanzarPaso();
        escalador.usar(partida);
        var segundo = partida.heroe().getEfectos().get(1);

        assertNotSame(primero, segundo);
        assertEquals(1, partida.agenda().ejecutarVencidos(3, partida));
        assertTrue(partida.heroe().atraviesaParedes());
        assertEquals(1, partida.heroe().getEfectos().size());
        assertSame(segundo, partida.heroe().getEfectos().getFirst());
        assertEquals(1, partida.agenda().ejecutarVencidos(4, partida));
        assertFalse(partida.heroe().atraviesaParedes());
    }

    @Test
    void validaDuracionYExponeLosDatosDePersistencia() {
        assertThrows(IllegalArgumentException.class, () -> new Escalador(0));
        assertThrows(IllegalArgumentException.class, () -> new Escalador(-1));
        var escalador = new Escalador(1);
        assertEquals(1, escalador.getDuracion());
        assertEquals("ESCALADOR", escalador.tipo());
        assertEquals(escalador.tipo(), escalador.id());
    }

    @Test
    void rechazaContextoNulo() {
        var escalador = new Escalador(1);
        assertThrows(IllegalArgumentException.class, () -> escalador.aplicar(null));
        assertThrows(IllegalArgumentException.class, () -> escalador.usar(null));
    }

    @Test
    void desbordeNoAgregaEfectosNiEventos() {
        var base = PartidasDeContenidos.partida();
        var partida = new PartidaDeMazmorra(base.heroe(), base.getDificultad(), base.mazmorra(),
                base.ubicacionHeroe(), base.mochila(), base.agenda(), base.bitacora(), base.random(),
                Integer.MAX_VALUE, 0);

        assertThrows(ArithmeticException.class, () -> new Escalador(1).usar(partida));
        assertFalse(partida.heroe().atraviesaParedes());
        assertTrue(partida.heroe().getEfectos().isEmpty());
        assertTrue(partida.agenda().estaVacia());
    }
}
