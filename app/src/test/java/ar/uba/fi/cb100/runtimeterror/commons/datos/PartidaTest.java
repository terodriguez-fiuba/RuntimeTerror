package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class PartidaTest {

    private final Jugador mili = new Jugador("Mili");
    private final Jugador lucho = new Jugador("Lucho");

    @Test
    void arrancaEnCursoSinJugadasYLeTocaAlPrimero() {
        Partida<Jugador> partida = new Partida<>(List.of(mili, lucho));

        assertEquals(EstadoDePartida.EN_CURSO, partida.getEstado());
        assertTrue(partida.estaEnCurso());
        assertEquals(mili, partida.getJugadorDeTurno());
        assertEquals(0, partida.getCantidadDeJugadas());
        assertNull(partida.getUltimaJugada());
        assertNull(partida.getGanador());
    }

    @Test
    void aceptaUnSoloJugador() {
        Partida<Jugador> partida = new Partida<>(List.of(mili));

        partida.avanzarTurno();

        assertEquals(mili, partida.getJugadorDeTurno());
    }

    @Test
    void rechazaListaNullVaciaConNullOConRepetidos() {
        List<Jugador> conNull = new ArrayList<>();
        conNull.add(null);

        assertThrows(IllegalArgumentException.class, () -> new Partida<Jugador>(null));
        assertThrows(IllegalArgumentException.class, () -> new Partida<Jugador>(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Partida<>(conNull));
        assertThrows(IllegalArgumentException.class, () -> new Partida<>(List.of(mili, new Jugador("Mili"))));
    }

    @Test
    void avanzarTurnoVuelveAlPrimeroDespuesDelUltimo() {
        Partida<Jugador> partida = new Partida<>(List.of(mili, lucho));

        partida.avanzarTurno();
        assertEquals(lucho, partida.getJugadorDeTurno());

        partida.avanzarTurno();
        assertEquals(mili, partida.getJugadorDeTurno());
    }

    @Test
    void registrarJugadaLaAgregaAlHistorialSiEsDelJugadorDeTurno() {
        Partida<Jugador> partida = new Partida<>(List.of(mili, lucho));
        Jugada<Jugador> primera = new Jugada<>(mili, 1);

        partida.registrarJugada(primera);

        assertEquals(1, partida.getCantidadDeJugadas());
        assertEquals(primera, partida.getUltimaJugada());
        assertEquals(List.of(primera), partida.getJugadas());
        assertThrows(IllegalArgumentException.class, () -> partida.registrarJugada(new Jugada<>(lucho, 2)));
        assertThrows(IllegalArgumentException.class, () -> partida.registrarJugada(null));
    }

    @Test
    void lasListasQueDevuelveSonCopias() {
        Partida<Jugador> partida = new Partida<>(List.of(mili, lucho));

        partida.getJugadores().clear();
        partida.getJugadas().add(new Jugada<>(mili, 1));

        assertEquals(2, partida.getJugadores().size());
        assertEquals(0, partida.getCantidadDeJugadas());
    }

    @Test
    void finalizarConGanadorDejaLaPartidaGanada() {
        Partida<Jugador> partida = new Partida<>(List.of(mili, lucho));

        partida.finalizarConGanador(lucho);

        assertEquals(EstadoDePartida.GANADA, partida.getEstado());
        assertEquals(lucho, partida.getGanador());
        assertFalse(partida.estaEnCurso());
    }

    @Test
    void finalizarConGanadorRechazaAQuienNoJuega() {
        Partida<Jugador> partida = new Partida<>(List.of(mili, lucho));

        assertThrows(IllegalArgumentException.class, () -> partida.finalizarConGanador(new Jugador("Dan")));
        assertThrows(IllegalArgumentException.class, () -> partida.finalizarConGanador(null));
        assertTrue(partida.estaEnCurso());
    }

    @Test
    void finalizarPerdidaYEnEmpateNoTienenGanador() {
        Partida<Jugador> perdida = new Partida<>(List.of(mili));
        Partida<Jugador> empatada = new Partida<>(List.of(mili, lucho));

        perdida.finalizarPerdida();
        empatada.finalizarEnEmpate();

        assertEquals(EstadoDePartida.PERDIDA, perdida.getEstado());
        assertEquals(EstadoDePartida.EMPATADA, empatada.getEstado());
        assertNull(perdida.getGanador());
        assertNull(empatada.getGanador());
    }

    @Test
    void unaPartidaTerminadaNoAceptaMasCambios() {
        Partida<Jugador> partida = new Partida<>(List.of(mili, lucho));
        partida.finalizarPerdida();

        assertThrows(IllegalStateException.class, () -> partida.registrarJugada(new Jugada<>(mili, 1)));
        assertThrows(IllegalStateException.class, partida::avanzarTurno);
        assertThrows(IllegalStateException.class, () -> partida.finalizarConGanador(mili));
        assertThrows(IllegalStateException.class, partida::finalizarPerdida);
        assertThrows(IllegalStateException.class, partida::finalizarEnEmpate);
    }

    @Test
    void estaTerminadaEsFalsoSoloEnCurso() {
        assertFalse(EstadoDePartida.EN_CURSO.estaTerminada());
        assertTrue(EstadoDePartida.GANADA.estaTerminada());
        assertTrue(EstadoDePartida.PERDIDA.estaTerminada());
        assertTrue(EstadoDePartida.EMPATADA.estaTerminada());
    }

    @Test
    void laJugadaValidaJugadorYNumero() {
        Jugada<Jugador> jugada = new Jugada<>(mili, 3);

        assertEquals(mili, jugada.getJugador());
        assertEquals(3, jugada.getNumero());
        assertEquals("3. Mili", jugada.toString());
        assertThrows(IllegalArgumentException.class, () -> new Jugada<Jugador>(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Jugada<>(mili, 0));
    }
}
