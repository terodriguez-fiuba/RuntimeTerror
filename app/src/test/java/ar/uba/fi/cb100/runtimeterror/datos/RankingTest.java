package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class RankingTest {

    private static EntradaDeRanking entrada(String nombre, int puntaje) {
        return new EntradaDeRanking(nombre, puntaje, Dificultad.FACIL, "2026-11-06");
    }

    @Test
    void unRankingNuevoEstaVacio() {
        Ranking ranking = new Ranking();

        assertTrue(ranking.todas().isEmpty());
        assertTrue(ranking.top10().isEmpty());
    }

    @Test
    void todasDevuelveLasEntradasOrdenadasPorPuntajeDescendente() {
        Ranking ranking = new Ranking();
        EntradaDeRanking media = entrada("Ana", 200);
        EntradaDeRanking alta = entrada("Beto", 900);
        EntradaDeRanking baja = entrada("Caro", 50);

        ranking.agregar(media);
        ranking.agregar(alta);
        ranking.agregar(baja);

        assertEquals(List.of(alta, media, baja), ranking.todas());
    }

    @Test
    void top10ConMenosDeDiezEntradasDevuelveTodas() {
        Ranking ranking = new Ranking();
        ranking.agregar(entrada("Ana", 100));
        ranking.agregar(entrada("Beto", 200));
        ranking.agregar(entrada("Caro", 300));

        assertEquals(3, ranking.top10().size());
    }

    @Test
    void top10DevuelveSoloLasDiezDeMayorPuntajeEnOrden() {
        Ranking ranking = new Ranking();
        for (int i = 1; i <= 15; i++) {
            ranking.agregar(entrada("Jugador" + i, i * 10));
        }

        List<EntradaDeRanking> top = ranking.top10();

        assertEquals(10, top.size());
        assertEquals(150, top.get(0).puntaje());
        assertEquals(60, top.get(9).puntaje());
        assertEquals(15, ranking.todas().size());
    }

    @Test
    void unaEntradaIdenticaNoSeDuplica() {
        Ranking ranking = new Ranking();
        ranking.agregar(entrada("Ana", 100));
        ranking.agregar(entrada("Ana", 100));

        assertEquals(1, ranking.todas().size());
    }

    @Test
    void laMismaPartidaConYSinTrucosEntranLasDos() {
        Ranking ranking = new Ranking();
        ranking.agregar(new EntradaDeRanking("Ana", 100, Dificultad.FACIL, "2026-11-06", true));
        ranking.agregar(new EntradaDeRanking("Ana", 100, Dificultad.FACIL, "2026-11-06", false));

        List<EntradaDeRanking> todas = ranking.todas();
        assertEquals(2, todas.size());
        assertEquals(false, todas.get(0).conTrucos());
    }

    @Test
    void modificarLaListaDevueltaNoAfectaAlRanking() {
        Ranking ranking = new Ranking();
        ranking.agregar(entrada("Ana", 100));

        ranking.todas().clear();
        ranking.top10().clear();

        assertEquals(1, ranking.todas().size());
    }

    @Test
    void rechazaAgregarEntradaNula() {
        Ranking ranking = new Ranking();

        assertThrows(IllegalArgumentException.class, () -> ranking.agregar(null));
    }
}
