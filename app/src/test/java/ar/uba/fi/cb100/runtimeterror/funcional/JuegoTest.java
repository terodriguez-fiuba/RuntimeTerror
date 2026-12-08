package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.EstadoDePartida;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Agua;
import ar.uba.fi.cb100.runtimeterror.datos.Cazador;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.Pared;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;
import ar.uba.fi.cb100.runtimeterror.datos.Salida;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.presentacion.Vista;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * El bucle del juego, sobre un pasillo de 1 × 4 armado a mano:
 *
 * <pre>
 *   # # # # # #
 *   # E . . S #
 *   # # # # # #
 * </pre>
 */
class JuegoTest {

    @TempDir
    Path carpeta;

    private Heroe heroe;
    private PartidaDeMazmorra partida;
    private VistaDePrueba vista;

    /** Una partida en el pasillo: tres pasos a la derecha llegan a la salida. */
    private PartidaDeMazmorra pasillo(Dificultad dificultad) {
        Plano plano = planoDesde("######", "#E..S#", "######");
        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}}, new Ubicacion(0, 0, new Posicion(2, 5)));
        return PartidaDeMazmorra.nueva(new Heroe("Mili", 100), dificultad, mazmorra,
                new Ubicacion(0, 0, new Posicion(2, 2)), new Mochila(), new Random(1));
    }

    private Juego armar(Comando... comandos) {
        partida = pasillo(Dificultad.FACIL);
        heroe = partida.heroe();
        vista = new VistaDePrueba(comandos);
        return new Juego(new AdministradorDePartidaDeMazmorra(partida), vista,
                repositorioDePartidas(), rutaDe("partida.json"),
                new RepositorioDeRanking(), rutaDe("ranking.json"));
    }

    private String rutaDe(String archivo) {
        return carpeta.resolve(archivo).toString();
    }

    // ---------- trucos ----------

    @Test
    void elTrucoDeEnergiaLaLlenaAlInstanteSinGastarUnPaso() {
        Juego juego = armar(derecha(), Comando.trucoDeEnergia(), Comando.salir());

        juego.jugar();

        assertEquals(100, heroe.getEnergia());   // había quedado en 99
        assertEquals(1, partida.pasoActual());   // el truco no es un paso
        assertTrue(partida.bitacora().getMensajes().contains("Truco: energía al máximo."));
    }

    @Test
    void siSeUsoUnTrucoElRankingLoAclara() {
        Juego juego = armar(Comando.trucoDeEnergia(), derecha(), derecha(), derecha());

        juego.jugar();

        EntradaDeRanking entrada = new RepositorioDeRanking().cargar(rutaDe("ranking.json")).top10().get(0);
        assertTrue(entrada.conTrucos());
        assertEquals("Mili (con trucos)", entrada.nombreParaMostrar());
    }

    @Test
    void sinTrucosElRankingNoDiceNada() {
        Juego juego = armar(derecha(), derecha(), derecha());

        juego.jugar();

        EntradaDeRanking entrada = new RepositorioDeRanking().cargar(rutaDe("ranking.json")).top10().get(0);
        assertFalse(entrada.conTrucos());
        assertEquals("Mili", entrada.nombreParaMostrar());
    }

    @Test
    void laMarcaDeTrucosSeGuardaConLaPartida() {
        Juego juego = armar(Comando.trucoDeEnergia(), Comando.guardar(), Comando.salir());

        juego.jugar();

        assertTrue(repositorioDePartidas().cargarCarrera(rutaDe("partida.json")).conTrucos());
    }

    /**
     * Un pasillo con agua y un cazador, para los trucos del plano:
     * <pre>
     *   # # # # # #
     *   # E ~ M S #
     *   # # # # # #
     * </pre>
     */
    private Juego armarConAguaYMonstruo(Comando... comandos) {
        return armarConAgua(true, comandos);
    }

    /** @param conMonstruo false cuando se retoma la partida: el catálogo del test no sabe crear monstruos */
    private Juego armarConAgua(boolean conMonstruo, Comando... comandos) {
        Plano plano = planoDesde("######", "#E~.S#", "######");
        if (conMonstruo) {
            plano.monstruos().agregar(new Cazador(), new Posicion(2, 4));
        }
        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}}, new Ubicacion(0, 0, new Posicion(2, 5)));
        partida = PartidaDeMazmorra.nueva(new Heroe("Mili", 100), Dificultad.FACIL, mazmorra,
                new Ubicacion(0, 0, new Posicion(2, 2)), new Mochila(), new Random(1));
        heroe = partida.heroe();
        vista = new VistaDePrueba(comandos);
        return new Juego(new AdministradorDePartidaDeMazmorra(partida), vista,
                repositorioDePartidas(), rutaDe("partida.json"),
                new RepositorioDeRanking(), rutaDe("ranking.json"));
    }

    @Test
    void elTrucoDeMonstruosLosSacaYAlRetomarNoVuelven() {
        Juego juego = armarConAguaYMonstruo(Comando.trucoDeMonstruos(), Comando.guardar(), Comando.salir());

        juego.jugar();

        assertTrue(partida.planoActual().monstruos().todos().isEmpty());
        assertEquals(0, partida.pasoActual());
        PartidaDeMazmorra retomada = repositorioDePartidas().cargar(rutaDe("partida.json"));
        assertTrue(retomada.planoActual().monstruos().todos().isEmpty());
    }

    @Test
    void elTrucoDeAguaLaVuelvePisoYAlRetomarSigueSiendoPiso() {
        Posicion agua = new Posicion(2, 3);
        Juego juego = armarConAgua(false, Comando.trucoDeAgua(), Comando.guardar(), Comando.salir());

        juego.jugar();

        assertEquals('.', partida.planoActual().celdaEn(agua).simbolo());
        assertEquals(0, partida.pasoActual());
        PartidaDeMazmorra retomada = repositorioDePartidas().cargar(rutaDe("partida.json"));
        assertEquals('.', retomada.planoActual().celdaEn(agua).simbolo());
    }

    @Test
    void sinElTrucoElAguaYElMonstruoSiguenAhi() {
        Juego juego = armarConAguaYMonstruo(Comando.salir());

        juego.jugar();

        assertEquals('~', partida.planoActual().celdaEn(new Posicion(2, 3)).simbolo());
        assertEquals(1, partida.planoActual().monstruos().todos().size());
    }

    // ---------- modo carrera ----------

    /** Una carrera de dos niveles: cada nivel nuevo es otro pasillo de esa dificultad. */
    private Juego armarCarrera(Comando... comandos) {
        partida = pasillo(Dificultad.FACIL);
        vista = new VistaDePrueba(comandos);
        Carrera carrera = new Carrera(List.of(Dificultad.FACIL, Dificultad.MEDIO), 0, new Puntaje(0, 0, 0));
        return new Juego(new AdministradorDePartidaDeMazmorra(partida), carrera,
                dificultad -> new AdministradorDePartidaDeMazmorra(pasillo(dificultad)), vista,
                repositorioDePartidas(), rutaDe("partida.json"), new RepositorioDeRanking(), rutaDe("ranking.json"));
    }

    @Test
    void enLaCarreraGanarUnNivelPasaAlSiguienteYAlFinalEntraUnaVezConLaSuma() {
        Juego juego = armarCarrera(derecha(), derecha(), derecha(), derecha(), derecha(), derecha());

        Puntaje total = juego.jugar();

        // Cada nivel: 0 cofres, 97 de energía, 3 pasos. La energía se recarga en el segundo.
        assertEquals(new Puntaje(0, 97 + 97, 6), total);
        assertEquals(List.of(1, 2), vista.nivelesEmpezados);
        assertEquals(List.of(1), vista.nivelesSuperados);
        List<EntradaDeRanking> top10 = new RepositorioDeRanking().cargar(rutaDe("ranking.json")).top10();
        assertEquals(1, top10.size());
        assertEquals(total.total(), top10.get(0).puntaje());
        assertEquals(Dificultad.MEDIO, top10.get(0).dificultad());   // el último nivel jugado
    }

    @Test
    void enLaCarreraSalirAMitadNoEntraAlRanking() {
        Juego juego = armarCarrera(derecha(), derecha(), derecha(), derecha(), Comando.salir());

        assertNull(juego.jugar());
        assertTrue(new RepositorioDeRanking().cargar(rutaDe("ranking.json")).top10().isEmpty());
    }

    @Test
    void seJuegaHastaGanarYElPuntajeEntraAlRanking() {
        Juego juego = armar(derecha(), derecha(), derecha());

        Puntaje puntaje = juego.jugar();

        assertEquals(EstadoDePartida.GANADA, partida.getEstado());
        assertEquals(new Puntaje(0, 97, 3), puntaje);
        List<EntradaDeRanking> top10 = new RepositorioDeRanking().cargar(rutaDe("ranking.json")).top10();
        assertEquals(1, top10.size());
        assertEquals("Mili", top10.get(0).nombre());
        assertEquals(puntaje.total(), top10.get(0).puntaje());
        assertEquals(Dificultad.FACIL, top10.get(0).dificultad());
        assertEquals(top10, vista.top10Mostrado);
        assertEquals(puntaje, vista.puntajeMostrado);
    }

    @Test
    void seMuestraLaPartidaAntesDeCadaComandoYAlFinal() {
        Juego juego = armar(derecha(), derecha(), derecha());

        juego.jugar();

        assertEquals(4, vista.vecesMostrada);   // 3 antes de cada comando + 1 al terminar
    }

    @Test
    void siPierdeTambienEntraAlRanking() {
        Juego juego = armar(derecha());
        heroe.gastarEnergia(99);

        Puntaje puntaje = juego.jugar();

        assertEquals(EstadoDePartida.PERDIDA, partida.getEstado());
        assertNotNull(puntaje);
        assertEquals(1, new RepositorioDeRanking().cargar(rutaDe("ranking.json")).top10().size());
    }

    @Test
    void unaJugadaInvalidaSeAnotaEnLaBitacoraYSeSigueJugando() {
        Juego juego = armar(Comando.mover(Direccion.ARRIBA), derecha(), derecha(), derecha());

        juego.jugar();

        assertTrue(partida.bitacora().getMensajes().get(0).contains("pared"));
        assertEquals(EstadoDePartida.GANADA, partida.getEstado());
        assertEquals(3, partida.pasoActual());   // la pared no contó
    }

    @Test
    void salirTerminaElBucleSinRankingNiPuntaje() {
        Juego juego = armar(derecha(), Comando.salir(), derecha());

        Puntaje puntaje = juego.jugar();

        assertNull(puntaje);
        assertTrue(partida.estaEnCurso());
        assertEquals(1, partida.pasoActual());
        assertFalse(Files.exists(carpeta.resolve("ranking.json")));
        assertNull(vista.puntajeMostrado);
        assertEquals(1, vista.comandos.size());   // el último comando no se leyó
    }

    @Test
    void guardarNoEsUnPasoYAvisaEnLaBitacora() {
        Juego juego = armar(Comando.guardar(), Comando.salir());

        juego.jugar();

        assertEquals(0, partida.pasoActual());
        assertEquals(1, partida.bitacora().cantidad());   // "guardada" o "no se pudo guardar"
    }

    @Test
    void alTerminarSeBorraLaPartidaGuardada() throws IOException {
        Files.writeString(Path.of(rutaDe("partida.json")), "{}");
        Juego juego = armar(derecha(), derecha(), derecha());

        juego.jugar();

        assertFalse(Files.exists(Path.of(rutaDe("partida.json"))));
    }

    @Test
    void salirNoBorraLaPartidaGuardada() throws IOException {
        Files.writeString(Path.of(rutaDe("partida.json")), "{}");
        Juego juego = armar(Comando.salir());

        juego.jugar();

        assertTrue(Files.exists(Path.of(rutaDe("partida.json"))));
    }

    @Test
    void rechazaDatosFaltantes() {
        armar();
        AdministradorDePartidaDeMazmorra administrador = new AdministradorDePartidaDeMazmorra(partida);
        RepositorioDePartidas partidas = repositorioDePartidas();
        RepositorioDeRanking ranking = new RepositorioDeRanking();

        assertThrows(IllegalArgumentException.class, () -> new Juego(null, vista, partidas, "p", ranking, "r"));
        assertThrows(IllegalArgumentException.class, () -> new Juego(administrador, null, partidas, "p", ranking, "r"));
        assertThrows(IllegalArgumentException.class, () -> new Juego(administrador, vista, null, "p", ranking, "r"));
        assertThrows(IllegalArgumentException.class, () -> new Juego(administrador, vista, partidas, null, ranking, "r"));
        assertThrows(IllegalArgumentException.class, () -> new Juego(administrador, vista, partidas, "p", null, "r"));
        assertThrows(IllegalArgumentException.class, () -> new Juego(administrador, vista, partidas, "p", ranking, null));
    }

    // ---------- ayudas ----------

    /** Estos tests solo guardan, así que alcanza con catálogos vacíos. */
    private static RepositorioDePartidas repositorioDePartidas() {
        return new RepositorioDePartidas(new Costos(1, 3, 8), azar -> new Catalogo<>(), azar -> new Catalogo<>(),
                new Catalogo<>());
    }

    private static Comando derecha() {
        return Comando.mover(Direccion.DERECHA);
    }

    /** Devuelve los comandos en orden y recuerda qué le pidieron mostrar. */
    private static class VistaDePrueba implements Vista {
        private final Deque<Comando> comandos;
        private int vecesMostrada;
        private Puntaje puntajeMostrado;
        private List<EntradaDeRanking> top10Mostrado;

        VistaDePrueba(Comando... comandos) {
            this.comandos = new ArrayDeque<>(List.of(comandos));
        }

        @Override
        public void mostrar(PartidaDeMazmorra partida) {
            vecesMostrada++;
        }

        @Override
        public Comando leerComando(PartidaDeMazmorra partida) {
            return comandos.poll();
        }

        @Override
        public void mostrarFin(Puntaje puntaje, List<EntradaDeRanking> top10) {
            puntajeMostrado = puntaje;
            top10Mostrado = top10;
        }

        private final List<Integer> nivelesEmpezados = new java.util.ArrayList<>();
        private final List<Integer> nivelesSuperados = new java.util.ArrayList<>();

        @Override
        public void empezarNivel(Carrera carrera) {
            nivelesEmpezados.add(carrera.numeroDeNivel());
        }

        @Override
        public void mostrarNivelSuperado(Carrera carrera, Puntaje delNivel) {
            nivelesSuperados.add(carrera.numeroDeNivel());
        }
    }

    private static Plano planoDesde(String... filas) {
        Plano plano = new Plano(filas.length, filas[0].length(), 0, 0, new Posicion(1, 1));
        for (int fila = 0; fila < filas.length; fila++) {
            for (int columna = 0; columna < filas[fila].length(); columna++) {
                plano.poner(new Posicion(fila + 1, columna + 1), celda(filas[fila].charAt(columna)));
            }
        }
        return plano;
    }

    private static CeldaDeMazmorra celda(char simbolo) {
        return switch (simbolo) {   // solo para armar el plano del test
            case '#' -> new Pared(1);
            case 'S' -> new Salida(1);
            case '~' -> new Agua(3);
            default -> new Piso(1);
        };
    }
}
