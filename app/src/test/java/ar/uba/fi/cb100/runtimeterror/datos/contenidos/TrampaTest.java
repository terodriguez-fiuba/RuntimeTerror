package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import static org.junit.jupiter.api.Assertions.*;

import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Escudo;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import java.util.List;
import org.junit.jupiter.api.Test;

class TrampaTest {
    @Test
    void restaElDanioConfiguradoAlAbrirElContenido() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        Trampa trampa = new Trampa(27);
        Aplicable contenido = trampa;

        contenido.aplicar(partida);

        assertEquals(73, partida.heroe().getEnergia());
        assertEquals(27, trampa.getDanio());
        assertEquals("TRAMPA", contenido.tipo());
    }

    @Test
    void unDanioMayorALaEnergiaDejaAlHeroeEnCero() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();

        new Trampa(140).aplicar(partida);

        assertEquals(0, partida.heroe().getEnergia());
        assertFalse(partida.heroe().estaVivo());
    }

    @Test
    void elDanioDirectoNoEsAbsorbidoNiConsumeElEscudo() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        Escudo escudo = new Escudo();
        partida.heroe().agregarEfecto(escudo);

        new Trampa(20).aplicar(partida);

        assertEquals(80, partida.heroe().getEnergia());
        assertEquals(List.of(escudo), partida.heroe().getEfectos());
        partida.heroe().recibirGolpe(30);
        assertEquals(80, partida.heroe().getEnergia());
        assertTrue(partida.heroe().getEfectos().isEmpty());
    }

    @Test
    void noAgregaUnObjetoALaMochila() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();

        new Trampa(1).aplicar(partida);

        assertTrue(partida.mochila().estaVacia());
    }

    @Test
    void rechazaDanioCero() {
        assertThrows(IllegalArgumentException.class, () -> new Trampa(0));
    }

    @Test
    void rechazaDanioNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Trampa(-1));
    }

    @Test
    void rechazaContextoNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Trampa(1).aplicar(null));
    }
}
