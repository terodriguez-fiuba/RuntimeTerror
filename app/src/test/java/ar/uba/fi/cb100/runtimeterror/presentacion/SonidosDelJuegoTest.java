package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SonidosDelJuegoTest {

    @Test
    void cargaTodosLosSonidosSinErrores() {
        // Si falta un mp3 o no se puede decodificar, el constructor lanza.
        assertDoesNotThrow(() -> new SonidosDelJuego());
    }

    @Test
    void elPasoAlternaEntreLosDosSonidos() {
        SonidosDelJuego sonidos = new SonidosDelJuego();

        assertEquals("paso", sonidos.siguientePaso());
        assertEquals("paso-2", sonidos.siguientePaso());
        assertEquals("paso", sonidos.siguientePaso());
    }

    @Test
    void pararLaMusicaSinQueSueneNingunaNoFalla() {
        assertDoesNotThrow(() -> new SonidosDelJuego().pararMusica());
    }

    @Test
    void noHayMusicaParaUnaDificultadNula() {
        SonidosDelJuego sonidos = new SonidosDelJuego();

        assertThrows(IllegalArgumentException.class, () -> sonidos.musica(null));
    }
}
