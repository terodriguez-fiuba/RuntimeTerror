package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

class JugadaTest {

    @Test
    void dosJugadasDelMismoJugadorYNumeroSonIguales() {
        Jugador mili = new Jugador("Mili");

        assertEquals(new Jugada<>(mili, 3), new Jugada<>(mili, 3));
        assertEquals(new Jugada<>(mili, 3).hashCode(), new Jugada<>(mili, 3).hashCode());
    }

    @Test
    void cambiarElNumeroOElJugadorLasHaceDistintas() {
        Jugador mili = new Jugador("Mili");

        assertNotEquals(new Jugada<>(mili, 3), new Jugada<>(mili, 4));
        assertNotEquals(new Jugada<>(mili, 3), new Jugada<>(new Jugador("Lucho"), 3));
        assertNotEquals(new Jugada<>(mili, 3), null);
    }

    @Test
    void toStringMuestraNumeroYJugador() {
        assertEquals("3. Mili", new Jugada<>(new Jugador("Mili"), 3).toString());
    }
}
