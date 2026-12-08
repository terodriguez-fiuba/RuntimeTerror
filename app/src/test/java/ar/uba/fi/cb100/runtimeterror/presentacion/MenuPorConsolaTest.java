package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Desgaste;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeCofres;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeMonstruos;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class MenuPorConsolaTest {

    private final ByteArrayOutputStream pantalla = new ByteArrayOutputStream();

    private InputStream entrada(String texto) {
        return new ByteArrayInputStream(texto.getBytes(StandardCharsets.UTF_8));
    }

    private MenuPorConsola menu(String loQueSeEscribe) {
        return new MenuPorConsola(entrada(loQueSeEscribe), new PrintStream(pantalla, true, StandardCharsets.UTF_8));
    }

    private String loQueSeMostro() {
        return pantalla.toString(StandardCharsets.UTF_8);
    }

    private Configuracion configuracion() {
        return new Configuracion(100, new Costos(1, 3, 8), null,
                new ParametrosDificultad(1, 1, 25, 40, 12, 4),
                new ParametrosDificultad(1, 3, 15, 20, 6, 6),
                new ParametrosDificultad(3, 3, 15, 20, 3, 10),
                new ParametrosDeCofres(20, 25, 10, 10), new ParametrosDeMonstruos(3),
                Map.of(Dificultad.FACIL, Desgaste.NINGUNO, Dificultad.MEDIO, new Desgaste(10),
                        Dificultad.DIFICIL, new Desgaste(5)));
    }

    // ---------- dificultad ----------

    @Test
    void seEligeLaDificultadPorNumero() throws IOException {
        assertEquals(Dificultad.MEDIO, menu("2\n").elegirDificultad(configuracion(), Dificultad.FACIL));
        assertEquals(Dificultad.DIFICIL, menu("3\n").elegirDificultad(configuracion(), Dificultad.FACIL));
    }

    @Test
    void seEligeLaDificultadPorNombre() throws IOException {
        assertEquals(Dificultad.DIFICIL, menu("dificil\n").elegirDificultad(configuracion(), Dificultad.FACIL));
    }

    @Test
    void conEnterQuedaLaDificultadPorDefecto() throws IOException {
        assertEquals(Dificultad.FACIL, menu("\n").elegirDificultad(configuracion(), Dificultad.FACIL));
    }

    @Test
    void conLaEntradaTerminadaQuedaLaDificultadPorDefecto() throws IOException {
        assertEquals(Dificultad.FACIL, menu("").elegirDificultad(configuracion(), Dificultad.FACIL));
    }

    @Test
    void unaOpcionQueNoExisteSeVuelveAPreguntar() throws IOException {
        assertEquals(Dificultad.MEDIO, menu("7\nhola\n2\n").elegirDificultad(configuracion(), Dificultad.FACIL));
        assertTrue(loQueSeMostro().contains("\"7\" no es una opción"));
        assertTrue(loQueSeMostro().contains("\"hola\" no es una opción"));
    }

    @Test
    void elMenuMuestraElTamanioDeCadaDificultad() throws IOException {
        menu("1\n").elegirDificultad(configuracion(), Dificultad.FACIL);

        assertTrue(loQueSeMostro().contains("1) FACIL: 1 plano de 25 × 40, 12 cofres y 4 monstruos"));
        assertTrue(loQueSeMostro().contains("2) MEDIO: 3 planos de 15 × 20, 6 cofres y 6 monstruos"));
        assertTrue(loQueSeMostro().contains("3) DIFICIL: 9 planos de 15 × 20, 3 cofres y 10 monstruos"));
    }

    // ---------- nombre ----------

    @Test
    void seUsaElNombreEscrito() throws IOException {
        assertEquals("Mili", menu("Mili\n").pedirNombre("Héroe"));
    }

    @Test
    void conEnterQuedaElNombrePorDefecto() throws IOException {
        assertEquals("Héroe", menu("\n").pedirNombre("Héroe"));
    }

    // ---------- elegir (todo junto) ----------

    @Test
    void sinPartidaGuardadaNoPreguntaSiSeRetoma() throws IOException {
        Eleccion eleccion = menu("n\n3\nMili\n").elegir(configuracion(), false, List.of());

        assertEquals(Eleccion.nueva(Dificultad.DIFICIL, "Mili"), eleccion);
        assertFalse(loQueSeMostro().contains("retomarla"));
    }

    @Test
    void conPartidaGuardadaYQueSiSeRetoma() throws IOException {
        assertTrue(menu("s\n").elegir(configuracion(), true, List.of()).retomar());
    }

    @Test
    void conPartidaGuardadaYQueNoSigueConLaDificultadYElNombre() throws IOException {
        Eleccion eleccion = menu("n\nn\n2\nMili\n").elegir(configuracion(), true, List.of());

        assertEquals(Eleccion.nueva(Dificultad.MEDIO, "Mili"), eleccion);
    }

    @Test
    void muestraElRankingAntesDePreguntar() throws IOException {
        List<EntradaDeRanking> ranking = List.of(new EntradaDeRanking("Lucho", 900, Dificultad.MEDIO, "2026-11-20"));

        menu("\n\n\n").elegir(configuracion(), false, ranking);

        assertTrue(loQueSeMostro().contains("1. Lucho 900 (MEDIO, 2026-11-20)"));
    }

    @Test
    void sePuedeElegirElModoCarrera() throws IOException {
        Eleccion eleccion = menu("s\nMili\n").elegir(configuracion(), false, List.of());

        assertEquals(Eleccion.carrera("Mili"), eleccion);
    }

    // ---------- retomar ----------

    @Test
    void aceptaSiEnSusDistintasFormas() {
        assertTrue(MenuPorConsola.esRespuestaAfirmativa("s"));
        assertTrue(MenuPorConsola.esRespuestaAfirmativa("S"));
        assertTrue(MenuPorConsola.esRespuestaAfirmativa("si"));
        assertTrue(MenuPorConsola.esRespuestaAfirmativa("Sí"));
        assertTrue(MenuPorConsola.esRespuestaAfirmativa("  s  "));
    }

    @Test
    void cualquierOtraRespuestaEsQueNo() {
        assertFalse(MenuPorConsola.esRespuestaAfirmativa("n"));
        assertFalse(MenuPorConsola.esRespuestaAfirmativa("no"));
        assertFalse(MenuPorConsola.esRespuestaAfirmativa(""));
        assertFalse(MenuPorConsola.esRespuestaAfirmativa("sisi"));
    }

    // ---------- leer una línea ----------

    @Test
    void leerLineaDevuelveLaRespuestaSinElSaltoDeLinea() throws IOException {
        assertEquals("sí", MenuPorConsola.leerLinea(entrada("sí\n")));
        assertEquals("s", MenuPorConsola.leerLinea(entrada("s\r\n")));
    }

    @Test
    void leerLineaNoSeLlevaLosComandosQueVienenDespues() throws IOException {
        InputStream entrada = entrada("s\nd\nw\n");

        assertEquals("s", MenuPorConsola.leerLinea(entrada));

        // Lo que sigue queda para la vista (VistaBmp lee las teclas del mismo System.in).
        assertEquals("d\nw\n", new String(entrada.readAllBytes(), StandardCharsets.UTF_8));
    }

    @Test
    void leerLineaConLaEntradaTerminadaDevuelveVacio() throws IOException {
        assertEquals("", MenuPorConsola.leerLinea(entrada("")));
    }

    @Test
    void enLaConsolaAlTerminarSiempreSeCierra() {
        assertEquals(AlTerminar.CERRAR, menu("").alTerminar());
    }
}
