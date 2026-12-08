package ar.uba.fi.cb100.runtimeterror.datos;

import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MochilaTest {

    @Test
    void elConstructorSinArgumentosCreaUnaMochilaVacia() {
        Mochila mochila = new Mochila();

        assertTrue(mochila.estaVacia());
        assertTrue(mochila.ids().isEmpty());
        assertEquals(0, mochila.cantidad("LLAVE"));
        assertFalse(mochila.tiene("LLAVE"));
        assertFalse(mochila.contiene("LLAVE"));
    }

    @Test
    void agregarGuardaElObjetoConUnaUnidad() {
        Mochila mochila = new Mochila();
        UsableDePrueba llave = new UsableDePrueba("LLAVE");

        mochila.agregar(llave);

        assertFalse(mochila.estaVacia());
        assertTrue(mochila.tiene("LLAVE"));
        assertEquals(1, mochila.cantidad("LLAVE"));
        assertEquals(List.of("LLAVE"), mochila.ids());
    }

    @Test
    void agregarElMismoIdSumaCantidadesSinDuplicarloEnIds() {
        Mochila mochila = new Mochila();
        UsableDePrueba llave = new UsableDePrueba("LLAVE");

        mochila.agregar(llave);
        mochila.agregar(llave);
        mochila.agregar(llave);

        assertEquals(3, mochila.cantidad("LLAVE"));
        assertEquals(List.of("LLAVE"), mochila.ids());
    }

    @Test
    void mantieneUnEjemplarPorIdSinReemplazarloAlSumarCantidades() {
        Mochila mochila = new Mochila();
        UsableDePrueba primerEjemplar = new UsableDePrueba("LLAVE");
        mochila.agregar(primerEjemplar);
        mochila.agregar(new UsableDePrueba("LLAVE"));

        assertSame(primerEjemplar, mochila.sacar("LLAVE"));
        assertSame(primerEjemplar, mochila.sacar("LLAVE"));
        assertTrue(mochila.estaVacia());
    }

    @Test
    void losDistintosIdsMantienenSusCantidadesSeparadas() {
        Mochila mochila = new Mochila();
        mochila.agregar(new UsableDePrueba("LLAVE"));
        mochila.agregar(new UsableDePrueba("ESCUDO"));
        mochila.agregar(new UsableDePrueba("ESCUDO"));

        assertEquals(1, mochila.cantidad("LLAVE"));
        assertEquals(2, mochila.cantidad("ESCUDO"));
        assertEquals(0, mochila.cantidad("SOMNIFERO"));
    }

    @Test
    void tieneYContieneConsultanLaMismaDisponibilidad() {
        Mochila mochila = new Mochila();
        mochila.agregar(new UsableDePrueba("LLAVE"));

        assertTrue(mochila.tiene("LLAVE"));
        assertTrue(mochila.contiene("LLAVE"));
        mochila.sacar("LLAVE");
        assertFalse(mochila.tiene("LLAVE"));
        assertFalse(mochila.contiene("LLAVE"));
    }

    @Test
    void sacarRetiraSoloUnaUnidadYDevuelveElObjeto() {
        Mochila mochila = new Mochila();
        UsableDePrueba llave = new UsableDePrueba("LLAVE");
        mochila.agregar(llave);
        mochila.agregar(llave);

        assertSame(llave, mochila.sacar("LLAVE"));

        assertEquals(1, mochila.cantidad("LLAVE"));
        assertTrue(mochila.tiene("LLAVE"));
        assertFalse(mochila.estaVacia());
    }

    @Test
    void sacarLaUltimaUnidadEliminaElId() {
        Mochila mochila = new Mochila();
        UsableDePrueba llave = new UsableDePrueba("LLAVE");
        mochila.agregar(llave);

        assertSame(llave, mochila.sacar("LLAVE"));

        assertEquals(0, mochila.cantidad("LLAVE"));
        assertFalse(mochila.tiene("LLAVE"));
        assertTrue(mochila.ids().isEmpty());
        assertTrue(mochila.estaVacia());
    }

    @Test
    void sacarUnIdAusenteDevuelveNullSinModificarLosOtros() {
        Mochila mochila = new Mochila();
        mochila.agregar(new UsableDePrueba("ESCUDO"));

        assertNull(mochila.sacar("LLAVE"));

        assertEquals(1, mochila.cantidad("ESCUDO"));
        assertEquals(List.of("ESCUDO"), mochila.ids());
    }

    @Test
    void sacarDeUnaMochilaVaciaDevuelveNullSinCantidadesNegativas() {
        Mochila mochila = new Mochila();

        assertNull(mochila.sacar("LLAVE"));
        assertNull(mochila.sacar("LLAVE"));
        assertEquals(0, mochila.cantidad("LLAVE"));
        assertTrue(mochila.estaVacia());
    }

    @Test
    void sacarUnTipoNoEliminaLosOtrosTipos() {
        Mochila mochila = new Mochila();
        UsableDePrueba escudo = new UsableDePrueba("ESCUDO");
        mochila.agregar(new UsableDePrueba("LLAVE"));
        mochila.agregar(escudo);

        mochila.sacar("LLAVE");

        assertFalse(mochila.estaVacia());
        assertSame(escudo, mochila.sacar("ESCUDO"));
    }

    @Test
    void unIdAgotadoPuedeVolverAAgregarseConOtroEjemplar() {
        Mochila mochila = new Mochila();
        mochila.agregar(new UsableDePrueba("LLAVE"));
        mochila.sacar("LLAVE");
        UsableDePrueba nuevaLlave = new UsableDePrueba("LLAVE");

        mochila.agregar(nuevaLlave);

        assertEquals(1, mochila.cantidad("LLAVE"));
        assertSame(nuevaLlave, mochila.sacar("LLAVE"));
    }

    @Test
    void agregarYSacarNoEjecutanElObjeto() {
        Mochila mochila = new Mochila();
        UsableDePrueba llave = new UsableDePrueba("LLAVE");

        mochila.agregar(llave);
        Usable retirado = mochila.sacar("LLAVE");

        assertSame(llave, retirado);
        assertEquals(0, llave.usos);
    }

    @Test
    void idsDevuelveUnaCopiaOrdenadaSinRepetidos() {
        Mochila mochila = new Mochila();
        mochila.agregar(new UsableDePrueba("LLAVE"));
        mochila.agregar(new UsableDePrueba("ESCUDO"));
        mochila.agregar(new UsableDePrueba("ESCUDO"));
        List<String> ids = mochila.ids();

        assertEquals(List.of("ESCUDO", "LLAVE"), ids);
        ids.clear();

        assertEquals(List.of("ESCUDO", "LLAVE"), mochila.ids());
        assertTrue(mochila.tiene("LLAVE"));
        assertTrue(mochila.tiene("ESCUDO"));
    }

    @Test
    void laCopiaDeIdsNoCambiaCuandoSeModificaLaMochila() {
        Mochila mochila = new Mochila();
        mochila.agregar(new UsableDePrueba("LLAVE"));
        List<String> copia = mochila.ids();

        mochila.sacar("LLAVE");

        assertEquals(List.of("LLAVE"), copia);
        assertTrue(mochila.ids().isEmpty());
    }

    @Test
    void cadaMochilaConservaSusPropiosObjetos() {
        Mochila primera = new Mochila();
        Mochila segunda = new Mochila();

        primera.agregar(new UsableDePrueba("LLAVE"));

        assertTrue(primera.tiene("LLAVE"));
        assertFalse(segunda.tiene("LLAVE"));
        assertTrue(segunda.estaVacia());
    }

    @Test
    void losIdentificadoresDistinguenMayusculasYMinusculas() {
        Mochila mochila = new Mochila();
        mochila.agregar(new UsableDePrueba("LLAVE"));
        mochila.agregar(new UsableDePrueba("llave"));

        mochila.sacar("LLAVE");

        assertFalse(mochila.tiene("LLAVE"));
        assertTrue(mochila.tiene("llave"));
    }

    @Test
    void agregarRechazaUnObjetoNulo() {
        Mochila mochila = new Mochila();

        assertThrows(IllegalArgumentException.class, () -> mochila.agregar(null));
        assertTrue(mochila.estaVacia());
    }

    @Test
    void agregarRechazaIdsNulosOVaciosSinModificarLaMochila() {
        Mochila mochila = new Mochila();

        for (String id : new String[]{null, "", " ", "\t", "\n"}) {
            assertThrows(IllegalArgumentException.class,
                    () -> mochila.agregar(new UsableDePrueba(id)));
        }

        assertTrue(mochila.estaVacia());
        assertTrue(mochila.ids().isEmpty());
    }

    @Test
    void consultarOSacarRechazaIdsNulosOVacios() {
        Mochila mochila = new Mochila();

        for (String id : new String[]{null, "", " ", "\t", "\n"}) {
            assertThrows(IllegalArgumentException.class, () -> mochila.tiene(id));
            assertThrows(IllegalArgumentException.class, () -> mochila.contiene(id));
            assertThrows(IllegalArgumentException.class, () -> mochila.cantidad(id));
            assertThrows(IllegalArgumentException.class, () -> mochila.sacar(id));
        }

        assertTrue(mochila.estaVacia());
    }

    @Test
    void sacarAlAzarDeUnaMochilaVaciaDevuelveNullSinSortear() {
        Mochila mochila = new Mochila();
        Random random = new Random(0) {
            @Override
            public int nextInt(int limite) {
                throw new AssertionError("No debe sortear si la mochila está vacía");
            }
        };

        assertNull(mochila.sacarAlAzar(random));
        assertTrue(mochila.estaVacia());
    }

    @Test
    void sacarAlAzarRechazaUnRandomNulo() {
        Mochila mochila = new Mochila();

        assertThrows(IllegalArgumentException.class, () -> mochila.sacarAlAzar(null));
        mochila.agregar(new UsableDePrueba("LLAVE"));
        assertThrows(IllegalArgumentException.class, () -> mochila.sacarAlAzar(null));
        assertEquals(1, mochila.cantidad("LLAVE"));
    }

    @Test
    void sacarAlAzarUsaElIndiceRecibidoSobreLosIdsOrdenados() {
        Mochila mochila = new Mochila();
        UsableDePrueba llave = new UsableDePrueba("LLAVE");
        UsableDePrueba escudo = new UsableDePrueba("ESCUDO");
        mochila.agregar(llave);
        mochila.agregar(escudo);

        assertSame(escudo, mochila.sacarAlAzar(randomQueElige(0, 2)));
        assertEquals(List.of("LLAVE"), mochila.ids());
        assertSame(llave, mochila.sacarAlAzar(randomQueElige(0, 1)));
        assertTrue(mochila.estaVacia());
    }

    @Test
    void sacarAlAzarEligeEntreTiposYRetiraSoloUnaUnidad() {
        Mochila mochila = new Mochila();
        UsableDePrueba llave = new UsableDePrueba("LLAVE");
        UsableDePrueba escudo = new UsableDePrueba("ESCUDO");
        mochila.agregar(llave);
        mochila.agregar(escudo);
        mochila.agregar(escudo);

        assertSame(llave, mochila.sacarAlAzar(randomQueElige(1, 2)));

        assertEquals(0, mochila.cantidad("LLAVE"));
        assertEquals(2, mochila.cantidad("ESCUDO"));
        assertSame(escudo, mochila.sacarAlAzar(randomQueElige(0, 1)));
        assertEquals(1, mochila.cantidad("ESCUDO"));
        assertEquals(0, llave.usos);
        assertEquals(0, escudo.usos);
    }

    @Test
    void laMismaSemillaReproduceElRoboAunqueCambieElOrdenDeAgregado() {
        Mochila primera = new Mochila();
        Mochila segunda = new Mochila();
        for (String id : List.of("Aa", "BB", "LLAVE", "Aa", "BB")) {
            primera.agregar(new UsableDePrueba(id));
        }
        for (String id : List.of("BB", "Aa", "BB", "Aa", "LLAVE")) {
            segunda.agregar(new UsableDePrueba(id));
        }
        Random randomPrimero = new Random(1234);
        Random randomSegundo = new Random(1234);

        for (int i = 0; i < 5; i++) {
            assertEquals(primera.sacarAlAzar(randomPrimero).id(),
                    segunda.sacarAlAzar(randomSegundo).id());
        }

        assertTrue(primera.estaVacia());
        assertTrue(segunda.estaVacia());
    }

    private Random randomQueElige(int indice, int cantidadEsperada) {
        return new Random(0) {
            @Override
            public int nextInt(int limite) {
                assertEquals(cantidadEsperada, limite);
                return indice;
            }
        };
    }

    private static class UsableDePrueba implements Usable {
        private final String identificador;
        private int usos;

        UsableDePrueba(String identificador) {
            this.identificador = identificador;
        }

        @Override
        public void usar(ContextoDeJuego contexto) {
            usos++;
        }

        @Override
        public String id() {
            return identificador;
        }
    }
}
