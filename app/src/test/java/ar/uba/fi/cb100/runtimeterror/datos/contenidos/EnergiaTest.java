package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import static org.junit.jupiter.api.Assertions.*;

import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import org.junit.jupiter.api.Test;

class EnergiaTest {
    @Test
    void recuperaLaCantidadConfiguradaAlAbrirElContenido() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        partida.heroe().gastarEnergia(60);
        Energia energia = new Energia(23);
        Aplicable contenido = energia;

        contenido.aplicar(partida);

        assertEquals(63, partida.heroe().getEnergia());
        assertEquals(23, energia.getCantidad());
        assertEquals("ENERGIA", contenido.tipo());
    }

    @Test
    void laRecuperacionNoSuperaLaEnergiaMaxima() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        partida.heroe().gastarEnergia(10);

        new Energia(30).aplicar(partida);

        assertEquals(100, partida.heroe().getEnergia());
        assertEquals(100, partida.heroe().getEnergiaMaxima());
    }

    @Test
    void unaCantidadMaximaNoDesbordaLaEnergiaDelHeroeHerido() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        partida.heroe().gastarEnergia(40);

        new Energia(Integer.MAX_VALUE).aplicar(partida);

        assertEquals(100, partida.heroe().getEnergia());
    }

    @Test
    void recuperarConEnergiaCompletaConservaElTope() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();

        new Energia(30).aplicar(partida);

        assertEquals(100, partida.heroe().getEnergia());
    }

    @Test
    void seAplicaInmediatamenteSinAgregarUnObjetoALaMochila() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        partida.heroe().gastarEnergia(40);

        new Energia(10).aplicar(partida);

        assertEquals(70, partida.heroe().getEnergia());
        assertTrue(partida.mochila().estaVacia());
    }

    @Test
    void rechazaCantidadCero() {
        assertThrows(IllegalArgumentException.class, () -> new Energia(0));
    }

    @Test
    void rechazaCantidadNegativa() {
        assertThrows(IllegalArgumentException.class, () -> new Energia(-1));
    }

    @Test
    void rechazaContextoNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Energia(1).aplicar(null));
    }
}
