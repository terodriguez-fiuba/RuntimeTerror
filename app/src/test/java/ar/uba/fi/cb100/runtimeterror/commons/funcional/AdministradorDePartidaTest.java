package ar.uba.fi.cb100.runtimeterror.commons.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.runtimeterror.commons.datos.EstadoDePartida;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Jugada;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Jugador;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Partida;

import java.util.List;

import org.junit.jupiter.api.Test;

class AdministradorDePartidaTest {

    /**
     * Juego de prueba: cada jugador suma 1, 2 o 3 a un total común.
     * Gana quien deja el total exacto en 10; si se pasa de 10, se pierde; con 6 jugadas sin
     * llegar, es empate.
     */
    private static final class JuegoDeSumar extends AdministradorDePartida<Jugador, Integer, Partida<Jugador>> {
        private int total;

        JuegoDeSumar(List<Jugador> jugadores) {
            super(jugadores);
            iniciarNuevaPartida();
        }

        @Override public String getNombreDelJuego() { return "Sumar"; }
        @Override protected Partida<Jugador> crearPartida(List<Jugador> jugadores) { return new Partida<>(jugadores); }
        @Override protected void prepararPartida(Partida<Jugador> partida) { total = 0; }
        @Override public boolean esJugadaValida(Integer m) { return m >= 1 && m <= 3; }
        @Override protected Jugada<Jugador> crearJugada(Jugador j, Integer m, int n) { return new Jugada<>(j, n); }
        @Override protected void aplicarJugada(Integer m, Jugador j) { total += m; }
        @Override protected Jugador buscarGanador() { return total == 10 ? getPartida().getJugadorDeTurno() : null; }
        @Override protected boolean estaPerdida() { return total > 10; }
        @Override protected boolean esEmpate() { return getPartida().getCantidadDeJugadas() == 6; }
        @Override protected String explicarJugadaInvalida(Integer m) { return "Solo se puede sumar 1, 2 o 3."; }
    }

    private final Jugador mili = new Jugador("Mili");
    private final Jugador lucho = new Jugador("Lucho");

    @Test
    void jugarRegistraLaJugadaYPasaElTurno() {
        JuegoDeSumar juego = new JuegoDeSumar(List.of(mili, lucho));

        EstadoDePartida estado = juego.jugar(2);

        assertEquals(EstadoDePartida.EN_CURSO, estado);
        assertEquals(1, juego.getPartida().getCantidadDeJugadas());
        assertEquals(mili, juego.getPartida().getUltimaJugada().getJugador());
        assertEquals(lucho, juego.getPartida().getJugadorDeTurno());
    }

    @Test
    void unaJugadaInvalidaLanzaExcepcionConElMotivoYNoCambiaNada() {
        JuegoDeSumar juego = new JuegoDeSumar(List.of(mili, lucho));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> juego.jugar(7));

        assertEquals("Solo se puede sumar 1, 2 o 3.", error.getMessage());
        assertEquals(0, juego.getPartida().getCantidadDeJugadas());
        assertEquals(mili, juego.getPartida().getJugadorDeTurno());
        assertThrows(IllegalArgumentException.class, () -> juego.jugar(null));
    }

    @Test
    void conUnSoloJugadorSiempreLeTocaAlMismoYPuedeGanar() {
        JuegoDeSumar juego = new JuegoDeSumar(List.of(mili));

        juego.jugar(3);
        juego.jugar(3);
        juego.jugar(3);
        EstadoDePartida estado = juego.jugar(1);

        assertEquals(EstadoDePartida.GANADA, estado);
        assertEquals(mili, juego.getPartida().getGanador());
        assertEquals(1, mili.getPartidasGanadas());
    }

    @Test
    void siEstaPerdidaLaPartidaTerminaPerdidaSinGanador() {
        JuegoDeSumar juego = new JuegoDeSumar(List.of(mili));

        juego.jugar(3);
        juego.jugar(3);
        juego.jugar(3);
        EstadoDePartida estado = juego.jugar(2);

        assertEquals(EstadoDePartida.PERDIDA, estado);
        assertEquals(null, juego.getPartida().getGanador());
        assertEquals(0, mili.getPartidasGanadas());
    }

    @Test
    void siEsEmpateLaPartidaTerminaEmpatada() {
        JuegoDeSumar juego = new JuegoDeSumar(List.of(mili, lucho));

        for (int i = 0; i < 6; i++) {
            juego.jugar(1);
        }

        assertEquals(EstadoDePartida.EMPATADA, juego.getPartida().getEstado());
    }

    @Test
    void conLaPartidaTerminadaNoSePuedeJugarYSePuedeEmpezarOtra() {
        JuegoDeSumar juego = new JuegoDeSumar(List.of(mili));
        juego.jugar(3);
        juego.jugar(3);
        juego.jugar(3);
        juego.jugar(1);

        assertThrows(IllegalStateException.class, () -> juego.jugar(1));

        juego.iniciarNuevaPartida();
        assertEquals(EstadoDePartida.EN_CURSO, juego.getPartida().getEstado());
        assertEquals(0, juego.getPartida().getCantidadDeJugadas());
        assertEquals(1, mili.getPartidasGanadas());   // conserva lo que ganó
    }

    @Test
    void elConstructorRechazaJugadoresNullOVacios() {
        assertThrows(IllegalArgumentException.class, () -> new JuegoDeSumar(null));
        assertThrows(IllegalArgumentException.class, () -> new JuegoDeSumar(List.of()));
    }
}
