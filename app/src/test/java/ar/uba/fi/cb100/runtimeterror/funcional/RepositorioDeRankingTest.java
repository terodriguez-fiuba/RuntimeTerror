package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.Ranking;

class RepositorioDeRankingTest {

    @TempDir
    Path directorioTemporal;

    private final RepositorioDeRanking repositorio = new RepositorioDeRanking();

    private String rutaDe(String nombre) {
        return directorioTemporal.resolve(nombre).toString();
    }

    @Test
    void cargarUnArchivoInexistenteDevuelveUnRankingVacio() {
        Ranking ranking = repositorio.cargar(rutaDe("no-existe.json"));

        assertTrue(ranking.todas().isEmpty());
    }

    @Test
    void guardarYCargarDevuelveLasMismasEntradasEnOrden() {
        Ranking original = new Ranking();
        original.agregar(new EntradaDeRanking("Ana", 300, Dificultad.MEDIO, "2026-11-05"));
        original.agregar(new EntradaDeRanking("Beto", 900, Dificultad.DIFICIL, "2026-11-06"));
        original.agregar(new EntradaDeRanking("Caro", 50, Dificultad.FACIL, "2026-11-04"));
        String ruta = rutaDe("ranking.json");

        repositorio.guardar(original, ruta);
        Ranking cargado = repositorio.cargar(ruta);

        assertEquals(original.todas(), cargado.todas());
    }

    @Test
    void guardarPisaElContenidoAnterior() {
        String ruta = rutaDe("ranking.json");
        Ranking primero = new Ranking();
        primero.agregar(new EntradaDeRanking("Ana", 300, Dificultad.MEDIO, "2026-11-05"));
        repositorio.guardar(primero, ruta);

        Ranking segundo = new Ranking();
        segundo.agregar(new EntradaDeRanking("Beto", 900, Dificultad.DIFICIL, "2026-11-06"));
        repositorio.guardar(segundo, ruta);

        assertEquals(segundo.todas(), repositorio.cargar(ruta).todas());
    }

    @Test
    void leeUnArchivoEscritoAMano() throws IOException {
        Path archivo = directorioTemporal.resolve("ranking.json");
        Files.writeString(archivo, """
                [
                  {"nombre": "Ana", "puntaje": 100, "dificultad": "FACIL", "fecha": "2026-11-01"},
                  {"nombre": "Beto", "puntaje": 700, "dificultad": "DIFICIL", "fecha": "2026-11-02"}
                ]
                """);

        List<EntradaDeRanking> entradas = repositorio.cargar(archivo.toString()).todas();

        assertEquals(2, entradas.size());
        assertEquals(new EntradaDeRanking("Beto", 700, Dificultad.DIFICIL, "2026-11-02"), entradas.get(0));
    }

    @Test
    void cargarUnArchivoVacioDevuelveUnRankingVacio() throws IOException {
        Path archivo = directorioTemporal.resolve("ranking.json");
        Files.writeString(archivo, "");

        assertTrue(repositorio.cargar(archivo.toString()).todas().isEmpty());
    }

    @Test
    void cargarUnArchivoCorruptoLanzaExcepcion() throws IOException {
        Path archivo = directorioTemporal.resolve("ranking.json");
        Files.writeString(archivo, "esto no es json [");

        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar(archivo.toString()));
    }

    @Test
    void guardarEnUnaCarpetaInexistenteLanzaExcepcion() {
        String ruta = directorioTemporal.resolve("no-existe").resolve("ranking.json").toString();

        assertThrows(UncheckedIOException.class, () -> repositorio.guardar(new Ranking(), ruta));
    }

    @Test
    void rechazaRutasNulasOVacias() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar(null));
        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar("  "));
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(new Ranking(), null));
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(new Ranking(), ""));
    }

    @Test
    void rechazaGuardarUnRankingNulo() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(null, rutaDe("ranking.json")));
    }
}
