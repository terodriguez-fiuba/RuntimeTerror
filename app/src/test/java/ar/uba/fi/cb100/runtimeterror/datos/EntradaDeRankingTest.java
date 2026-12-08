package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EntradaDeRankingTest {

    private static EntradaDeRanking entrada(String nombre, int puntaje, Dificultad dificultad, String fecha) {
        return new EntradaDeRanking(nombre, puntaje, dificultad, fecha);
    }

    @Test
    void elMayorPuntajeVaPrimero() {
        EntradaDeRanking mayor = entrada("Ana", 500, Dificultad.FACIL, "2026-11-01");
        EntradaDeRanking menor = entrada("Ana", 100, Dificultad.FACIL, "2026-11-01");

        assertTrue(mayor.compareTo(menor) < 0);
        assertTrue(menor.compareTo(mayor) > 0);
    }

    @Test
    void conIgualPuntajeLaFechaMasRecienteVaPrimero() {
        EntradaDeRanking reciente = entrada("Ana", 300, Dificultad.FACIL, "2026-11-06");
        EntradaDeRanking vieja = entrada("Ana", 300, Dificultad.FACIL, "2026-10-01");

        assertTrue(reciente.compareTo(vieja) < 0);
    }

    @Test
    void conIgualPuntajeYFechaOrdenaPorNombreAlfabeticamente() {
        EntradaDeRanking ana = entrada("Ana", 300, Dificultad.FACIL, "2026-11-06");
        EntradaDeRanking beto = entrada("Beto", 300, Dificultad.FACIL, "2026-11-06");

        assertTrue(ana.compareTo(beto) < 0);
    }

    @Test
    void conIgualPuntajeFechaYNombreLaDificultadMasDificilVaPrimero() {
        EntradaDeRanking dificil = entrada("Ana", 300, Dificultad.DIFICIL, "2026-11-06");
        EntradaDeRanking facil = entrada("Ana", 300, Dificultad.FACIL, "2026-11-06");

        assertTrue(dificil.compareTo(facil) < 0);
    }

    @Test
    void siEmpatanEnTodoLaPartidaSinTrucosVaPrimero() {
        EntradaDeRanking sinTrucos = new EntradaDeRanking("Ana", 300, Dificultad.MEDIO, "2026-11-06", false);
        EntradaDeRanking conTrucos = new EntradaDeRanking("Ana", 300, Dificultad.MEDIO, "2026-11-06", true);

        assertTrue(sinTrucos.compareTo(conTrucos) < 0);
        assertTrue(conTrucos.compareTo(sinTrucos) > 0);
    }

    @Test
    void entradasIdenticasDanCero() {
        EntradaDeRanking una = entrada("Ana", 300, Dificultad.MEDIO, "2026-11-06");
        EntradaDeRanking otra = entrada("Ana", 300, Dificultad.MEDIO, "2026-11-06");

        assertEquals(0, una.compareTo(otra));
    }

    @Test
    void rechazaCompararConNull() {
        EntradaDeRanking una = entrada("Ana", 300, Dificultad.MEDIO, "2026-11-06");

        assertThrows(IllegalArgumentException.class, () -> una.compareTo(null));
    }
}
