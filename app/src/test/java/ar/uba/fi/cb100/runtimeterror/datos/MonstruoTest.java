package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonstruoTest {

    @Test
    void comienzaDespierto() {
        Monstruo monstruo = new MonstruoDePrueba();

        assertFalse(monstruo.estaDormido());
    }

    @Test
    void porDefectoUnMonstruoNoTieneEstadoPropio() {
        Monstruo monstruo = new MonstruoDePrueba();

        monstruo.restaurarEstadoPropio(Map.of("esperandoProximidad", "true"));   // por defecto no hace nada

        assertTrue(monstruo.estadoPropio().isEmpty());
    }

    @Test
    void dormirCambiaElEstado() {
        Monstruo monstruo = new MonstruoDePrueba();

        monstruo.dormir();

        assertTrue(monstruo.estaDormido());
    }

    @Test
    void despertarCambiaElEstado() {
        Monstruo monstruo = new MonstruoDePrueba();
        monstruo.dormir();

        monstruo.despertar();

        assertFalse(monstruo.estaDormido());
    }

    @Test
    void dormirYDespertarSonIdempotentes() {
        Monstruo monstruo = new MonstruoDePrueba();

        monstruo.dormir();
        monstruo.dormir();
        assertTrue(monstruo.estaDormido());

        monstruo.despertar();
        monstruo.despertar();
        assertFalse(monstruo.estaDormido());
    }

    @Test
    void noAtacaDosVecesEnElMismoPaso() {
        Posicion inicial = new Posicion(1, 1);

        Plano plano = new Plano(2, 2, 0, 0, inicial);
        plano.poner(inicial, new Piso(1));

        MonstruoDePrueba monstruo = new MonstruoDePrueba();
        plano.monstruos().agregar(monstruo, inicial);

        ContextoDePrueba ctx = new ContextoDePrueba(plano, inicial);

        // El heroe pisa la posicion inicial del monstruo.
        monstruo.encontrarseConHeroe(ctx);

        // El monstruo regresa al inicio, donde sigue el heroe.
        plano.monstruos().devolverAlInicio(monstruo);

        // El monstruo actua durante el mismo paso.
        monstruo.actuar(ctx);

        assertEquals(1, monstruo.cantidadEncuentros());
    }

    @Test
    void puedeVolverAAtacarEnElSiguientePaso() {
        Posicion posicion = new Posicion(1, 1);
        Plano plano = new Plano(2, 2, 0, 0, posicion);

        MonstruoDePrueba monstruo = new MonstruoDePrueba();
        ContextoDePrueba ctx = new ContextoDePrueba(plano, posicion);

        monstruo.encontrarseConHeroe(ctx);
        monstruo.encontrarseConHeroe(ctx);

        assertEquals(1, monstruo.cantidadEncuentros());

        ctx.avanzarPaso();

        monstruo.encontrarseConHeroe(ctx);

        assertEquals(2, monstruo.cantidadEncuentros());
    }

    @Test
    void distintosMonstruosPuedenAtacarEnElMismoPaso() {
        Posicion posicion = new Posicion(1, 1);
        Plano plano = new Plano(2, 2, 0, 0, posicion);

        MonstruoDePrueba primero = new MonstruoDePrueba();
        MonstruoDePrueba segundo = new MonstruoDePrueba();

        ContextoDePrueba ctx = new ContextoDePrueba(plano, posicion);

        primero.encontrarseConHeroe(ctx);
        segundo.encontrarseConHeroe(ctx);

        assertEquals(1, primero.cantidadEncuentros());
        assertEquals(1, segundo.cantidadEncuentros());
    }

    @Test
    void ejecutaPreparacionAunqueEsteDormido() {
        Posicion inicial = new Posicion(1, 1);
        Plano plano = new Plano(2, 2, 0, 0, inicial);

        MonstruoDePrueba monstruo = new MonstruoDePrueba();
        monstruo.dormir();

        ContextoDePrueba ctx = new ContextoDePrueba(plano, inicial);

        monstruo.actuar(ctx);

        assertEquals(1, monstruo.cantidadPreparaciones());
        assertEquals(0, monstruo.cantidadEncuentros());
        assertTrue(monstruo.estaDormido());
    }

    @Test
    void noAtacaAlHeroeMientrasEstaDormido() {
        Posicion inicial = new Posicion(1, 1);
        Plano plano = new Plano(2, 2, 0, 0, inicial);

        MonstruoDePrueba monstruo = new MonstruoDePrueba();
        monstruo.dormir();

        ContextoDePrueba ctx = new ContextoDePrueba(plano, inicial);

        monstruo.encontrarseConHeroe(ctx);

        assertEquals(0, monstruo.cantidadEncuentros());
    }

    @Test
    void restauraElSuenoNatural() {
        Monstruo monstruo = new MonstruoDePrueba();

        monstruo.restaurarEstadoDeSueno(true, 0);

        assertTrue(monstruo.estaDormidoNaturalmente());
        assertTrue(monstruo.estaDormido());
        assertEquals(0, monstruo.cantidadSuspensionesTemporales());
    }

    @Test
    void restauraLasSuspensionesTemporales() {
        Monstruo monstruo = new MonstruoDePrueba();

        monstruo.restaurarEstadoDeSueno(false, 2);

        assertFalse(monstruo.estaDormidoNaturalmente());
        assertEquals(2, monstruo.cantidadSuspensionesTemporales());
        assertTrue(monstruo.estaDormido());
    }

    @Test
    void despiertaAlFinalizarLaUltimaSuspensionRestaurada() {
        Monstruo monstruo = new MonstruoDePrueba();

        monstruo.restaurarEstadoDeSueno(false, 2);

        monstruo.finalizarSuenoTemporal();

        assertTrue(monstruo.estaDormido());
        assertEquals(1, monstruo.cantidadSuspensionesTemporales());

        monstruo.finalizarSuenoTemporal();

        assertFalse(monstruo.estaDormido());
        assertEquals(0, monstruo.cantidadSuspensionesTemporales());
    }

    @Test
    void rechazaSuspensionesNegativasAlRestaurar() {
        Monstruo monstruo = new MonstruoDePrueba();

        assertThrows(
                IllegalArgumentException.class,
                () -> monstruo.restaurarEstadoDeSueno(false, -1)
        );
    }

    private static class MonstruoDePrueba extends Monstruo {

        private int cantidadEncuentros;
        private int cantidadPreparaciones;

        @Override
        protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
            return heroe;
        }

        @Override
        protected void alAlcanzarAlHeroe(ContextoDeJuego ctx) {
            cantidadEncuentros++;
        }

        @Override
        public String tipo() {
            return "PRUEBA";
        }

        public int cantidadEncuentros() {
            return cantidadEncuentros;
        }

        @Override
        protected void antesDeActuar(ContextoDeJuego ctx) {
            cantidadPreparaciones++;
        }

        public int cantidadPreparaciones() {
            return cantidadPreparaciones;
        }
    }

    private static class ContextoDePrueba implements ContextoDeJuego {

        private final Plano plano;
        private final Ubicacion ubicacionHeroe;
        private int pasoActual = 1;

        public ContextoDePrueba(Plano plano, Posicion heroe) {
            this.plano = plano;
            this.ubicacionHeroe = new Ubicacion(0, 0, heroe);
        }

        public void avanzarPaso() {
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
        public Heroe heroe() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Mochila mochila() {
            throw new UnsupportedOperationException();
        }

        @Override
        public AgendaDeMazmorra agenda() {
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
