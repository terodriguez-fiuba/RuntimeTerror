package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class EventoProgramadoTest {

    /** Una acción que no hace nada, sobre un contexto cualquiera (acá, un texto). */
    private static final Programable<String> NADA = new Programable<>() {
        @Override
        public void ejecutar(String contexto) {
        }

        @Override
        public String tipo() {
            return "VACIA";
        }
    };

    private static EventoProgramado<Programable<String>> evento(int paso, int orden) {
        return new EventoProgramado<>(paso, orden, NADA);
    }

    @Test
    void elDePasoMenorVaPrimero() {
        EventoProgramado<Programable<String>> temprano = evento(3, 5);
        EventoProgramado<Programable<String>> tarde = evento(7, 0);

        assertTrue(temprano.compareTo(tarde) < 0);
        assertTrue(tarde.compareTo(temprano) > 0);
    }

    @Test
    void conElMismoPasoVaPrimeroElQueLlegoAntes() {
        EventoProgramado<Programable<String>> primero = evento(4, 1);
        EventoProgramado<Programable<String>> segundo = evento(4, 2);

        assertTrue(primero.compareTo(segundo) < 0);
        assertEquals(0, primero.compareTo(evento(4, 1)));
    }

    @Test
    void ordenarUnaListaDejaLosEventosPorPasoYDespuesPorOrden() {
        EventoProgramado<Programable<String>> a = evento(2, 3);
        EventoProgramado<Programable<String>> b = evento(1, 9);
        EventoProgramado<Programable<String>> c = evento(2, 0);
        List<EventoProgramado<Programable<String>>> eventos = new ArrayList<>(List.of(a, b, c));

        eventos.sort(null);

        assertEquals(List.of(b, c, a), eventos);
    }

    @Test
    void venceEnSuPasoYDespuesPeroNoAntes() {
        EventoProgramado<Programable<String>> evento = evento(5, 0);

        assertFalse(evento.vencioEn(4));
        assertTrue(evento.vencioEn(5));
        assertTrue(evento.vencioEn(6));
    }

    @Test
    void rechazaDatosInvalidos() {
        assertThrows(IllegalArgumentException.class, () -> evento(0, 0));
        assertThrows(IllegalArgumentException.class, () -> evento(1, -1));
        assertThrows(IllegalArgumentException.class, () -> new EventoProgramado<Programable<String>>(1, 0, null));
    }
}
