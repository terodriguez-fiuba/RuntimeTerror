package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.EstadoDePartida;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.ProgramableEnLaMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Agua;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Lava;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.Pared;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;
import ar.uba.fi.cb100.runtimeterror.datos.Puntos;
import ar.uba.fi.cb100.runtimeterror.datos.Salida;
import java.util.Optional;
import ar.uba.fi.cb100.runtimeterror.datos.Referencia;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Llave;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Trampa;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Reglas 1, 2, 3, 7, 8 y 9 del enunciado, sobre un plano chico armado a mano:
 *
 * <pre>
 *   # # # # # #
 *   # E . ~ ^ #
 *   # . # . S #
 *   # # # # # #
 * </pre>
 */
class AdministradorDePartidaDeMazmorraTest {

    private static final String[] PLANO = {
            "######",
            "#E.~^#",
            "#.#.S#",
            "######",
    };
    private static final Posicion ENTRADA = new Posicion(2, 2);

    private Heroe heroe;
    private Plano plano;
    private PartidaDeMazmorra partida;
    private AdministradorDePartidaDeMazmorra administrador;

    private void armar() {
        heroe = new Heroe("Mili", 100);
        plano = planoDesde(PLANO);
        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}}, new Ubicacion(0, 0, new Posicion(3, 5)));
        partida = PartidaDeMazmorra.nueva(heroe, Dificultad.FACIL, mazmorra,
                new Ubicacion(0, 0, ENTRADA), new Mochila(), new Random(1));
        administrador = new AdministradorDePartidaDeMazmorra(partida);
    }

    private Posicion posicionHeroe() {
        return partida.ubicacionHeroe().posicion();
    }

    // ---------- regla 1 ----------

    @Test
    void regla1ElHeroeEmpiezaConLaEnergiaInicialEnLaEntrada() {
        armar();

        assertEquals(100, heroe.getEnergia());
        assertEquals(ENTRADA, posicionHeroe());
        assertEquals(0, partida.pasoActual());
        assertSame(partida, administrador.getPartida());
    }

    // ---------- regla 2 ----------

    @Test
    void regla2MoverseEsUnPaso() {
        armar();

        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(new Posicion(2, 3), posicionHeroe());
        assertEquals(1, partida.pasoActual());
    }

    @Test
    void regla2EsperarEsUnPasoQueNoMueveNiCuestaEnergia() {
        armar();

        administrador.jugar(Comando.esperar());

        assertEquals(ENTRADA, posicionHeroe());
        assertEquals(1, partida.pasoActual());
        assertEquals(100, heroe.getEnergia());
    }

    @Test
    void regla2UsarAlgoQueNoEstaEnLaMochilaEsInvalidoYNoCuentaComoPaso() {
        armar();

        assertThrows(IllegalArgumentException.class, () -> administrador.jugar(Comando.usar("llave")));
        assertEquals(0, partida.pasoActual());
    }

    @Test
    void guardarYSalirNoSonJugadas() {
        armar();

        assertThrows(IllegalArgumentException.class, () -> administrador.jugar(Comando.guardar()));
        assertThrows(IllegalArgumentException.class, () -> administrador.jugar(Comando.salir()));
        assertEquals(0, partida.pasoActual());
    }

    // ---------- regla 3 ----------

    @Test
    void regla3CadaTerrenoCuestaLoSuyo() {
        armar();

        administrador.jugar(Comando.mover(Direccion.DERECHA));   // piso: 1
        assertEquals(99, heroe.getEnergia());
        administrador.jugar(Comando.mover(Direccion.DERECHA));   // agua: 3
        assertEquals(96, heroe.getEnergia());
        administrador.jugar(Comando.mover(Direccion.DERECHA));   // lava: 8
        assertEquals(88, heroe.getEnergia());
    }

    @Test
    void regla3LaParedNoSePisaNiCuentaComoPaso() {
        armar();

        assertThrows(IllegalArgumentException.class, () -> administrador.jugar(Comando.mover(Direccion.ARRIBA)));

        assertEquals(ENTRADA, posicionHeroe());
        assertEquals(100, heroe.getEnergia());
        assertEquals(0, partida.pasoActual());
        assertEquals(0, partida.getCantidadDeJugadas());
    }

    @Test
    void salirseDeLaGrillaTambienEsInvalido() {
        heroe = new Heroe("Mili", 100);
        plano = planoDesde(new String[]{"S.", ".."});
        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}}, new Ubicacion(0, 0, new Posicion(1, 1)));
        partida = PartidaDeMazmorra.nueva(heroe, Dificultad.FACIL, mazmorra,
                new Ubicacion(0, 0, new Posicion(1, 2)), new Mochila(), new Random(1));
        administrador = new AdministradorDePartidaDeMazmorra(partida);

        assertThrows(IllegalArgumentException.class, () -> administrador.jugar(Comando.mover(Direccion.ARRIBA)));
        assertThrows(IllegalArgumentException.class, () -> administrador.jugar(Comando.mover(Direccion.DERECHA)));
        assertEquals(0, partida.pasoActual());
    }

    @Test
    void laCeldaPisadaQuedaVisitada() {
        armar();

        administrador.jugar(Comando.mover(Direccion.ABAJO));

        assertTrue(plano.fueVisitada(new Posicion(3, 2)));
    }

    // ---------- regla 4 (lo que le toca al motor) ----------

    @Test
    void pisarUnCofreLoAbreLoCuentaYDesaparece() {
        armar();
        Posicion conCofre = new Posicion(2, 3);
        plano.cofres().poner(conCofre, new Cofre(new Puntos()));

        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(1, partida.getCofresAbiertos());
        assertNull(plano.cofres().en(conCofre));
    }

    @Test
    void abrirUnCofreAvisaQueTeniaYCuantaEnergiaCambio() {
        armar();
        plano.cofres().poner(new Posicion(2, 3), new Cofre(new Trampa(20)));

        administrador.jugar(Comando.mover(Direccion.DERECHA));   // piso: 1, trampa: 20

        assertEquals(List.of("Cofre: trampa (+100 puntos, -20 de energía)."), partida.bitacora().ultimos(1));
    }

    @Test
    void abrirUnCofreQueVaALaMochilaAvisaQueSePuedeUsar() {
        armar();
        plano.cofres().poner(new Posicion(2, 3), new Cofre(new Llave()));

        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(List.of("Cofre: llave (+100 puntos). Va a la mochila: Enter para usarlo."),
                partida.bitacora().ultimos(1));
    }

    @Test
    void usarUnObjetoAvisaCualSeUso() {
        armar();
        partida.mochila().agregar(new Llave());

        administrador.jugar(Comando.usar("LLAVE"));

        assertTrue(partida.bitacora().getMensajes().contains("Usaste: llave."));
    }

    // ---------- regla 7 ----------

    @Test
    void regla7LaAgendaCorreAlEmpezarElPasoYAntesDeMoverse() {
        armar();
        List<String> orden = new ArrayList<>();
        partida.agenda().programar(1, new Anotar(orden, () -> "agenda en " + posicionHeroe()));

        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(List.of("agenda en " + ENTRADA), orden);
    }

    @Test
    void regla7LaAgendaNoCorreAntesDeSuPasoYTambienCorreAlEsperar() {
        armar();
        List<String> orden = new ArrayList<>();
        partida.agenda().programar(2, new Anotar(orden, () -> "paso " + partida.pasoActual()));

        administrador.jugar(Comando.esperar());
        assertEquals(List.of(), orden);

        administrador.jugar(Comando.esperar());
        assertEquals(List.of("paso 2"), orden);
    }

    // ---------- efecto que vence en el medio del paso ----------

    private static final int PENALIDAD = AdministradorDePartidaDeMazmorra.PENALIDAD_POR_QUEDAR_EN_LA_PARED;

    @Test
    void siElEscaladorVenceAlEntrarAUnaParedBajaAlPisoMasCercanoYPierdeEnergia() {
        armar();
        Efecto escalador = new Escalador();
        heroe.agregarEfecto(escalador);
        partida.agenda().programar(1, new QuitarEfectoDePrueba(escalador));

        administrador.jugar(Comando.mover(Direccion.ARRIBA));   // (1, 2) es pared; el efecto vence al empezar el paso

        assertEquals(ENTRADA, posicionHeroe());   // el piso más cercano a (1, 2) es (2, 2)
        assertEquals(1, partida.pasoActual());
        assertEquals(100 - 1 - PENALIDAD, heroe.getEnergia());
    }

    @Test
    void siElEscaladorVenceMientrasEsperaArribaDeUnaParedBajaYPierdeEnergia() {
        armar();
        Efecto escalador = new Escalador();
        heroe.agregarEfecto(escalador);
        administrador.jugar(Comando.mover(Direccion.ABAJO));     // (3, 2)
        administrador.jugar(Comando.mover(Direccion.DERECHA));   // (3, 3) es pared
        assertEquals(new Posicion(3, 3), posicionHeroe());
        partida.agenda().programar(3, new QuitarEfectoDePrueba(escalador));

        administrador.jugar(Comando.esperar());

        assertEquals(new Posicion(2, 3), posicionHeroe());   // arriba es lo más cercano
        assertEquals(98 - PENALIDAD, heroe.getEnergia());
        assertTrue(partida.bitacora().getMensajes().get(0).contains("pared"));
    }

    @Test
    void siSeBajaDeLaParedEnElPasoQueVenceNoPierdeEnergia() {
        armar();
        Efecto escalador = new Escalador();
        heroe.agregarEfecto(escalador);
        administrador.jugar(Comando.mover(Direccion.ABAJO));     // (3, 2)
        administrador.jugar(Comando.mover(Direccion.DERECHA));   // (3, 3) es pared
        partida.agenda().programar(3, new QuitarEfectoDePrueba(escalador));
        assertEquals(1, partida.pasosRestantes(escalador));    // el próximo paso ya es sin el efecto

        administrador.jugar(Comando.mover(Direccion.ARRIBA));   // (2, 3) es piso

        assertEquals(new Posicion(2, 3), posicionHeroe());
        assertEquals(97, heroe.getEnergia());   // solo los 3 pasos de piso
        assertTrue(partida.bitacora().estaVacia());
    }

    @Test
    void losPasosDelEfectoSeCuentanHagaLoQueHagaElHeroe() {
        armar();
        Efecto escalador = new Escalador();
        heroe.agregarEfecto(escalador);
        partida.agenda().programar(4, new QuitarEfectoDePrueba(escalador));
        assertEquals(4, partida.pasosRestantes(escalador));

        administrador.jugar(Comando.mover(Direccion.DERECHA));   // piso
        administrador.jugar(Comando.mover(Direccion.DERECHA));   // agua
        administrador.jugar(Comando.esperar());

        assertEquals(1, partida.pasosRestantes(escalador));
        administrador.jugar(Comando.esperar());
        assertFalse(heroe.atraviesaParedes());   // ya se le quitó
    }

    // ---------- regla 8 ----------

    @Test
    void regla8CadaPasoQuedaEnElHistorialYNoSeDeshace() {
        armar();

        administrador.jugar(Comando.mover(Direccion.DERECHA));
        administrador.jugar(Comando.mover(Direccion.IZQUIERDA));

        assertEquals(ENTRADA, posicionHeroe());   // volver es otro paso, no deshacer
        assertEquals(2, partida.getCantidadDeJugadas());
        assertEquals(2, partida.pasoActual());
        assertEquals(98, heroe.getEnergia());
    }

    // ---------- regla 9 ----------

    @Test
    void regla9PisarLaSalidaGanaLaPartida() {
        armar();

        administrador.jugar(Comando.mover(Direccion.DERECHA));
        administrador.jugar(Comando.mover(Direccion.DERECHA));
        administrador.jugar(Comando.mover(Direccion.ABAJO));
        administrador.jugar(Comando.mover(Direccion.DERECHA));   // salida

        assertEquals(EstadoDePartida.GANADA, partida.getEstado());
        assertSame(heroe, partida.getGanador());
    }

    @Test
    void regla9QuedarseSinEnergiaPierdeLaPartida() {
        armar();
        heroe.gastarEnergia(99);

        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(EstadoDePartida.PERDIDA, partida.getEstado());
    }

    @Test
    void regla9ConLaPartidaTerminadaNoSePuedeSeguirJugando() {
        armar();
        heroe.gastarEnergia(99);
        administrador.jugar(Comando.esperar());   // esperar no gasta: sigue en curso
        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertThrows(IllegalStateException.class, () -> administrador.jugar(Comando.esperar()));
    }

    @Test
    void regla9ElPuntajeEsCofresPor100MasEnergiaPor2MenosPasos() {
        armar();
        plano.cofres().poner(new Posicion(2, 3), new Cofre(new Puntos()));

        administrador.jugar(Comando.mover(Direccion.DERECHA));   // piso + cofre
        administrador.jugar(Comando.esperar());

        assertEquals(new Puntaje(1, 99, 2), partida.puntaje());
        assertEquals(100 + 99 * 2, partida.puntaje().total());
    }

    // ---------- monstruos (lo que le toca al motor) ----------

    @Test
    void losMonstruosSeMuevenDespuesDelHeroe() {
        armar();
        Perseguidor monstruo = new Perseguidor();
        plano.monstruos().agregar(monstruo, new Posicion(3, 4));

        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(new Posicion(2, 3), monstruo.vioAlHeroeEn);   // ya se había movido
    }

    @Test
    void siElHeroePisaUnMonstruoSeEncuentranYElMonstruoVuelveAlInicio() {
        armar();
        Golpeador monstruo = new Golpeador(plano);
        plano.monstruos().agregar(monstruo, new Posicion(2, 3));

        administrador.jugar(Comando.mover(Direccion.DERECHA));

        assertEquals(70 - 1, heroe.getEnergia());
        assertEquals(1, monstruo.golpes);
    }

    @Test
    void siElHeroeLlegaALaSalidaLosMonstruosYaNoSeMueven() {
        armar();
        Perseguidor monstruo = new Perseguidor();
        plano.monstruos().agregar(monstruo, new Posicion(3, 4));
        administrador.jugar(Comando.mover(Direccion.DERECHA));
        administrador.jugar(Comando.mover(Direccion.DERECHA));
        administrador.jugar(Comando.mover(Direccion.ABAJO));
        int movimientosAntes = monstruo.movimientos;

        administrador.jugar(Comando.mover(Direccion.DERECHA));   // salida

        assertEquals(movimientosAntes, monstruo.movimientos);
    }

    @Test
    void rechazaPartidaNull() {
        assertThrows(IllegalArgumentException.class, () -> new AdministradorDePartidaDeMazmorra(null));
    }

    // ---------- ayudas ----------

    private static Plano planoDesde(String[] filas) {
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
            case '~' -> new Agua(3);
            case '^' -> new Lava(8);
            case 'S' -> new Salida(1);
            default -> new Piso(1);
        };
    }

    private record Anotar(List<String> donde, java.util.function.Supplier<String> que) implements ProgramableEnLaMazmorra {
        @Override
        public void ejecutar(ContextoDeJuego contexto) {
            donde.add(que.get());
        }

        @Override
        public String tipo() {
            return "ANOTAR";
        }

        /** Acción de prueba: no se guarda. */
        @Override
        public Optional<Referencia> referencia(Heroe heroe, Mazmorra mazmorra) {
            return Optional.empty();
        }
    }

    private static class Escalador extends Efecto {
        @Override
        public String tipo() {
            return "ESCALADOR_DE_PRUEBA";
        }

        @Override
        public boolean atraviesaParedes() {
            return true;
        }
    }

    private record QuitarEfectoDePrueba(Efecto efecto) implements ProgramableEnLaMazmorra {
        @Override
        public void ejecutar(ContextoDeJuego contexto) {
            contexto.heroe().quitarEfecto(efecto);
        }

        @Override
        public String tipo() {
            return "QUITAR_DE_PRUEBA";
        }

        /** Acción de prueba: no se guarda. */
        @Override
        public Optional<Referencia> referencia(Heroe heroe, Mazmorra mazmorra) {
            return Optional.empty();
        }

        @Override
        public boolean quitaElEfecto(Efecto otro) {
            return efecto == otro;
        }
    }

    /** Se queda quieto y anota dónde estaba el héroe cuando le tocó moverse. */
    private static class Perseguidor extends Monstruo {
        private Posicion vioAlHeroeEn;
        private int movimientos;

        @Override
        protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
            vioAlHeroeEn = heroe;
            movimientos++;
            return plano.monstruos().posicionDe(this);
        }

        @Override
        protected void alAlcanzarAlHeroe(ContextoDeJuego ctx) {
        }

        @Override
        public String tipo() {
            return "PERSEGUIDOR";
        }
    }

    /** Siempre va a (3, 2); si lo alcanzan, pega 30 y vuelve al inicio. */
    private static class Golpeador extends Monstruo {
        private final Plano plano;
        private int golpes;

        Golpeador(Plano plano) {
            this.plano = plano;
        }

        @Override
        protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
            return new Posicion(3, 2);
        }

        @Override
        protected void alAlcanzarAlHeroe(ContextoDeJuego ctx) {
            golpes++;
            ctx.heroe().recibirGolpe(30);
            plano.monstruos().devolverAlInicio(this);
        }

        @Override
        public String tipo() {
            return "GOLPEADOR";
        }
    }
}
