package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Dormilon;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.Errante;
import ar.uba.fi.cb100.runtimeterror.datos.Escudo;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.Pared;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Pasillo;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;
import ar.uba.fi.cb100.runtimeterror.datos.Puntos;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;

class VistaBmpTest {

    private static final int FILAS = 3;
    private static final int COLUMNAS = 5;
    private static final int TAM_CELDA = 16;
    private static final Posicion POSICION_HEROE = new Posicion(2, 2);
    private static final Color COLOR_PARED = new Color(67, 62, 86);
    private static final Color COLOR_PISO = new Color(43, 35, 33);
    private static final Color COLOR_PASILLO_CERRADO = new Color(62, 72, 98);
    private static final Color COLOR_HEROE = new Color(220, 230, 245);
    private static final Color COLOR_RECTANGULO_ENERGIA = new Color(88, 196, 88);

    @TempDir
    Path directorioTemporal;

    private final InputStream entradaOriginal = System.in;
    private final PrintStream salidaOriginal = System.out;
    private ByteArrayOutputStream consola;

    @BeforeEach
    void capturarLaConsola() {
        consola = new ByteArrayOutputStream();
        System.setOut(new PrintStream(consola, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restaurarLaConsola() {
        System.setIn(entradaOriginal);
        System.setOut(salidaOriginal);
    }

    private String textoDeConsola() {
        return consola.toString(StandardCharsets.UTF_8);
    }

    /** Sin sprites: todo con colores planos, así los tests de colores no dependen de los PNG. */
    private VistaBmp vista(int tamCelda) {
        return new VistaBmp(tamCelda, directorioTemporal.toString());
    }

    private VistaBmp vistaConSprites() {
        return new VistaBmp(TAM_CELDA, directorioTemporal.toString(), Sprites.PNG_16);
    }

    private BufferedImage pasoCero() throws IOException {
        return ImageIO.read(directorioTemporal.resolve("paso-0000.bmp").toFile());
    }

    /**
     * Verifica que cada píxel opaco del sprite (png_16) quedó igual en la celda de esa posición.
     * Los píxeles transparentes no se miran: ahí se ve lo que había abajo.
     */
    private void assertSeDibujoElSprite(BufferedImage bmp, String archivo, Posicion posicion) {
        BufferedImage sprite = Sprites.leer(Sprites.PNG_16, archivo);
        assertNotNull(sprite, archivo);
        int inicioX = (posicion.columna() - 1) * TAM_CELDA;
        int inicioY = (posicion.fila() - 1) * TAM_CELDA;
        int opacos = 0;
        for (int y = 0; y < sprite.getHeight(); y++) {
            for (int x = 0; x < sprite.getWidth(); x++) {
                int pixel = sprite.getRGB(x, y);
                if ((pixel >>> 24) == 0xFF) {
                    assertEquals(pixel, bmp.getRGB(inicioX + x, inicioY + y), archivo + " en (" + x + ", " + y + ")");
                    opacos++;
                }
            }
        }
        assertTrue(opacos > 0, archivo + " no tiene ningún píxel opaco");
    }

    /**
     * Crea la vista después de cargar el teclado: el Scanner se arma en el constructor.
     */
    private VistaBmp vistaConTeclado(String lineas) {
        System.setIn(new ByteArrayInputStream(lineas.getBytes(StandardCharsets.UTF_8)));
        return vista(TAM_CELDA);
    }

    private PartidaDeMazmorra partidaNueva() {
        return partidaNueva(COLUMNAS);
    }

    private PartidaDeMazmorra partidaNueva(int columnas) {
        Plano plano = new Plano(FILAS, columnas, 0, 0, new Posicion(1, 1));
        for (int fila = 1; fila <= FILAS; fila++) {
            for (int columna = 1; columna <= columnas; columna++) {
                plano.poner(new Posicion(fila, columna), new Piso(1));
            }
        }
        plano.poner(new Posicion(1, 1), new Pared(1));
        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}},
                new Ubicacion(0, 0, new Posicion(FILAS, columnas)));
        Ubicacion inicio = new Ubicacion(0, 0, POSICION_HEROE);
        return PartidaDeMazmorra.nueva(new Heroe("Dan", 100), Dificultad.FACIL, mazmorra, inicio,
                new Mochila(), new Random(42));
    }

    private long cantidadDeArchivos() throws IOException {
        try (Stream<Path> archivos = Files.list(directorioTemporal)) {
            return archivos.count();
        }
    }

    // ----- constructor -----

    @Test
    void noSePuedeCrearConUnTamanioDeCeldaQueNoSeaPositivo() {
        assertThrows(IllegalArgumentException.class, () -> new VistaBmp(0, "salida/"));
        assertThrows(IllegalArgumentException.class, () -> new VistaBmp(-1, "salida/"));
    }

    @Test
    void noSePuedeCrearSinCarpeta() {
        assertThrows(IllegalArgumentException.class, () -> new VistaBmp(TAM_CELDA, null));
        assertThrows(IllegalArgumentException.class, () -> new VistaBmp(TAM_CELDA, "   "));
    }

    @Test
    void laCarpetaDeSpritesNoPuedeEstarVacia() {
        assertThrows(IllegalArgumentException.class, () -> new VistaBmp(TAM_CELDA, "salida/", "  "));
    }

    @Test
    void noAceptaUnaPartidaNiUnPuntajeNulos() {
        VistaBmp vista = new VistaBmp(TAM_CELDA, directorioTemporal.toString());

        assertThrows(IllegalArgumentException.class, () -> vista.mostrar(null));
        assertThrows(IllegalArgumentException.class, () -> vista.leerComando(null));
        assertThrows(IllegalArgumentException.class, () -> vista.mostrarFin(null, List.of()));
    }

    // ----- sprites -----

    @Test
    void conSpritesCadaCeldaSeDibujaConSuSprite() throws IOException {
        vistaConSprites().mostrar(partidaNueva());

        BufferedImage imagen = pasoCero();
        assertSeDibujoElSprite(imagen, "pared.png", new Posicion(1, 1));
        assertSeDibujoElSprite(imagen, "piso.png", new Posicion(1, 2));
    }

    @Test
    void conSpritesElHeroeSeDibujaConSuSprite() throws IOException {
        vistaConSprites().mostrar(partidaNueva());

        assertSeDibujoElSprite(pasoCero(), "heroe.png", POSICION_HEROE);
    }

    @Test
    void conSpritesElCofreSeDibujaConSuSprite() throws IOException {
        PartidaDeMazmorra partida = partidaNueva();
        Posicion posicionCofre = new Posicion(1, 4);
        partida.planoActual().cofres().poner(posicionCofre, new Cofre(new Puntos()));

        vistaConSprites().mostrar(partida);

        assertSeDibujoElSprite(pasoCero(), "cofre.png", posicionCofre);
    }

    @Test
    void conSpritesCadaMonstruoSeDibujaConElSpriteDeSuTipo() throws IOException {
        PartidaDeMazmorra partida = partidaNueva();
        Posicion posicionMonstruo = new Posicion(3, 4);
        partida.planoActual().monstruos().agregar(new Errante(new Random(1)), posicionMonstruo);

        vistaConSprites().mostrar(partida);

        assertSeDibujoElSprite(pasoCero(), "errante.png", posicionMonstruo);
    }

    @Test
    void unMonstruoDormidoLlevaLaMarcaEncima() throws IOException {
        PartidaDeMazmorra partida = partidaNueva();
        Posicion posicionMonstruo = new Posicion(3, 4);
        partida.planoActual().monstruos().agregar(new Dormilon(), posicionMonstruo);   // el Dormilón nace dormido

        vistaConSprites().mostrar(partida);

        assertSeDibujoElSprite(pasoCero(), "dormido.png", posicionMonstruo);
    }

    @Test
    void conElEscudoActivoElHeroeLlevaElAura() throws IOException {
        PartidaDeMazmorra partida = partidaNueva();
        partida.heroe().agregarEfecto(new Escudo());

        vistaConSprites().mostrar(partida);

        BufferedImage imagen = pasoCero();
        assertSeDibujoElSprite(imagen, "escudo_activo.png", POSICION_HEROE);
        assertSeDibujoElSprite(imagen, "heroe.png", POSICION_HEROE);   // el aura no tapa al héroe
    }

    @Test
    void siNoEstanLosSpritesSeUsanLosColoresPlanos() throws IOException {
        new VistaBmp(TAM_CELDA, directorioTemporal.toString(), "/imagenes/no-existe/").mostrar(partidaNueva());

        BufferedImage imagen = pasoCero();
        assertEquals(COLOR_PARED.getRGB(), imagen.getRGB(0, 0));
        int centroX = (POSICION_HEROE.columna() - 1) * TAM_CELDA + TAM_CELDA / 2;
        int centroY = (POSICION_HEROE.fila() - 1) * TAM_CELDA + TAM_CELDA / 2;
        assertEquals(COLOR_HEROE.getRGB(), imagen.getRGB(centroX, centroY));
    }

    // ----- mostrar -----

    @Test
    void mostrarUnaPartidaNuevaEscribeElPasoCero() {
        vista(TAM_CELDA).mostrar(partidaNueva());

        assertTrue(Files.exists(directorioTemporal.resolve("paso-0000.bmp")));
    }

    @Test
    void elBmpMideElPlanoMasUnaFilaParaLaEnergia() throws IOException {
        vista(TAM_CELDA).mostrar(partidaNueva());

        BufferedImage imagen = ImageIO.read(directorioTemporal.resolve("paso-0000.bmp").toFile());
        assertEquals(COLUMNAS * TAM_CELDA, imagen.getWidth());
        assertEquals((FILAS + 1) * TAM_CELDA, imagen.getHeight());
    }

    @Test
    void elTamanioDelBmpDependeDelTamanioDeCelda() throws IOException {
        int otroTamanio = 10;

        vista(otroTamanio).mostrar(partidaNueva());

        BufferedImage imagen = ImageIO.read(directorioTemporal.resolve("paso-0000.bmp").toFile());
        assertEquals(COLUMNAS * otroTamanio, imagen.getWidth());
        assertEquals((FILAS + 1) * otroTamanio, imagen.getHeight());
    }

    @Test
    void cadaCeldaSePintaEnSuLugarConSuColor() throws IOException {
        vista(TAM_CELDA).mostrar(partidaNueva());

        BufferedImage imagen = ImageIO.read(directorioTemporal.resolve("paso-0000.bmp").toFile());
        // La pared está en la posición (1, 1): es la esquina de arriba a la izquierda.
        assertEquals(COLOR_PARED.getRGB(), imagen.getRGB(0, 0));
        // La posición (1, 2) es piso: empieza una celda a la derecha.
        assertEquals(COLOR_PISO.getRGB(), imagen.getRGB(TAM_CELDA, 0));
    }

    @Test
    void elPasilloCerradoSePintaConSuColor() throws IOException {
        PartidaDeMazmorra partida = partidaNueva();
        Posicion posicionPasillo = new Posicion(1, 3);
        Conexion conexion = new Conexion(new Ubicacion(0, 0, posicionPasillo), new Ubicacion(0, 0, new Posicion(2, 3)));
        partida.planoActual().poner(posicionPasillo, new Pasillo(1, conexion, false));

        vista(TAM_CELDA).mostrar(partida);

        BufferedImage imagen = ImageIO.read(directorioTemporal.resolve("paso-0000.bmp").toFile());
        // La posición (1, 3) empieza dos celdas a la derecha de la esquina.
        assertEquals(COLOR_PASILLO_CERRADO.getRGB(), imagen.getRGB(2 * TAM_CELDA, 0));
    }

    @Test
    void elHeroeSeDibujaEnSuCelda() throws IOException {
        vista(TAM_CELDA).mostrar(partidaNueva());

        BufferedImage imagen = ImageIO.read(directorioTemporal.resolve("paso-0000.bmp").toFile());
        int centroX = (POSICION_HEROE.columna() - 1) * TAM_CELDA + TAM_CELDA / 2;
        int centroY = (POSICION_HEROE.fila() - 1) * TAM_CELDA + TAM_CELDA / 2;
        assertEquals(COLOR_HEROE.getRGB(), imagen.getRGB(centroX, centroY));
    }

    @Test
    void elNumeroDelArchivoEsElPasoDeLaPartida() {
        PartidaDeMazmorra partida = partidaNueva();
        partida.avanzarPaso();
        partida.avanzarPaso();

        vista(TAM_CELDA).mostrar(partida);

        assertTrue(Files.exists(directorioTemporal.resolve("paso-0002.bmp")));
    }

    @Test
    void mostrarDosVecesElMismoPasoReescribeElMismoArchivo() throws IOException {
        VistaBmp vista = vista(TAM_CELDA);
        PartidaDeMazmorra partida = partidaNueva();

        vista.mostrar(partida);
        vista.mostrar(partida);

        assertEquals(1, cantidadDeArchivos());
    }

    @Test
    void elPrimerMostrarBorraLosPasosDeUnaPartidaAnterior() throws IOException {
        Path pasoViejo = Files.createFile(directorioTemporal.resolve("paso-0099.bmp"));
        Path otroArchivo = Files.createFile(directorioTemporal.resolve("notas.txt"));

        vista(TAM_CELDA).mostrar(partidaNueva());

        assertFalse(Files.exists(pasoViejo));
        assertTrue(Files.exists(otroArchivo));
        assertTrue(Files.exists(directorioTemporal.resolve("paso-0000.bmp")));
    }

    @Test
    void losPasosDeLaMismaPartidaNoSeBorran() {
        VistaBmp vista = vista(TAM_CELDA);
        PartidaDeMazmorra partida = partidaNueva();

        vista.mostrar(partida);
        partida.avanzarPaso();
        vista.mostrar(partida);

        assertTrue(Files.exists(directorioTemporal.resolve("paso-0000.bmp")));
        assertTrue(Files.exists(directorioTemporal.resolve("paso-0001.bmp")));
    }

    @Test
    void alPasarDeNivelSeBorranLosPasosDelNivelAnterior() throws IOException {
        VistaBmp vista = vista(TAM_CELDA);
        PartidaDeMazmorra primerNivel = partidaNueva();
        vista.mostrar(primerNivel);
        primerNivel.avanzarPaso();
        vista.mostrar(primerNivel);

        vista.mostrar(partidaNueva());

        assertTrue(Files.exists(directorioTemporal.resolve("paso-0000.bmp")));
        assertEquals(1, cantidadDeArchivos());
    }

    @Test
    void alRetomarQuedanLosPasosAnterioresYSeBorranLosPosteriores() throws IOException {
        Path anterior = Files.createFile(directorioTemporal.resolve("paso-0001.bmp"));
        Path posterior = Files.createFile(directorioTemporal.resolve("paso-0003.bmp"));
        PartidaDeMazmorra retomada = partidaNueva();
        retomada.avanzarPaso();
        retomada.avanzarPaso();

        vista(TAM_CELDA).mostrar(retomada);

        assertTrue(Files.exists(anterior));
        assertTrue(Files.exists(directorioTemporal.resolve("paso-0002.bmp")));
        assertFalse(Files.exists(posterior));
    }

    @Test
    void laEnergiaSeDibujaConUnRectanguloCadaDiezPuntos() throws IOException {
        int columnasAnchas = 20;
        int anchoRectangulo = TAM_CELDA / 4;
        int altoRectangulo = TAM_CELDA / 2;

        vista(TAM_CELDA).mostrar(partidaNueva(columnasAnchas));

        BufferedImage imagen = ImageIO.read(directorioTemporal.resolve("paso-0000.bmp").toFile());
        int pixelesDeEnergia = 0;
        for (int y = FILAS * TAM_CELDA; y < imagen.getHeight(); y++) {
            for (int x = 0; x < imagen.getWidth(); x++) {
                if (imagen.getRGB(x, y) == COLOR_RECTANGULO_ENERGIA.getRGB()) {
                    pixelesDeEnergia++;
                }
            }
        }
        // El héroe arranca con 100 de energía: 10 rectángulos.
        assertEquals(10 * anchoRectangulo * altoRectangulo, pixelesDeEnergia);
    }

    @Test
    void mostrarCreaLaCarpetaSiNoExiste() {
        Path carpetaNueva = directorioTemporal.resolve("no").resolve("existe");

        new VistaBmp(TAM_CELDA, carpetaNueva.toString()).mostrar(partidaNueva());

        assertTrue(Files.exists(carpetaNueva.resolve("paso-0000.bmp")));
    }

    // ----- leerComando (las teclas se prueban en TecladoPorConsolaTest) -----

    @Test
    void antesDePedirLaTeclaMuestraElPasoYLaEnergia() {
        VistaBmp vista = vistaConTeclado("q\n");
        PartidaDeMazmorra partida = partidaNueva();
        partida.avanzarPaso();

        vista.leerComando(partida);

        assertTrue(textoDeConsola().contains("Energía: 100   Paso: 1"));
    }

    @Test
    void antesDePedirLaTeclaMuestraLasUltimasTresLineasDeLaBitacora() {
        VistaBmp vista = vistaConTeclado("q\n");
        PartidaDeMazmorra partida = partidaNueva();
        partida.bitacora().anotar("primera");
        partida.bitacora().anotar("segunda");
        partida.bitacora().anotar("tercera");
        partida.bitacora().anotar("cuarta");

        vista.leerComando(partida);

        String texto = textoDeConsola();
        assertFalse(texto.contains("primera"));
        assertTrue(texto.contains("segunda"));
        assertTrue(texto.contains("tercera"));
        assertTrue(texto.contains("  > cuarta"));
    }

    @Test
    void unAvisoDeLaBitacoraSeMuestraUnaSolaVez() {
        VistaBmp vista = vistaConTeclado("e\ne\n");
        PartidaDeMazmorra partida = partidaNueva();
        partida.bitacora().anotar("No se puede ir hacia IZQUIERDA: hay una pared.");

        vista.leerComando(partida);
        vista.leerComando(partida);   // en el paso siguiente el aviso ya no es nuevo

        String texto = textoDeConsola();
        int primera = texto.indexOf("> No se puede ir hacia IZQUIERDA");
        assertTrue(primera >= 0);
        assertEquals(-1, texto.indexOf("> No se puede ir hacia IZQUIERDA", primera + 1));
    }

    @Test
    void antesDePedirLaTeclaMuestraElPlanoConElHeroe() {
        VistaBmp vista = vistaConTeclado("q\n");

        vista.leerComando(partidaNueva());

        String texto = textoDeConsola();
        // La pared está en (1, 1) y el héroe en (2, 2).
        assertTrue(texto.contains("# . . . ."));
        assertTrue(texto.contains(". @ . . ."));
    }

    @Test
    void enElPlanoDeLaConsolaSeVenLosCofresYLosMonstruos() {
        VistaBmp vista = vistaConTeclado("q\n");
        PartidaDeMazmorra partida = partidaNueva();
        partida.planoActual().cofres().poner(new Posicion(1, 4), new Cofre(new Puntos()));
        partida.planoActual().monstruos().agregar(new Errante(new Random(1)), new Posicion(3, 4));

        vista.leerComando(partida);

        String texto = textoDeConsola();
        assertTrue(texto.contains("# . . C ."));
        assertTrue(texto.contains(". . . M ."));
    }

    // ----- mostrarFin -----

    @Test
    void mostrarFinImprimeElDetalleYElTotalDelPuntaje() {
        Puntaje puntaje = new Puntaje(3, 40, 25);

        vista(TAM_CELDA).mostrarFin(puntaje, List.of());

        String texto = textoDeConsola();
        assertTrue(texto.contains("Cofres abiertos:"));
        assertTrue(texto.contains("PUNTAJE TOTAL:"));
        assertTrue(texto.contains(String.valueOf(puntaje.total())));
    }

    @Test
    void mostrarFinAvisaSiElRankingEstaVacio() {
        VistaBmp vista = vista(TAM_CELDA);

        vista.mostrarFin(new Puntaje(0, 0, 0), List.of());
        vista.mostrarFin(new Puntaje(0, 0, 0), null);

        assertTrue(textoDeConsola().contains("Todavía no hay entradas en el ranking."));
    }

    @Test
    void mostrarFinImprimeCadaEntradaDelRanking() {
        List<EntradaDeRanking> top = List.of(
                new EntradaDeRanking("Ana", 300, Dificultad.MEDIO, "2026-11-05"),
                new EntradaDeRanking("Bruno", 150, Dificultad.FACIL, "2026-11-06"));

        vista(TAM_CELDA).mostrarFin(new Puntaje(1, 10, 5), top);

        String texto = textoDeConsola();
        assertTrue(texto.contains("Ana"));
        assertTrue(texto.contains("300"));
        assertTrue(texto.contains("Bruno"));
        assertTrue(texto.contains("2026-11-06"));
    }

    @Test
    void mostrarFinImprimeComoMuchoDiezEntradas() {
        List<EntradaDeRanking> entradas = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            entradas.add(new EntradaDeRanking("jugador" + i + "x", 100, Dificultad.FACIL, "2026-11-05"));
        }

        vista(TAM_CELDA).mostrarFin(new Puntaje(0, 0, 0), entradas);

        String texto = textoDeConsola();
        assertTrue(texto.contains("jugador10x"));
        assertFalse(texto.contains("jugador11x"));
    }
}
