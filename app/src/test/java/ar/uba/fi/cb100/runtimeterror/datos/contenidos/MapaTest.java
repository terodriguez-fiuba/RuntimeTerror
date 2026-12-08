package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import static org.junit.jupiter.api.Assertions.*;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Puntos;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.funcional.AdministradorDePartidaDeMazmorra;
import org.junit.jupiter.api.Test;

class MapaTest {
    @Test
    void informaQueNoQuedanCofresYLaUbicacionCompletaDeLaSalida() {
        var partida = PartidasDeContenidos.partida();

        new Mapa().aplicar(partida);

        assertEquals("Mapa: quedan 0 cofres en este plano. Salida: tablero 1, piso 1, fila 5, columna 5.",
                partida.bitacora().ultimos(1).getFirst());
    }

    @Test
    void cuentaSoloLosCofresQueSiguenEnElPlanoActual() {
        Plano inicial = PartidasDeContenidos.plano(0, 0);
        Plano actual = PartidasDeContenidos.plano(0, 1);
        Plano otroTablero = PartidasDeContenidos.plano(1, 0);
        var partida = PartidasDeContenidos.partida(new Plano[][]{{inicial, actual}, {otroTablero}},
                otroTablero.ubicacionDe(new Posicion(4, 2)), actual.ubicacionDe(actual.getEntrada()));
        inicial.cofres().poner(new Posicion(1, 1), new Cofre(new Puntos()));
        otroTablero.cofres().poner(new Posicion(1, 1), new Cofre(new Puntos()));
        actual.cofres().poner(new Posicion(1, 1), new Cofre(new Puntos()));
        actual.cofres().poner(new Posicion(2, 1), new Cofre(new Puntos()));
        actual.cofres().poner(new Posicion(3, 1), new Cofre(new Puntos()));
        actual.cofres().quitar(new Posicion(3, 1));

        new Mapa().aplicar(partida);

        assertEquals("Mapa: quedan 2 cofres en este plano. Salida: tablero 2, piso 1, fila 4, columna 2.",
                partida.bitacora().ultimos(1).getFirst());
        assertEquals(2, actual.cofres().todos().size());
        assertEquals(1, inicial.cofres().todos().size());
        assertEquals(1, otroTablero.cofres().todos().size());
    }

    @Test
    void alAbrirseNoSeCuentaASiMismoComoCofrePendiente() {
        var partida = PartidasDeContenidos.partida();
        Posicion posicionMapa = new Posicion(3, 4);
        partida.planoActual().cofres().poner(posicionMapa, new Cofre(new Mapa()));
        partida.planoActual().cofres().poner(new Posicion(1, 1), new Cofre(new Puntos()));

        new AdministradorDePartidaDeMazmorra(partida).jugar(Comando.mover(Direccion.DERECHA));

        assertEquals("Mapa: queda 1 cofre en este plano. Salida: tablero 1, piso 1, fila 5, columna 5.",
                partida.bitacora().ultimos(2).getFirst());
        assertNull(partida.planoActual().cofres().en(posicionMapa));
        assertEquals(1, partida.planoActual().cofres().todos().size());
        assertEquals(1, partida.puntaje().cofresAbiertos());
    }

    @Test
    void informaCeroAlAbrirseElUltimoCofreYNoSeVuelveAAplicar() {
        var partida = PartidasDeContenidos.partida();
        partida.planoActual().cofres().poner(new Posicion(3, 4), new Cofre(new Mapa()));
        var administrador = new AdministradorDePartidaDeMazmorra(partida);

        administrador.jugar(Comando.mover(Direccion.DERECHA));
        administrador.jugar(Comando.mover(Direccion.IZQUIERDA));
        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(2, partida.bitacora().getMensajes().size());
        assertTrue(partida.bitacora().ultimos(2).getFirst().contains("quedan 0 cofres"));
        assertEquals(1, partida.puntaje().cofresAbiertos());
    }

    @Test
    void noDescuentaOtroCofreSiSeAplicaDirectamente() {
        var partida = PartidasDeContenidos.partida();
        partida.planoActual().cofres().poner(partida.ubicacionHeroe().posicion(), new Cofre(new Puntos()));

        new Mapa().aplicar(partida);

        assertTrue(partida.bitacora().ultimos(1).getFirst().contains("queda 1 cofre"));
        assertEquals(1, partida.planoActual().cofres().todos().size());
    }

    @Test
    void revelaTodasLasCeldasDelPlanoActual() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();
        Aplicable contenido = new Mapa();
        assertFalse(partida.planoActual().fueVisitada(new Posicion(1, 1)));

        contenido.aplicar(partida);

        for (int fila = 1; fila <= 5; fila++) {
            for (int columna = 1; columna <= 5; columna++) {
                assertTrue(partida.planoActual().fueVisitada(new Posicion(fila, columna)));
            }
        }
        assertEquals("MAPA", contenido.tipo());
    }

    @Test
    void revelaElPlanoDondeEstaElHeroeSinCambiarLosOtrosPlanos() {
        Plano inicial = PartidasDeContenidos.plano(0, 0);
        Plano actual = PartidasDeContenidos.plano(0, 1);
        Plano otroTablero = PartidasDeContenidos.plano(1, 0);
        PartidaDeMazmorra partida = PartidasDeContenidos.partida(
                new Plano[][]{{inicial, actual}, {otroTablero}},
                inicial.ubicacionDe(new Posicion(5, 5)),
                actual.ubicacionDe(actual.getEntrada()));
        inicial.marcarVisitada(new Posicion(1, 1));

        new Mapa().aplicar(partida);

        assertSame(actual, partida.planoActual());
        for (int fila = 1; fila <= 5; fila++) {
            for (int columna = 1; columna <= 5; columna++) {
                Posicion posicion = new Posicion(fila, columna);
                assertTrue(actual.fueVisitada(posicion));
                assertEquals(fila == 1 && columna == 1, inicial.fueVisitada(posicion));
                assertFalse(otroTablero.fueVisitada(posicion));
            }
        }
    }

    @Test
    void noAgregaUnObjetoALaMochilaNiGastaEnergia() {
        PartidaDeMazmorra partida = PartidasDeContenidos.partida();

        new Mapa().aplicar(partida);

        assertTrue(partida.mochila().estaVacia());
        assertEquals(100, partida.heroe().getEnergia());
        assertEquals(0, partida.pasoActual());
    }

    @Test
    void rechazaContextoNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Mapa().aplicar(null));
    }
}
