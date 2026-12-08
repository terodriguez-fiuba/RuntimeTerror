package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * La agenda genérica, sin nada de la mazmorra: el contexto que reciben las
 * acciones es una lista donde anotan lo que hicieron.
 */
class AgendaTest {

    /** Lo que reciben las acciones de este test: una lista donde anotar. */
    private final List<String> ejecutadas = new ArrayList<>();

    /** Una acción de prueba: anota su nombre. */
    private record Anotar(String nombre) implements Programable<List<String>> {
        @Override
        public void ejecutar(List<String> contexto) {
            contexto.add(nombre);
        }

        @Override
        public String tipo() {
            return "ANOTAR";
        }
    }

    private Agenda<List<String>, Programable<List<String>>> agenda() {
        return new Agenda<>();
    }

    @Test
    void unaAgendaNuevaEstaVacia() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();

        assertTrue(agenda.estaVacia());
        assertEquals(0, agenda.cantidad());
    }

    @Test
    void noEjecutaNadaAntesDeSuPaso() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();
        agenda.programar(5, new Anotar("a"));

        assertEquals(0, agenda.ejecutarVencidos(4, ejecutadas));
        assertEquals(List.of(), ejecutadas);
        assertEquals(1, agenda.cantidad());
    }

    @Test
    void ejecutaEnSuPasoYLoSacaDeLaAgenda() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();
        agenda.programar(5, new Anotar("a"));

        assertEquals(1, agenda.ejecutarVencidos(5, ejecutadas));
        assertEquals(List.of("a"), ejecutadas);
        assertTrue(agenda.estaVacia());

        agenda.ejecutarVencidos(6, ejecutadas);
        assertEquals(List.of("a"), ejecutadas);   // no se ejecuta dos veces
    }

    @Test
    void ejecutaPorPasoYEnElMismoPasoPorOrdenDeLlegada() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();
        agenda.programar(3, new Anotar("tercero"));
        agenda.programar(2, new Anotar("primero"));
        agenda.programar(2, new Anotar("segundo"));
        agenda.programar(9, new Anotar("despues"));

        agenda.ejecutarVencidos(3, ejecutadas);

        assertEquals(List.of("primero", "segundo", "tercero"), ejecutadas);
        assertEquals(1, agenda.cantidad());
    }

    @Test
    void ejecutaLosAtrasadosSiSeSaltearonPasos() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();
        agenda.programar(1, new Anotar("a"));
        agenda.programar(2, new Anotar("b"));

        agenda.ejecutarVencidos(10, ejecutadas);

        assertEquals(List.of("a", "b"), ejecutadas);
    }

    @Test
    void unaAccionQueProgramaOtraParaElMismoPasoTambienSeEjecuta() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();
        Programable<List<String>> programarOtra = new Programable<>() {
            @Override
            public void ejecutar(List<String> contexto) {
                contexto.add("programo");
                agenda.programar(4, new Anotar("encadenada"));
            }

            @Override
            public String tipo() {
                return "PROGRAMAR_OTRA";
            }
        };
        agenda.programar(4, programarOtra);

        agenda.ejecutarVencidos(4, ejecutadas);

        assertEquals(List.of("programo", "encadenada"), ejecutadas);
        assertTrue(agenda.estaVacia());
    }

    @Test
    void laAccionRecibeElContexto() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();
        List<List<String>> recibidos = new ArrayList<>();
        agenda.programar(1, new Programable<>() {
            @Override
            public void ejecutar(List<String> contexto) {
                recibidos.add(contexto);
            }

            @Override
            public String tipo() {
                return "RECORDAR";
            }
        });

        agenda.ejecutarVencidos(1, ejecutadas);

        assertSame(ejecutadas, recibidos.get(0));
    }

    @Test
    void getEventosDevuelveUnaCopiaOrdenada() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();
        EventoProgramado<Programable<List<String>>> tarde = agenda.programar(8, new Anotar("tarde"));
        EventoProgramado<Programable<List<String>>> temprano = agenda.programar(2, new Anotar("temprano"));

        List<EventoProgramado<Programable<List<String>>>> eventos = agenda.getEventos();
        eventos.clear();

        assertEquals(List.of(temprano, tarde), agenda.getEventos());
        assertEquals(2, agenda.cantidad());
    }

    @Test
    void alReconstruirSigueNumerandoDespuesDelUltimoOrden() {
        Agenda<List<String>, Programable<List<String>>> agenda =
                new Agenda<>(List.of(new EventoProgramado<>(5, 7, new Anotar("vieja"))));

        EventoProgramado<Programable<List<String>>> nuevo = agenda.programar(5, new Anotar("nueva"));
        agenda.ejecutarVencidos(5, ejecutadas);

        assertEquals(8, nuevo.orden());
        assertEquals(List.of("vieja", "nueva"), ejecutadas);
    }

    @Test
    void pasoDelPrimeroBuscaElPasoMasChicoQueCumpleLaCondicion() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();
        agenda.programar(9, new Anotar("x"));
        agenda.programar(3, new Anotar("otra"));
        agenda.programar(6, new Anotar("x"));

        assertEquals(6, agenda.pasoDelPrimero(accion -> accion.equals(new Anotar("x"))));
        assertNull(agenda.pasoDelPrimero(accion -> false));
    }

    @Test
    void rechazaDatosInvalidos() {
        Agenda<List<String>, Programable<List<String>>> agenda = agenda();

        assertThrows(IllegalArgumentException.class, () -> agenda.programar(0, new Anotar("a")));
        assertThrows(IllegalArgumentException.class, () -> agenda.programar(1, null));
        assertThrows(IllegalArgumentException.class, () -> agenda.ejecutarVencidos(1, null));
        assertThrows(IllegalArgumentException.class, () -> agenda.pasoDelPrimero(null));
        assertThrows(IllegalArgumentException.class, () -> new Agenda<List<String>, Programable<List<String>>>(null));
    }
}
