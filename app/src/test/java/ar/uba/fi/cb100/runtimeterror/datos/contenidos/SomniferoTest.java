package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Cazador;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarMonstruo;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarTodos;
import ar.uba.fi.cb100.runtimeterror.datos.Dormilon;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SomniferoTest {
    @Test
    void aplicarGuardaElEjemplarSinDormirMonstruos() {
        var partida = PartidasDeContenidos.partida();
        var cazador = new Cazador();
        partida.planoActual().monstruos().agregar(cazador, new Posicion(1, 1));
        var somnifero = new Somnifero(3);
        somnifero.aplicar(partida);

        assertFalse(cazador.estaDormido());
        assertTrue(partida.agenda().estaVacia());
        assertEquals(1, partida.mochila().cantidad("SOMNIFERO"));
        assertSame(somnifero, partida.mochila().sacar("SOMNIFERO"));
    }

    @Test
    void duermeSoloElPlanoActualYDespiertaEsePlanoAunqueElHeroeSeMueva() {
        var primero = PartidasDeContenidos.plano(0, 0);
        var segundo = PartidasDeContenidos.plano(0, 1);
        var partida = PartidasDeContenidos.partida(new Plano[][]{{primero, segundo}},
                segundo.ubicacionDe(new Posicion(5, 5)), primero.ubicacionDe(primero.getEntrada()));
        var objetivo = new Cazador();
        var ajeno = new Cazador();
        primero.monstruos().agregar(objetivo, new Posicion(1, 1));
        segundo.monstruos().agregar(ajeno, new Posicion(1, 1));
        var somnifero = new Somnifero(3);
        somnifero.aplicar(partida);
        partida.avanzarPaso();

        somnifero.usar(partida);

        assertTrue(objetivo.tieneSuenoTemporal());
        assertTrue(objetivo.estaDormido());
        assertFalse(ajeno.estaDormido());
        assertEquals(1, partida.mochila().cantidad("SOMNIFERO"));
        var evento = partida.agenda().getEventos().getFirst();
        assertEquals(4, evento.paso());
        assertSame(primero, assertInstanceOf(DespertarTodos.class, evento.accion()).plano());
        partida.moverHeroeA(segundo.ubicacionDe(segundo.getEntrada()));
        assertEquals(0, partida.agenda().ejecutarVencidos(3, partida));
        assertTrue(objetivo.estaDormido());
        assertEquals(1, partida.agenda().ejecutarVencidos(4, partida));
        assertFalse(objetivo.estaDormido());
        assertFalse(ajeno.estaDormido());
    }

    @Test
    void dosisSuperpuestasNoTerminanConElPrimerVencimiento() {
        var partida = PartidasDeContenidos.partida();
        var cazador = new Cazador();
        partida.planoActual().monstruos().agregar(cazador, new Posicion(1, 1));
        var somnifero = new Somnifero(3);
        somnifero.usar(partida);
        partida.avanzarPaso();
        somnifero.usar(partida);

        assertEquals(1, partida.agenda().ejecutarVencidos(3, partida));
        assertTrue(cazador.estaDormido());
        assertTrue(cazador.tieneSuenoTemporal());
        assertEquals(1, partida.agenda().ejecutarVencidos(4, partida));
        assertFalse(cazador.estaDormido());
        assertFalse(cazador.tieneSuenoTemporal());
    }

    @Test
    void noCancelaElSuenoNaturalDelDormilon() {
        var partida = PartidasDeContenidos.partida();
        var dormilon = new Dormilon();
        partida.planoActual().monstruos().agregar(dormilon, new Posicion(1, 1));
        new Somnifero(3).usar(partida);

        assertEquals(1, partida.agenda().ejecutarVencidos(3, partida));
        assertFalse(dormilon.tieneSuenoTemporal());
        assertTrue(dormilon.estaDormido());
    }

    @Test
    void despertarNaturalPendienteNoInterrumpeElSomnifero() {
        var partida = PartidasDeContenidos.partida();
        var dormilon = new Dormilon();
        partida.planoActual().monstruos().agregar(dormilon, new Posicion(1, 1));
        partida.agenda().programar(2, new DespertarMonstruo(dormilon));
        new Somnifero(3).usar(partida);

        assertEquals(1, partida.agenda().ejecutarVencidos(2, partida));
        assertTrue(dormilon.estaDormido());
        assertTrue(dormilon.tieneSuenoTemporal());
        assertEquals(1, partida.agenda().ejecutarVencidos(3, partida));
        assertFalse(dormilon.estaDormido());
    }

    @Test
    void validaDuracionYExponeLosDatosDePersistencia() {
        assertThrows(IllegalArgumentException.class, () -> new Somnifero(0));
        assertThrows(IllegalArgumentException.class, () -> new Somnifero(-1));
        var somnifero = new Somnifero(1);
        assertEquals(1, somnifero.getDuracion());
        assertEquals("SOMNIFERO", somnifero.tipo());
        assertEquals(somnifero.tipo(), somnifero.id());
    }

    @Test
    void rechazaContextoNulo() {
        var somnifero = new Somnifero(1);
        assertThrows(IllegalArgumentException.class, () -> somnifero.aplicar(null));
        assertThrows(IllegalArgumentException.class, () -> somnifero.usar(null));
    }

    @Test
    void desbordeNoDuermeMonstruosNiProgramaEventos() {
        var base = PartidasDeContenidos.partida();
        var cazador = new Cazador();
        base.planoActual().monstruos().agregar(cazador, new Posicion(1, 1));
        var partida = new PartidaDeMazmorra(base.heroe(), base.getDificultad(), base.mazmorra(),
                base.ubicacionHeroe(), base.mochila(), base.agenda(), base.bitacora(), base.random(),
                Integer.MAX_VALUE, 0);

        assertThrows(ArithmeticException.class, () -> new Somnifero(1).usar(partida));
        assertFalse(cazador.estaDormido());
        assertFalse(cazador.tieneSuenoTemporal());
        assertTrue(partida.agenda().estaVacia());
    }
}
