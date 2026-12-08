package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class BitacoraTest {

    @Test
    void unaBitacoraNuevaEstaVacia() {
        Bitacora bitacora = new Bitacora();

        assertTrue(bitacora.estaVacia());
        assertEquals(0, bitacora.cantidad());
        assertEquals(List.of(), bitacora.getMensajes());
    }

    @Test
    void guardaLosMensajesEnElOrdenEnQueSeAnotan() {
        Bitacora bitacora = new Bitacora();
        bitacora.anotar("Abriste un cofre.");
        bitacora.anotar("La salida está hacia abajo.");

        assertEquals(List.of("Abriste un cofre.", "La salida está hacia abajo."), bitacora.getMensajes());
        assertEquals(2, bitacora.cantidad());
    }

    @Test
    void getMensajesDevuelveUnaCopia() {
        Bitacora bitacora = new Bitacora();
        bitacora.anotar("a");

        bitacora.getMensajes().clear();

        assertEquals(List.of("a"), bitacora.getMensajes());
    }

    @Test
    void ultimosDevuelveLosMasNuevosEnOrden() {
        Bitacora bitacora = new Bitacora(List.of("a", "b", "c", "d"));

        assertEquals(List.of("c", "d"), bitacora.ultimos(2));
        assertEquals(List.of(), bitacora.ultimos(0));
    }

    @Test
    void ultimosConMasDeLosQueHayDevuelveTodos() {
        Bitacora bitacora = new Bitacora(List.of("a", "b"));

        assertEquals(List.of("a", "b"), bitacora.ultimos(10));
    }

    @Test
    void alReconstruirNoDependeDeLaListaOriginal() {
        List<String> guardados = new ArrayList<>(List.of("a", "b"));
        Bitacora bitacora = new Bitacora(guardados);

        guardados.add("c");

        assertEquals(List.of("a", "b"), bitacora.getMensajes());
    }

    @Test
    void rechazaMensajesInvalidos() {
        Bitacora bitacora = new Bitacora();

        assertThrows(IllegalArgumentException.class, () -> bitacora.anotar(null));
        assertThrows(IllegalArgumentException.class, () -> bitacora.anotar("   "));
        assertThrows(IllegalArgumentException.class, () -> bitacora.ultimos(-1));
        assertThrows(IllegalArgumentException.class, () -> new Bitacora(null));
        assertThrows(IllegalArgumentException.class, () -> new Bitacora(Arrays.asList("a", null)));
    }
}
