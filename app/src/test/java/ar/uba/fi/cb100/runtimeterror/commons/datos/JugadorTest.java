package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class JugadorTest {

    @Test
    void elConstructorGuardaElNombreYArrancaSinPartidasGanadas() {
        Jugador jugador = new Jugador("Mili");

        assertEquals("Mili", jugador.getNombre());
        assertEquals(0, jugador.getPartidasGanadas());
        assertEquals("Mili", jugador.toString());
    }

    @Test
    void elConstructorRechazaNombreNullOVacio() {
        assertThrows(IllegalArgumentException.class, () -> new Jugador(null));
        assertThrows(IllegalArgumentException.class, () -> new Jugador("   "));
    }

    @Test
    void sumarPartidaGanadaSumaDeAUna() {
        Jugador jugador = new Jugador("Mili");

        jugador.sumarPartidaGanada();
        jugador.sumarPartidaGanada();

        assertEquals(2, jugador.getPartidasGanadas());
    }

    @Test
    void dosJugadoresConElMismoNombreSonIguales() {
        assertEquals(new Jugador("Mili"), new Jugador("Mili"));
        assertEquals(new Jugador("Mili").hashCode(), new Jugador("Mili").hashCode());
        assertNotEquals(new Jugador("Mili"), new Jugador("Lucho"));
    }
}
