package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarMonstruo;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarTodos;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Dormilon;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;

import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Prueba la traducción de teclas a comandos y lo que muestra el panel lateral,
 * sin abrir ninguna ventana (la ventana se crea recién en el menú o en el primer mostrar).
 */
class VistaGraficaTest {

    private record ObjetoDePrueba(String id) implements Usable {
        @Override public void usar(ContextoDeJuego contexto) { }
    }

    /** Sin diálogo: si se aprieta Q, el jugador contesta "salir sin guardar". */
    private final VistaGrafica vista = new VistaGrafica(() -> RespuestaAlSalir.SALIR_SIN_GUARDAR);

    private PartidaDeMazmorra partidaCon(Mochila mochila) {
        return partidaDe(Dificultad.FACIL, mochila);
    }

    private PartidaDeMazmorra partidaDe(Dificultad dificultad, Mochila mochila) {
        Plano plano = conPisos(new Plano(3, 3, 0, 0, new Posicion(1, 1)));
        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}}, new Ubicacion(0, 0, new Posicion(3, 3)));
        return PartidaDeMazmorra.nueva(new Heroe("Mili", 100), dificultad, mazmorra,
                new Ubicacion(0, 0, new Posicion(1, 1)), mochila, new Random(1));
    }

    @Test
    void enFacilElZoomSeEligeYDesdeMedioEsObligatorio() {
        assertFalse(vista.zoomDe(partidaDe(Dificultad.FACIL, new Mochila())).conZoom(0));
        assertTrue(vista.zoomDe(partidaDe(Dificultad.MEDIO, new Mochila())).conZoom(0));
        assertTrue(vista.zoomDe(partidaDe(Dificultad.DIFICIL, new Mochila())).conZoom(0));
    }

    @Test
    void lasVecesDelZoomSeCuentanPorNivel() {
        PartidaDeMazmorra nivel = partidaDe(Dificultad.MEDIO, new Mochila());
        for (int vez = 0; vez < 3; vez++) {
            vista.zoomDe(nivel).apretarZ(vez * 100);
        }
        assertEquals("Ya usaste las 3 vistas completas de este nivel.", vista.zoomDe(nivel).apretarZ(1000));

        PartidaDeMazmorra siguiente = partidaDe(Dificultad.DIFICIL, new Mochila());

        assertEquals("Vista completa por 20 pasos (te quedan 2 en este nivel).",
                vista.zoomDe(siguiente).apretarZ(0));
    }

    // ---------- teclas ----------

    @Test
    void lasFlechasYWasdMuevenEnSuDireccion() {
        PartidaDeMazmorra partida = partidaCon(new Mochila());

        assertEquals(Comando.mover(Direccion.ARRIBA), vista.comandoPara(KeyEvent.VK_UP, partida));
        assertEquals(Comando.mover(Direccion.ARRIBA), vista.comandoPara(KeyEvent.VK_W, partida));
        assertEquals(Comando.mover(Direccion.ABAJO), vista.comandoPara(KeyEvent.VK_S, partida));
        assertEquals(Comando.mover(Direccion.IZQUIERDA), vista.comandoPara(KeyEvent.VK_A, partida));
        assertEquals(Comando.mover(Direccion.DERECHA), vista.comandoPara(KeyEvent.VK_RIGHT, partida));
    }

    @Test
    void lasLetrasDelEnunciadoAndanEnLaVentana() {
        PartidaDeMazmorra partida = partidaCon(new Mochila());

        assertEquals(Comando.esperar(), vista.comandoPara(KeyEvent.VK_E, partida));
        assertEquals(Comando.esperar(), vista.comandoPara(KeyEvent.VK_SPACE, partida));
        assertEquals(Comando.guardar(), vista.comandoPara(KeyEvent.VK_G, partida));
        assertEquals(Comando.salir(), vista.comandoPara(KeyEvent.VK_Q, partida));
        assertEquals(Comando.salir(), vista.comandoPara(KeyEvent.VK_ESCAPE, partida));
    }

    @Test
    void ctrlEEsElTrucoDeEnergiaYLaESolaSigueSiendoEsperar() {
        PartidaDeMazmorra partida = partidaCon(new Mochila());

        assertEquals(Comando.trucoDeEnergia(), vista.comandoPara(VistaGrafica.CON_CTRL + KeyEvent.VK_E, partida));
        assertEquals(Comando.esperar(), vista.comandoPara(KeyEvent.VK_E, partida));
    }

    @Test
    void ctrlMYCtrlFSonLosTrucosDelPlano() {
        PartidaDeMazmorra partida = partidaCon(new Mochila());

        assertEquals(Comando.trucoDeMonstruos(), vista.comandoPara(VistaGrafica.CON_CTRL + KeyEvent.VK_M, partida));
        assertEquals(Comando.trucoDeAgua(), vista.comandoPara(VistaGrafica.CON_CTRL + KeyEvent.VK_F, partida));
    }

    @Test
    void laZetaNoEsUnComando() {
        assertNull(vista.comandoPara(KeyEvent.VK_Z, partidaCon(new Mochila())));
    }

    @Test
    void alSalirSePuedeGuardarAntes() {
        VistaGrafica conGuardar = new VistaGrafica(() -> RespuestaAlSalir.GUARDAR_Y_SALIR);
        PartidaDeMazmorra partida = partidaCon(new Mochila());

        // Primero guarda (lo hace el Juego) y el comando siguiente es salir, sin volver a preguntar.
        assertEquals(Comando.guardar(), conGuardar.comandoPara(KeyEvent.VK_Q, partida));
        assertEquals(Comando.salir(), conGuardar.leerComando(partida));
    }

    @Test
    void siSeArrepienteSigueJugando() {
        VistaGrafica arrepentida = new VistaGrafica(() -> RespuestaAlSalir.SEGUIR_JUGANDO);

        assertNull(arrepentida.comandoPara(KeyEvent.VK_ESCAPE, partidaCon(new Mochila())));
    }

    @Test
    void uYEnterUsanElPrimerObjetoDeLaMochila() {
        Mochila mochila = new Mochila();
        mochila.agregar(new ObjetoDePrueba("ZAPATOS"));

        assertEquals(Comando.usar("ZAPATOS"), vista.comandoPara(KeyEvent.VK_U, partidaCon(mochila)));
        assertEquals(Comando.usar("ZAPATOS"), vista.comandoPara(KeyEvent.VK_ENTER, partidaCon(mochila)));
    }

    @Test
    void cadaNumeroUsaElObjetoDeEseLugar() {
        Mochila mochila = new Mochila();
        mochila.agregar(new ObjetoDePrueba("ESCUDO"));
        mochila.agregar(new ObjetoDePrueba("LLAVE"));

        assertEquals(Comando.usar("ESCUDO"), vista.comandoPara(KeyEvent.VK_1, partidaCon(mochila)));
        assertEquals(Comando.usar("LLAVE"), vista.comandoPara(KeyEvent.VK_2, partidaCon(mochila)));
        assertNull(vista.comandoPara(KeyEvent.VK_3, partidaCon(mochila)));
    }

    @Test
    void usarConLaMochilaVaciaNoHaceNada() {
        assertNull(vista.comandoPara(KeyEvent.VK_U, partidaCon(new Mochila())));
    }

    @Test
    void lasTeclasSinComandoSeIgnoran() {
        assertNull(vista.comandoPara(KeyEvent.VK_X, partidaCon(new Mochila())));
    }

    // ---------- panel lateral ----------

    @Test
    void elPanelMuestraElHeroeYSuEnergia() {
        Resumen resumen = Resumen.de(partidaCon(new Mochila()), 0);

        assertEquals("Mili", resumen.nombre());
        assertEquals("FACIL", resumen.dificultad());
        assertEquals("Tablero 1 · Piso 1", resumen.ubicacion());
        assertEquals(100, resumen.energia());
        assertEquals(100, resumen.energiaMaxima());
    }

    @Test
    void laMochilaSaleEnElOrdenDeLasTeclasConSuCantidadYSuSprite() {
        Mochila mochila = new Mochila();
        mochila.agregar(new ObjetoDePrueba("ZAPATOS_DE_AGUA"));
        mochila.agregar(new ObjetoDePrueba("LLAVE"));
        mochila.agregar(new ObjetoDePrueba("ZAPATOS_DE_AGUA"));

        List<Resumen.Objeto> objetos = Resumen.de(partidaCon(mochila), 0).mochila();

        assertEquals(new Resumen.Objeto(1, "LLAVE", "llave", 1, "llave.png"), objetos.get(0));
        assertEquals(new Resumen.Objeto(2, "ZAPATOS_DE_AGUA", "zapatos de agua", 2, "zapatos_de_agua.png"),
                objetos.get(1));
    }

    @Test
    void losAvisosVanDelMasNuevoAlMasViejoYSeMarcanLosDeEstePaso() {
        PartidaDeMazmorra partida = partidaCon(new Mochila());
        partida.bitacora().anotar("viejo");
        int yaMostrados = partida.bitacora().cantidad();
        partida.bitacora().anotar("Mapa: 3 en este plano.");
        partida.bitacora().anotar("Cofre: mapa (+100 puntos).");

        Resumen resumen = Resumen.de(partida, yaMostrados);

        assertEquals("Cofre: mapa (+100 puntos).", resumen.avisos().get(0));
        assertEquals("Mapa: 3 en este plano.", resumen.avisos().get(1));
        assertTrue(resumen.avisos().contains("viejo"));
        assertEquals(2, resumen.avisosNuevos());
    }

    @Test
    void enElPasoSiguienteYaNoHayAvisosNuevos() {
        PartidaDeMazmorra partida = partidaCon(new Mochila());
        partida.bitacora().anotar("No se puede ir hacia IZQUIERDA: hay una pared.");

        assertEquals(0, Resumen.de(partida, partida.bitacora().cantidad()).avisosNuevos());
    }

    @Test
    void sinEfectosLaListaEstaVacia() {
        assertTrue(Resumen.de(partidaCon(new Mochila()), 0).efectos().isEmpty());
    }

    /** Un plano con piso en todas sus celdas: las celdas tienen que existir para marcarlas como visitadas. */
    private static Plano conPisos(Plano plano) {
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                plano.poner(new Posicion(fila, columna), new Piso(1));
            }
        }
        return plano;
    }

    @Test
    void elSomniferoMuestraCuantosPasosLesQuedanDormidosALosMonstruos() {
        PartidaDeMazmorra partida = partidaCon(new Mochila());
        partida.avanzarPaso();
        partida.agenda().programar(5, new DespertarTodos(partida.planoActual()));

        assertTrue(Resumen.de(partida, 0).efectos().contains("somnífero (monstruos dormidos): 4 pasos"));
    }

    @Test
    void noSeMuestraCuandoSeDespiertaUnDormilon() {
        PartidaDeMazmorra partida = partidaCon(new Mochila());
        partida.agenda().programar(5, new DespertarMonstruo(new Dormilon()));

        assertTrue(Resumen.de(partida, 0).efectos().isEmpty());
    }

    @Test
    void antesDeTerminarLaPartidaAlTerminarEsCerrar() {
        assertEquals(AlTerminar.CERRAR, vista.alTerminar());
    }
}
