package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.commons.datos.EstadoDePartida;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import java.util.Random;
import org.junit.jupiter.api.Test;

class PartidaDeMazmorraTest {

    private final Plano piso0 = conPisos(new Plano(3, 3, 0, 0, new Posicion(1, 1)));
    private final Plano piso1 = conPisos(new Plano(3, 3, 0, 1, new Posicion(1, 1)));
    private final Mazmorra mazmorra = new Mazmorra(
            new Plano[][]{{piso0, piso1}},
            new Ubicacion(0, 1, new Posicion(3, 3)));
    private final Ubicacion inicio = new Ubicacion(0, 0, new Posicion(1, 1));
    private final Heroe heroe = new Heroe("Mili", 100);

    private PartidaDeMazmorra nueva() {
        return PartidaDeMazmorra.nueva(heroe, Dificultad.MEDIO, mazmorra, inicio, new Mochila(), new Random(42));
    }

    @Test
    void unaPartidaNuevaEmpiezaEnCeroYEnCurso() {
        PartidaDeMazmorra partida = nueva();

        assertEquals(0, partida.pasoActual());
        assertEquals(0, partida.getCofresAbiertos());
        assertTrue(partida.estaEnCurso());
        assertTrue(partida.agenda().estaVacia());
        assertTrue(partida.bitacora().estaVacia());
        assertEquals(Dificultad.MEDIO, partida.getDificultad());
    }

    @Test
    void elHeroeEsElUnicoJugador() {
        PartidaDeMazmorra partida = nueva();

        assertSame(heroe, partida.heroe());
        assertEquals(1, partida.getJugadores().size());
    }

    @Test
    void elHeroeArrancaEnElInicioYEsaCeldaQuedaVisitada() {
        PartidaDeMazmorra partida = nueva();

        assertEquals(inicio, partida.ubicacionHeroe());
        assertSame(piso0, partida.planoActual());
        assertTrue(piso0.fueVisitada(new Posicion(1, 1)));
    }

    @Test
    void moverHeroeAOtroPlanoCambiaElPlanoActualYMarcaLaCelda() {
        PartidaDeMazmorra partida = nueva();
        Ubicacion arriba = new Ubicacion(0, 1, new Posicion(2, 2));

        partida.moverHeroeA(arriba);

        assertEquals(arriba, partida.ubicacionHeroe());
        assertSame(piso1, partida.planoActual());
        assertTrue(piso1.fueVisitada(new Posicion(2, 2)));
    }

    @Test
    void moverHeroeNoCobraEnergia() {
        PartidaDeMazmorra partida = nueva();

        partida.moverHeroeA(new Ubicacion(0, 0, new Posicion(2, 1)));

        assertEquals(100, heroe.getEnergia());
    }

    @Test
    void noSePuedeMoverAlHeroeFueraDeLaMazmorra() {
        PartidaDeMazmorra partida = nueva();

        assertThrows(IllegalArgumentException.class,
                () -> partida.moverHeroeA(new Ubicacion(5, 0, new Posicion(1, 1))));
        assertThrows(IllegalArgumentException.class,
                () -> partida.moverHeroeA(new Ubicacion(0, 0, new Posicion(9, 9))));
        assertThrows(IllegalArgumentException.class, () -> partida.moverHeroeA(null));
        assertEquals(inicio, partida.ubicacionHeroe());
    }

    @Test
    void avanzarPasoSumaUnoYDevuelveElPasoNuevo() {
        PartidaDeMazmorra partida = nueva();

        assertEquals(1, partida.avanzarPaso());
        assertEquals(2, partida.avanzarPaso());
        assertEquals(2, partida.pasoActual());
    }

    @Test
    void ganarSoloAnotaQueLlegoALaSalidaSinTerminarLaPartida() {
        PartidaDeMazmorra partida = nueva();
        assertFalse(partida.llegoALaSalida());

        partida.ganar();

        assertTrue(partida.llegoALaSalida());
        assertEquals(EstadoDePartida.EN_CURSO, partida.getEstado());
    }

    @Test
    void elPuntajeUsaCofresEnergiaYPasos() {
        PartidaDeMazmorra partida = nueva();
        partida.sumarCofreAbierto();
        partida.sumarCofreAbierto();
        partida.avanzarPaso();
        partida.avanzarPaso();
        partida.avanzarPaso();
        heroe.gastarEnergia(10);

        assertEquals(new Puntaje(2, 90, 3), partida.puntaje());
        assertEquals(2 * 100 + 90 * 2, partida.puntaje().total());
    }

    @Test
    void pasosRestantesCuentaDesdeElPasoActualHastaQueSeQuita() {
        PartidaDeMazmorra partida = nueva();
        Efecto escalador = new Efecto() {
            @Override
            public String tipo() {
                return "ESCALADOR_DE_PRUEBA";
            }
        };
        partida.agenda().programar(5, new QuitarEfecto(escalador));

        assertEquals(5, partida.pasosRestantes(escalador));
        partida.avanzarPaso();
        partida.avanzarPaso();
        assertEquals(3, partida.pasosRestantes(escalador));
    }

    @Test
    void unEfectoSinFinProgramadoNoVence() {
        PartidaDeMazmorra partida = nueva();
        Efecto escudo = new Efecto() {
            @Override
            public String tipo() {
                return "ESCUDO_DE_PRUEBA";
            }
        };

        assertNull(partida.pasosRestantes(escudo));
    }

    @Test
    void sePuedeReconstruirUnaPartidaGuardada() {
        AgendaDeMazmorra agenda = new AgendaDeMazmorra();
        Bitacora bitacora = new Bitacora();
        Mochila mochila = new Mochila();
        Random random = new Random(7);
        Ubicacion donde = new Ubicacion(0, 1, new Posicion(2, 3));

        PartidaDeMazmorra partida = new PartidaDeMazmorra(heroe, Dificultad.DIFICIL, mazmorra, donde,
                mochila, agenda, bitacora, random, 15, 4);

        assertEquals(15, partida.pasoActual());
        assertEquals(4, partida.getCofresAbiertos());
        assertEquals(donde, partida.ubicacionHeroe());
        assertSame(agenda, partida.agenda());
        assertSame(bitacora, partida.bitacora());
        assertSame(mochila, partida.mochila());
        assertSame(random, partida.random());
        assertSame(mazmorra, partida.mazmorra());
    }

    @Test
    void rechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> PartidaDeMazmorra.nueva(
                null, Dificultad.FACIL, mazmorra, inicio, new Mochila(), new Random()));
        assertThrows(IllegalArgumentException.class, () -> PartidaDeMazmorra.nueva(
                heroe, null, mazmorra, inicio, new Mochila(), new Random()));
        assertThrows(IllegalArgumentException.class, () -> PartidaDeMazmorra.nueva(
                heroe, Dificultad.FACIL, null, inicio, new Mochila(), new Random()));
        assertThrows(IllegalArgumentException.class, () -> PartidaDeMazmorra.nueva(
                heroe, Dificultad.FACIL, mazmorra, null, new Mochila(), new Random()));
        assertThrows(IllegalArgumentException.class, () -> PartidaDeMazmorra.nueva(
                heroe, Dificultad.FACIL, mazmorra, inicio, null, new Random()));
        assertThrows(IllegalArgumentException.class, () -> PartidaDeMazmorra.nueva(
                heroe, Dificultad.FACIL, mazmorra, inicio, new Mochila(), null));
        assertThrows(IllegalArgumentException.class, () -> new PartidaDeMazmorra(heroe, Dificultad.FACIL,
                mazmorra, inicio, new Mochila(), new AgendaDeMazmorra(), new Bitacora(), new Random(), -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new PartidaDeMazmorra(heroe, Dificultad.FACIL,
                mazmorra, inicio, new Mochila(), new AgendaDeMazmorra(), new Bitacora(), new Random(), 0, -1));
    }

    /** Un plano con piso en todas sus celdas: las celdas tienen que existir para marcarlas como visitadas. */
    private static Plano conPisos(Plano plano) {
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                plano.poner(new Posicion(fila, columna), new Piso(1));
            }
        }
        return plano;
    }

    @Test
    void restaurarMovimientosRechazaUnaCantidadNegativa() {
        PartidaDeMazmorra partida = nueva();

        assertThrows(IllegalArgumentException.class, () -> partida.restaurarMovimientos(-1));
    }
}
