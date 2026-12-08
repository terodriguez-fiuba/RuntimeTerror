
package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.EventoProgramado;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Random;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import org.junit.jupiter.api.Test;

class DormilonTest {

    private static final Posicion INICIAL = new Posicion(2, 2);

    @Test
    void comienzaDormidoEIdentificaSuTipo() {
        Dormilon monstruo = new Dormilon();

        assertTrue(monstruo.estaDormido());
        assertEquals("DORMILON", monstruo.tipo());
    }

    @Test
    void noDetectaAlHeroeSiEstaAMasDeTresCeldas() {
        Plano plano = crearPlano();
        Dormilon monstruo = agregarDormilon(plano);
        ContextoDePrueba ctx =
                new ContextoDePrueba(plano, new Posicion(2, 6));

        monstruo.actuar(ctx);

        assertTrue(monstruo.estaDormido());
        assertEquals(0, ctx.agenda().cantidad());
        assertEquals(INICIAL, plano.monstruos().posicionDe(monstruo));
    }

    @Test
    void programaDespertarCuandoElHeroeEstaATresCeldas() {
        Plano plano = crearPlano();
        Dormilon monstruo = agregarDormilon(plano);
        ContextoDePrueba ctx =
                new ContextoDePrueba(plano, new Posicion(2, 5));

        monstruo.actuar(ctx);

        assertTrue(monstruo.estaDormido());
        assertEquals(1, ctx.agenda().cantidad());

        EventoProgramado<ProgramableEnLaMazmorra> evento = ctx.agenda().getEventos().get(0);

        assertEquals(2, evento.paso());
        assertInstanceOf(DespertarMonstruo.class, evento.accion());
        assertEquals(INICIAL, plano.monstruos().posicionDe(monstruo));
    }

    @Test
    void noProgramaDosDespertaresPorLaMismaDeteccion() {
        Plano plano = crearPlano();
        Dormilon monstruo = agregarDormilon(plano);
        ContextoDePrueba ctx =
                new ContextoDePrueba(plano, new Posicion(2, 5));

        monstruo.actuar(ctx);
        monstruo.actuar(ctx);

        assertEquals(1, ctx.agenda().cantidad());
        assertTrue(monstruo.estaDormido());
    }

    @Test
    void noDespiertaAntesDelPasoProgramado() {
        Plano plano = crearPlano();
        Dormilon monstruo = agregarDormilon(plano);
        ContextoDePrueba ctx =
                new ContextoDePrueba(plano, new Posicion(2, 5));

        monstruo.actuar(ctx);

        int ejecutados = ctx.agenda().ejecutarVencidos(1, ctx);

        assertEquals(0, ejecutados);
        assertTrue(monstruo.estaDormido());
        assertEquals(1, ctx.agenda().cantidad());
    }

    @Test
    void despiertaYPersigueAlHeroeEnElPasoSiguiente() {
        Plano plano = crearPlano();
        Dormilon monstruo = agregarDormilon(plano);
        ContextoDePrueba ctx =
                new ContextoDePrueba(plano, new Posicion(2, 5));

        // Paso 1: detecta al heroe, pero no se mueve.
        monstruo.actuar(ctx);

        assertTrue(monstruo.estaDormido());
        assertEquals(INICIAL, plano.monstruos().posicionDe(monstruo));

        // Paso 2: la agenda lo despierta.
        ctx.avanzarPaso();

        int ejecutados = ctx.agenda()
                .ejecutarVencidos(ctx.pasoActual(), ctx);

        assertEquals(1, ejecutados);
        assertFalse(monstruo.estaDormido());
        assertTrue(ctx.agenda().estaVacia());

        // Durante ese paso comienza a perseguir al heroe.
        monstruo.actuar(ctx);

        assertEquals(new Posicion(2, 3),
                plano.monstruos().posicionDe(monstruo));
        assertEquals(0, ctx.agenda().cantidad());
    }


    @Test
    void alAlcanzarAlHeroeQuitaEnergiaYVuelveAlInicio() {
        Plano plano = crearPlano();
        Dormilon monstruo = agregarDormilon(plano);

        Posicion posicionHeroe = new Posicion(2, 3);

        // Simulamos que el monstruo ya desperto y alcanzo al heroe.
        monstruo.despertar();
        plano.monstruos().mover(monstruo, posicionHeroe);

        ContextoDePrueba ctx =
                new ContextoDePrueba(plano, posicionHeroe);

        monstruo.encontrarseConHeroe(ctx);

        assertEquals(70, ctx.heroe().getEnergia());
        assertEquals(INICIAL, plano.monstruos().posicionDe(monstruo));
    }


    /**
     * Crea un plano transitable para las pruebas de movimiento.
     *
     * @return plano de seis filas y seis columnas
     */
    private static Plano crearPlano() {
        Plano plano = new Plano(
                6, 6, 0, 0, new Posicion(1, 1));

        for (int fila = 1; fila <= 6; fila++) {
            for (int columna = 1; columna <= 6; columna++) {
                plano.poner(
                        new Posicion(fila, columna),
                        new Piso(1));
            }
        }

        return plano;
    }

    /**
     * Agrega un Dormilon en su posicion inicial de prueba.
     *
     * @param plano plano donde se agrega el monstruo
     * @return monstruo agregado
     */
    private static Dormilon agregarDormilon(Plano plano) {
        Dormilon monstruo = new Dormilon();
        plano.monstruos().agregar(monstruo, INICIAL);
        return monstruo;
    }

    @Test
    void restauraElEstadoDeEsperaDeProximidad() {
        Dormilon dormilon = new Dormilon();

        assertTrue(dormilon.estaEsperandoProximidad());

        dormilon.restaurarEstadoPropio(Map.of("esperandoProximidad", "false"));

        assertFalse(dormilon.estaEsperandoProximidad());

        dormilon.restaurarEstadoPropio(Map.of("esperandoProximidad", "true"));

        assertTrue(dormilon.estaEsperandoProximidad());
    }

    @Test
    void restauraUnDormilonQueYaEstaDespierto() {
        Dormilon dormilon = new Dormilon();

        dormilon.restaurarEstadoDeSueno(false, 0);
        dormilon.restaurarEstadoPropio(Map.of("esperandoProximidad", "false"));

        assertFalse(dormilon.estaDormido());
        assertFalse(dormilon.estaEsperandoProximidad());
    }

    /**
     * Contexto minimo para probar el despertar y el movimiento.
     */
    private static class ContextoDePrueba implements ContextoDeJuego {

        private final Plano plano;
        private final Ubicacion ubicacionHeroe;
        private final AgendaDeMazmorra agenda;
        private final Heroe heroe = new Heroe("Heroe de prueba", 100);

        private int pasoActual = 1;

        ContextoDePrueba(Plano plano, Posicion heroe) {
            this.plano = plano;
            this.ubicacionHeroe = new Ubicacion(0, 0, heroe);
            this.agenda = new AgendaDeMazmorra();
        }

        void avanzarPaso() {
            pasoActual++;
        }

        @Override
        public int pasoActual() {
            return pasoActual;
        }

        @Override
        public Plano planoActual() {
            return plano;
        }

        @Override
        public Ubicacion ubicacionHeroe() {
            return ubicacionHeroe;
        }

        @Override
        public AgendaDeMazmorra agenda() {
            return agenda;
        }

        @Override
        public Heroe heroe() {
            return heroe;
        }

        @Override
        public Mochila mochila() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Mazmorra mazmorra() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Bitacora bitacora() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Random random() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void moverHeroeA(Ubicacion destino) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void ganar() {
            throw new UnsupportedOperationException();
        }
    }
}
