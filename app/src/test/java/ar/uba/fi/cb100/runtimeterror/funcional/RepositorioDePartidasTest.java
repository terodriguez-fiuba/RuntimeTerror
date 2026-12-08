package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import com.google.gson.JsonObject;
import ar.uba.fi.cb100.runtimeterror.commons.datos.EventoProgramado;
import ar.uba.fi.cb100.runtimeterror.datos.ProgramableEnLaMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarMonstruo;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarTodos;
import ar.uba.fi.cb100.runtimeterror.datos.QuitarEfecto;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.AguaComoPiso;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;
import ar.uba.fi.cb100.runtimeterror.datos.Cazador;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Dormilon;
import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.Errante;
import ar.uba.fi.cb100.runtimeterror.datos.Escalera;
import ar.uba.fi.cb100.runtimeterror.datos.Escudo;
import ar.uba.fi.cb100.runtimeterror.datos.Guardian;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Ladron;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.Pared;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Pasillo;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Puntos;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Brujula;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Llave;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.ParametrosDeContenidos;

class RepositorioDePartidasTest {

    private static final long SEMILLA = 42;
    private static final int NUMEROS_A_COMPARAR = 20;
    private static final int FILAS = 3;
    private static final int COLUMNAS = 4;
    private static final Posicion POSICION_HEROE = new Posicion(2, 2);
    private static final Posicion POSICION_MONSTRUO = new Posicion(3, 4);
    private static final Posicion POSICION_COFRE = new Posicion(2, 4);

    @TempDir
    Path carpeta;

    private RepositorioDePartidas repositorio;
    private PartidaDeMazmorra partida;
    private Path archivo;

    /**
     * Arma una partida chica: un plano de 3x4 de piso con una pared en (1,1),
     * un Cazador y un cofre de Puntos.
     */
    @BeforeEach
    void armarPartida() {
        Plano plano = new Plano(FILAS, COLUMNAS, 0, 0, new Posicion(1, 2));
        for (int fila = 1; fila <= FILAS; fila++) {
            for (int columna = 1; columna <= COLUMNAS; columna++) {
                plano.poner(new Posicion(fila, columna), new Piso(1));
            }
        }
        plano.poner(new Posicion(1, 1), new Pared(1));
        plano.monstruos().agregar(new Cazador(), POSICION_MONSTRUO);
        plano.cofres().poner(POSICION_COFRE, new Cofre(new Puntos()));

        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}}, new Ubicacion(0, 0, new Posicion(FILAS, 1)));
        partida = PartidaDeMazmorra.nueva(new Heroe("Dan", 100), Dificultad.FACIL, mazmorra,
                new Ubicacion(0, 0, POSICION_HEROE), new Mochila(), new Random(SEMILLA));
        repositorio = new RepositorioDePartidas(COSTOS,
                RepositorioDePartidasTest::catalogoDeMonstruos, azar -> catalogoDeContenidos(), catalogoDeUsables());
        archivo = carpeta.resolve("partida.json");
    }

    /**
     * Guarda la partida y lee el archivo con Gson, para revisar qué quedó escrito.
     */
    private PartidaGuardada guardarYLeer() throws IOException {
        repositorio.guardar(partida, archivo.toString());
        return new Gson().fromJson(Files.readString(archivo), PartidaGuardada.class);
    }

    // ----- Random -----

    @Test
    void elRandomCargadoSigueDesdeDondeQuedoElOriginal() {
        Random original = new Random(SEMILLA);
        for (int i = 0; i < 5; i++) {
            original.nextInt();
        }

        Random cargado = RepositorioDePartidas.textoARandom(RepositorioDePartidas.randomATexto(original));

        for (int i = 0; i < NUMEROS_A_COMPARAR; i++) {
            assertEquals(original.nextInt(100), cargado.nextInt(100));
        }
    }

    @Test
    void elRandomCargadoNoVuelveAEmpezarDesdeLaSemilla() {
        Random original = new Random(SEMILLA);
        original.nextInt();

        Random cargado = RepositorioDePartidas.textoARandom(RepositorioDePartidas.randomATexto(original));

        // Un Random nuevo con la misma semilla repetiría el número que el original ya gastó.
        assertNotEquals(new Random(SEMILLA).nextInt(), cargado.nextInt());
    }

    @Test
    void guardarElRandomNoLoAvanza() {
        Random original = new Random(SEMILLA);
        Random testigo = new Random(SEMILLA);

        RepositorioDePartidas.randomATexto(original);

        assertEquals(testigo.nextInt(), original.nextInt());
    }

    @Test
    void noSeAceptaUnRandomNulo() {
        assertThrows(IllegalArgumentException.class, () -> RepositorioDePartidas.randomATexto(null));
    }

    @Test
    void noSeAceptaUnTextoNulo() {
        assertThrows(IllegalArgumentException.class, () -> RepositorioDePartidas.textoARandom(null));
    }

    @Test
    void noSeAceptaUnTextoQueNoEsBase64() {
        assertThrows(IllegalArgumentException.class, () -> RepositorioDePartidas.textoARandom("no es base64 !!"));
    }

    @Test
    void noSeAceptaUnBase64QueNoTieneUnRandom() {
        assertThrows(IllegalArgumentException.class, () -> RepositorioDePartidas.textoARandom("AAAA"));
    }

    // ----- guardar -----

    @Test
    void guardarCreaElArchivo() {
        repositorio.guardar(partida, archivo.toString());

        assertTrue(Files.isRegularFile(archivo));
    }

    @Test
    void guardarEscribeLosDatosGeneralesDeLaPartida() throws IOException {
        partida.avanzarPaso();
        partida.sumarCofreAbierto();

        PartidaGuardada guardada = guardarYLeer();

        assertEquals(Dificultad.FACIL, guardada.dificultad());
        assertEquals(1, guardada.pasoActual());
        assertEquals(1, guardada.cofresAbiertos());
        assertEquals(new Ubicacion(0, 0, POSICION_HEROE), guardada.ubicacionHeroe());
    }

    @Test
    void guardarEscribeElHeroe() throws IOException {
        partida.heroe().gastarEnergia(30);

        PartidaGuardada guardada = guardarYLeer();

        assertEquals("Dan", guardada.heroe().nombre());
        assertEquals(100, guardada.heroe().energiaMaxima());
        assertEquals(70, guardada.heroe().energia());
        assertTrue(guardada.heroe().efectos().isEmpty());
    }

    @Test
    void guardarEscribeElRandomEnElPuntoEnQueQuedo() throws IOException {
        partida.random().nextInt();

        PartidaGuardada guardada = guardarYLeer();
        Random cargado = RepositorioDePartidas.textoARandom(guardada.random());

        assertEquals(partida.random().nextInt(), cargado.nextInt());
    }

    @Test
    void guardarEscribeCuantosTablerosYPisosHay() throws IOException {
        MazmorraGuardada mazmorra = guardarYLeer().mazmorra();

        assertEquals(1, mazmorra.tableros());
        assertEquals(1, mazmorra.pisos());
    }

    @Test
    void guardarEscribeElTerrenoConUnaLineaPorFila() throws IOException {
        PlanoGuardado plano = guardarYLeer().mazmorra().planos().get(0);

        // El cofre y el monstruo no son celdas: debajo de ellos hay piso común.
        assertEquals(List.of("#...", "....", "...."), plano.terreno());
        assertEquals(new Posicion(1, 2), plano.entrada());
    }

    @Test
    void guardarEscribeLosMonstruosConSuTipoYSusPosiciones() throws IOException {
        Monstruo cazador = partida.planoActual().monstruos().todos().get(0);
        partida.planoActual().monstruos().mover(cazador, new Posicion(3, 3));
        cazador.dormir();

        MonstruoGuardado guardado = guardarYLeer().mazmorra().planos().get(0).monstruos().get(0);

        assertEquals("CAZADOR", guardado.tipo());
        assertEquals(new Posicion(3, 3), guardado.posicion());
        assertEquals(POSICION_MONSTRUO, guardado.inicial());
        assertTrue(guardado.dormidoNaturalmente());
        assertEquals(0, guardado.suspensionesTemporales());
    }

    @Test
    void guardarEscribeElSuenoNaturalYElTemporalPorSeparado() throws IOException {
        Monstruo cazador = partida.planoActual().monstruos().todos().get(0);
        cazador.aplicarSuenoTemporal();   // como si le hubiera llegado un Somnífero

        MonstruoGuardado guardado = guardarYLeer().mazmorra().planos().get(0).monstruos().get(0);

        assertFalse(guardado.dormidoNaturalmente());
        assertEquals(1, guardado.suspensionesTemporales());
        assertTrue(guardado.estadoPropio().isEmpty());   // un cazador no guarda nada propio
    }

    @Test
    void guardarEscribeLosCofresCerradosConSuContenido() throws IOException {
        CofreGuardado guardado = guardarYLeer().mazmorra().planos().get(0).cofres().get(0);

        assertEquals(POSICION_COFRE, guardado.posicion());
        assertEquals(new Puntos().tipo(), guardado.contenido());
    }

    @Test
    void guardarNoEscribeLosCofresQueYaSeAbrieron() throws IOException {
        partida.planoActual().cofres().quitar(POSICION_COFRE);

        assertTrue(guardarYLeer().mazmorra().planos().get(0).cofres().isEmpty());
    }

    @Test
    void guardarEscribeLaBitacoraEnOrden() throws IOException {
        partida.bitacora().anotar("primero");
        partida.bitacora().anotar("segundo");

        assertEquals(List.of("primero", "segundo"), guardarYLeer().bitacora());
    }

    @Test
    void guardarConLaMochilaVaciaEscribeUnaListaVacia() throws IOException {
        assertTrue(guardarYLeer().mochila().isEmpty());
    }

    @Test
    void guardarEscribeCadaObjetoDeLaMochilaConSuCantidad() throws IOException {
        partida.mochila().agregar(new Llave());
        partida.mochila().agregar(new Llave());
        partida.mochila().agregar(new Brujula());

        // Van en orden alfabético por id, el mismo que da Mochila.ids().
        assertEquals(List.of(new ObjetoGuardado("BRUJULA", 1), new ObjetoGuardado("LLAVE", 2)),
                guardarYLeer().mochila());
    }

    @Test
    void guardarNoAceptaUnaPartidaNula() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(null, archivo.toString()));
    }

    @Test
    void guardarNoAceptaUnaRutaNulaNiVacia() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(partida, null));
        assertThrows(IllegalArgumentException.class, () -> repositorio.guardar(partida, "  "));
    }

    // ----- rearmar la mazmorra -----

    private static final Costos COSTOS = new Costos(1, 3, 8);
    private static final ParametrosDificultad MEDIO = new ParametrosDificultad(1, 3, 15, 20, 6, 6);

    private static Catalogo<Monstruo> catalogoDeMonstruos(Random random) {
        Catalogo<Monstruo> catalogo = new Catalogo<>();
        catalogo.registrar("ERRANTE", () -> new Errante(random));
        catalogo.registrar("CAZADOR", Cazador::new);
        catalogo.registrar("DORMILON", Dormilon::new);
        catalogo.registrar("LADRON", Ladron::new);
        catalogo.registrar("GUARDIAN", () -> new Guardian(3, random));
        return catalogo;
    }

    private static Catalogo<Aplicable> catalogoDeContenidos() {
        Catalogo<Aplicable> catalogo = new Catalogo<>();
        catalogo.registrar("PUNTOS", Puntos::new);
        return catalogo;
    }

    /** Los objetos de la mochila, con números de prueba (no son los del juego). */
    private static Catalogo<Usable> catalogoDeUsables() {
        return CatalogosDeContenidos.crearUsables(new ParametrosDeContenidos(1, 20, 10, 5, 5));
    }

    /**
     * Guarda la mazmorra, la rearma y la vuelve a guardar: si las dos versiones guardadas
     * son iguales, no se perdió nada en el camino.
     */
    private static void assertQueSeRearmaIgual(Mazmorra original) {
        MazmorraGuardada guardada = MazmorraGuardada.de(original);

        Mazmorra rearmada = guardada.crearMazmorra(new FabricaDeCeldas(COSTOS),
                catalogoDeMonstruos(new Random(SEMILLA)), catalogoDeContenidos());

        assertEquals(guardada, MazmorraGuardada.de(rearmada));
    }

    @Test
    void laMazmorraDeUnSoloPlanoSeRearmaIgual() {
        Monstruo cazador = partida.planoActual().monstruos().todos().get(0);
        partida.planoActual().monstruos().mover(cazador, new Posicion(3, 3));
        partida.planoActual().marcarVisitada(new Posicion(2, 3));

        assertQueSeRearmaIgual(partida.mazmorra());
    }

    @Test
    void unaMazmorraMediaConEscalerasSeRearmaIgual() {
        Random random = new Random(SEMILLA);
        ConstructorDeMazmorra constructor = new ConstructorDeMazmorra(
                new ClienteDeGenerador(new GeneradorRuntimeTerror()), new ValidadorDePlanos(),
                new FabricaDeCeldas(COSTOS), catalogoDeMonstruos(random), catalogoDeContenidos(), random);
        Mazmorra mazmorra = constructor.construir(Dificultad.MEDIO, MEDIO);

        assertTrue(mazmorra.getConexiones().size() > 0);
        assertQueSeRearmaIgual(mazmorra);
    }

    @Test
    void unPasilloCerradoSeRearmaCerrado() {
        // El constructor crea todos los pasillos abiertos, así que el cerrado lo pongo a mano.
        Ubicacion origen = new Ubicacion(0, 0, new Posicion(1, 3));
        Ubicacion destino = new Ubicacion(0, 0, new Posicion(2, 3));
        Conexion conexion = new Conexion(origen, destino);
        partida.planoActual().poner(origen.posicion(), new Pasillo(1, conexion, false));
        partida.mazmorra().agregarConexion(conexion);

        // El terreno guardado tiene una X en el pasillo: si se rearma igual, volvió cerrado.
        assertQueSeRearmaIgual(partida.mazmorra());
    }

    /**
     * Pone una escalera en (1,3) que lleva a (2,3), para los tests de lo que
     * puede estar encima de una conexión.
     */
    private Posicion ponerUnaEscalera() {
        Ubicacion origen = new Ubicacion(0, 0, new Posicion(1, 3));
        Conexion conexion = new Conexion(origen, new Ubicacion(0, 0, new Posicion(2, 3)));
        partida.planoActual().poner(origen.posicion(), new Escalera(1, conexion));
        partida.mazmorra().agregarConexion(conexion);
        return origen.posicion();
    }

    @Test
    void unMonstruoParadoEnUnaEscaleraSeRearmaIgual() {
        Posicion escalera = ponerUnaEscalera();
        Monstruo cazador = partida.planoActual().monstruos().todos().get(0);
        partida.planoActual().monstruos().mover(cazador, escalera);

        // Antes fallaba: el monstruo se ponía en el plano antes que la escalera.
        assertQueSeRearmaIgual(partida.mazmorra());
    }

    @Test
    void unaEscaleraQueElHeroeYaPisoSeRearmaIgual() {
        Posicion escalera = ponerUnaEscalera();
        partida.planoActual().marcarVisitada(escalera);

        // Antes fallaba: la visitada se marcaba antes de que estuviera la escalera.
        assertQueSeRearmaIgual(partida.mazmorra());
    }

    // ----- cargar -----

    @Test
    void laPartidaCargadaQuedaIgualALaGuardada() throws IOException {
        Monstruo cazador = partida.planoActual().monstruos().todos().get(0);
        partida.planoActual().monstruos().mover(cazador, new Posicion(3, 3));
        partida.avanzarPaso();
        partida.bitacora().anotar("antes de guardar");
        PartidaGuardada antes = guardarYLeer();

        PartidaDeMazmorra cargada = repositorio.cargar(archivo.toString());

        // Si al volver a guardarla da exactamente lo mismo, no se perdió nada (regla 10).
        assertEquals(antes, PartidaGuardada.de(cargada, repositorio.cargarCarrera(archivo.toString())));
    }

    @Test
    void laPartidaCargadaSigueSorteandoIgualQueLaOriginal() {
        partida.random().nextInt();
        repositorio.guardar(partida, archivo.toString());

        PartidaDeMazmorra cargada = repositorio.cargar(archivo.toString());

        for (int i = 0; i < NUMEROS_A_COMPARAR; i++) {
            assertEquals(partida.random().nextInt(), cargada.random().nextInt());
        }
    }

    @Test
    void laPartidaCargadaConservaElTopeDeEnergia() {
        partida.heroe().gastarEnergia(30);
        repositorio.guardar(partida, archivo.toString());

        PartidaDeMazmorra cargada = repositorio.cargar(archivo.toString());
        cargada.heroe().recuperarEnergia(50);

        assertEquals(100, cargada.heroe().getEnergiaMaxima());
        assertEquals(100, cargada.heroe().getEnergia());
    }

    /** Guarda la partida, la carga y devuelve el monstruo que está en esa posición en la cargada. */
    private Monstruo guardarCargarYBuscar(Posicion posicion) {
        repositorio.guardar(partida, archivo.toString());
        return repositorio.cargar(archivo.toString()).planoActual().monstruos().en(posicion);
    }

    @Test
    void unMonstruoDormidoPorUnSomniferoSeDespiertaDespuesDeCargar() {
        partida.planoActual().monstruos().todos().get(0).aplicarSuenoTemporal();

        Monstruo cargado = guardarCargarYBuscar(POSICION_MONSTRUO);

        assertTrue(cargado.estaDormido());
        assertFalse(cargado.estaDormidoNaturalmente());
        // Cuando se cumple el Somnífero (DespertarTodos) se despierta: no quedó dormido para siempre.
        cargado.finalizarSuenoTemporal();
        assertFalse(cargado.estaDormido());
    }

    @Test
    void dosSomniferosSuperpuestosSeCarganConSusDosSuenos() {
        Monstruo cazador = partida.planoActual().monstruos().todos().get(0);
        cazador.aplicarSuenoTemporal();
        cazador.aplicarSuenoTemporal();

        Monstruo cargado = guardarCargarYBuscar(POSICION_MONSTRUO);

        assertEquals(2, cargado.cantidadSuspensionesTemporales());
        cargado.finalizarSuenoTemporal();   // termina el primero: el segundo lo sigue durmiendo
        assertTrue(cargado.estaDormido());
    }

    @Test
    void unDormilonQueTodaviaEsperaAlHeroeSeCargaIgual() {
        Posicion posicionDormilon = new Posicion(3, 1);
        partida.planoActual().monstruos().agregar(new Dormilon(), posicionDormilon);   // nace dormido y esperando

        Monstruo cargado = guardarCargarYBuscar(posicionDormilon);

        assertTrue(cargado.estaDormidoNaturalmente());
        assertTrue(((Dormilon) cargado).estaEsperandoProximidad());
    }

    @Test
    void unDormilonQueYaSeDespertoNoVuelveADormirseAlCargar() {
        Posicion posicionDormilon = new Posicion(3, 1);
        Dormilon dormilon = new Dormilon();
        partida.planoActual().monstruos().agregar(dormilon, posicionDormilon);
        dormilon.despertar();
        dormilon.restaurarEstadoPropio(Map.of("esperandoProximidad", "false"));

        Monstruo cargado = guardarCargarYBuscar(posicionDormilon);

        // El catálogo lo crea dormido y esperando: al cargar se le pisa ese estado.
        assertFalse(cargado.estaDormido());
        assertFalse(((Dormilon) cargado).estaEsperandoProximidad());
    }

    @Test
    void laPartidaCargadaConservaLosEfectosDelHeroeEnOrden() {
        partida.heroe().agregarEfecto(new Escudo());
        partida.heroe().agregarEfecto(new AguaComoPiso(COSTOS.piso()));
        repositorio.guardar(partida, archivo.toString());

        PartidaDeMazmorra cargada = repositorio.cargar(archivo.toString());

        List<Efecto> efectos = cargada.heroe().getEfectos();
        assertEquals(2, efectos.size());
        assertEquals("ESCUDO", efectos.get(0).tipo());
        assertEquals("ZAPATOS_DE_AGUA", efectos.get(1).tipo());
        // No vuelven solo con el nombre: siguen funcionando.
        assertTrue(efectos.get(0).absorbeGolpe());
        assertEquals(COSTOS.piso(), cargada.heroe().costoEnAgua(COSTOS.agua()));
    }

    @Test
    void laPartidaCargadaTieneLosMismosObjetosEnLaMochila() {
        partida.mochila().agregar(new Llave());
        partida.mochila().agregar(new Llave());
        partida.mochila().agregar(new Brujula());
        repositorio.guardar(partida, archivo.toString());

        PartidaDeMazmorra cargada = repositorio.cargar(archivo.toString());

        assertEquals(2, cargada.mochila().cantidad("LLAVE"));
        assertEquals(1, cargada.mochila().cantidad("BRUJULA"));
        assertEquals(List.of("BRUJULA", "LLAVE"), cargada.mochila().ids());
    }

    @Test
    void cargarUnObjetoQueNoEstaEnElCatalogoFalla() {
        partida.mochila().agregar(new Llave());
        repositorio.guardar(partida, archivo.toString());
        RepositorioDePartidas sinObjetos = new RepositorioDePartidas(COSTOS,
                RepositorioDePartidasTest::catalogoDeMonstruos, azar -> catalogoDeContenidos(), new Catalogo<>());

        assertThrows(IllegalArgumentException.class, () -> sinObjetos.cargar(archivo.toString()));
    }

    @Test
    void cargarUnArchivoQueNoExisteFalla() {
        assertThrows(UncheckedIOException.class, () -> repositorio.cargar(carpeta.resolve("no-existe.json").toString()));
    }

    @Test
    void cargarUnArchivoQueNoEsUnaPartidaFalla() throws IOException {
        Files.writeString(archivo, "esto no es json {");

        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar(archivo.toString()));
    }

    @Test
    void cargarNoAceptaUnaRutaNulaNiVacia() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar(null));
        assertThrows(IllegalArgumentException.class, () -> repositorio.cargar("  "));
    }

    // ----- borrar -----

    @Test
    void borrarEliminaLaPartidaGuardada() {
        repositorio.guardar(partida, archivo.toString());

        repositorio.borrar(archivo.toString());

        assertFalse(Files.exists(archivo));
    }

    @Test
    void borrarUnaPartidaQueNoExisteNoFalla() {
        assertDoesNotThrow(() -> repositorio.borrar(carpeta.resolve("no-existe.json").toString()));
    }

    @Test
    void borrarNoAceptaUnaRutaNulaNiVacia() {
        assertThrows(IllegalArgumentException.class, () -> repositorio.borrar(null));
        assertThrows(IllegalArgumentException.class, () -> repositorio.borrar("  "));
    }

    // ----- Agenda (antes se perdía al retomar) -----

    private PartidaDeMazmorra guardarYCargar() {
        repositorio.guardar(partida, archivo.toString());
        return repositorio.cargar(archivo.toString());
    }

    @Test
    void unEfectoConFinProgramadoSeTerminaEnElMismoPasoAlRetomar() {
        AguaComoPiso zapatos = new AguaComoPiso(COSTOS.piso());
        partida.heroe().agregarEfecto(zapatos);
        partida.agenda().programar(5, new QuitarEfecto(zapatos));

        PartidaDeMazmorra cargada = guardarYCargar();
        Efecto zapatosCargados = cargada.heroe().getEfectos().get(0);

        // La acción cargada apunta al efecto nuevo, no al de antes de guardar.
        assertEquals(5, cargada.pasosRestantes(zapatosCargados));
        cargada.agenda().ejecutarVencidos(4, cargada);
        assertEquals(1, cargada.heroe().getEfectos().size());
        cargada.agenda().ejecutarVencidos(5, cargada);
        assertTrue(cargada.heroe().getEfectos().isEmpty());
    }

    @Test
    void dosEfectosIgualesVuelvenCadaUnoConSuFin() {
        AguaComoPiso primeros = new AguaComoPiso(COSTOS.piso());
        AguaComoPiso segundos = new AguaComoPiso(COSTOS.piso());
        partida.heroe().agregarEfecto(primeros);
        partida.heroe().agregarEfecto(segundos);
        partida.agenda().programar(7, new QuitarEfecto(segundos));
        partida.agenda().programar(3, new QuitarEfecto(primeros));

        PartidaDeMazmorra cargada = guardarYCargar();
        List<Efecto> efectos = cargada.heroe().getEfectos();

        assertEquals(3, cargada.pasosRestantes(efectos.get(0)));
        assertEquals(7, cargada.pasosRestantes(efectos.get(1)));
    }

    @Test
    void losMonstruosDormidosPorElSomniferoSeDespiertanAlRetomar() {
        Plano plano = partida.planoActual();
        plano.monstruos().todos().get(0).aplicarSuenoTemporal();
        partida.agenda().programar(4, new DespertarTodos(plano));

        PartidaDeMazmorra cargada = guardarYCargar();
        Monstruo cazador = cargada.planoActual().monstruos().en(POSICION_MONSTRUO);

        assertTrue(cazador.estaDormido());
        cargada.agenda().ejecutarVencidos(4, cargada);
        assertFalse(cazador.estaDormido());
    }

    @Test
    void unDormilonQueYaVioAlHeroeSeDespiertaAlRetomar() {
        Posicion posicionDormilon = new Posicion(3, 1);
        Dormilon dormilon = new Dormilon();
        partida.planoActual().monstruos().agregar(dormilon, posicionDormilon);
        partida.agenda().programar(1, new DespertarMonstruo(dormilon));

        PartidaDeMazmorra cargada = guardarYCargar();
        Monstruo cargado = cargada.planoActual().monstruos().en(posicionDormilon);

        assertTrue(cargado.estaDormido());
        cargada.agenda().ejecutarVencidos(1, cargada);
        assertFalse(cargado.estaDormido());
    }

    @Test
    void losEventosVuelvenConSuPasoYSuOrden() {
        AguaComoPiso zapatos = new AguaComoPiso(COSTOS.piso());
        partida.heroe().agregarEfecto(zapatos);
        partida.agenda().programar(4, new DespertarTodos(partida.planoActual()));
        partida.agenda().programar(4, new QuitarEfecto(zapatos));

        List<EventoProgramado<ProgramableEnLaMazmorra>> eventos = guardarYCargar().agenda().getEventos();

        assertEquals(2, eventos.size());
        assertEquals(DespertarTodos.TIPO, eventos.get(0).accion().tipo());
        assertEquals(QuitarEfecto.TIPO, eventos.get(1).accion().tipo());
        assertEquals(0, eventos.get(0).orden());
        assertEquals(1, eventos.get(1).orden());
    }

    @Test
    void unEventoQueYaNoApuntaANadaNoSeGuarda() throws IOException {
        partida.agenda().programar(3, new QuitarEfecto(new AguaComoPiso(COSTOS.piso())));   // el héroe no lo tiene

        assertTrue(guardarYLeer().agenda().isEmpty());
    }

    @Test
    void losMovimientosDelCansancioSeGuardan() {
        partida.contarMovimiento();
        partida.contarMovimiento();
        partida.contarMovimiento();

        assertEquals(3, guardarYCargar().getMovimientos());
    }

    @Test
    void unaPartidaGuardadaAntesDeGuardarLaAgendaSeCargaIgual() throws IOException {
        partida.agenda().programar(3, new DespertarTodos(partida.planoActual()));
        repositorio.guardar(partida, archivo.toString());
        // Como un archivo viejo: sin agenda y sin movimientos.
        JsonObject json = JsonParser.parseString(Files.readString(archivo)).getAsJsonObject();
        json.remove("agenda");
        json.remove("movimientos");
        Files.writeString(archivo, json.toString());

        PartidaDeMazmorra cargada = repositorio.cargar(archivo.toString());

        assertTrue(cargada.agenda().estaVacia());
        assertEquals(0, cargada.getMovimientos());
    }

    // ----- Modo carrera -----

    @Test
    void laCarreraSeGuardaYSeRetomaEnElMismoNivel() {
        Carrera enElNivel4 = new Carrera(Carrera.NIVELES_DE_LA_CARRERA, 3, new Puntaje(5, 180, 70));

        repositorio.guardar(partida, enElNivel4, archivo.toString());

        assertEquals(enElNivel4, repositorio.cargarCarrera(archivo.toString()));
    }

    @Test
    void unaPartidaSueltaSeRetomaComoCarreraDeUnNivel() {
        repositorio.guardar(partida, archivo.toString());

        Carrera carrera = repositorio.cargarCarrera(archivo.toString());

        assertEquals(1, carrera.cantidadDeNiveles());
        assertEquals(Dificultad.FACIL, carrera.dificultadActual());
    }
}
