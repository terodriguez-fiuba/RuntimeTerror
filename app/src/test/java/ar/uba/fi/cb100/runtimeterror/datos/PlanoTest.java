package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import java.util.List;
import java.util.Set;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.junit.jupiter.api.Test;

class PlanoTest {
    @Test
    void conservaLaEntradaYLaUbicacionDelPlano() {
        Posicion entrada = new Posicion(2, 3);
        Plano plano = new Plano(4, 5, 1, 2, entrada);

        assertEquals(entrada, plano.getEntrada());
        assertEquals(new Ubicacion(1, 2, new Posicion(3, 4)),
                plano.ubicacionDe(new Posicion(3, 4)));
        assertEquals(1, plano.getTablero());
        assertEquals(2, plano.getPiso());
    }

    @Test
    void elPlanoGuardaLaPosicionActualYLaInicialDeCadaMonstruo() {
        Plano plano = conPisos(new Plano(3, 3, 0, 0, new Posicion(1, 1)));
        Monstruo monstruo = monstruo();
        Posicion inicial = new Posicion(1, 2);
        Posicion destino = new Posicion(2, 2);

        plano.monstruos().agregar(monstruo, inicial);

        assertSame(monstruo, plano.monstruos().en(inicial));
        assertEquals(inicial, plano.monstruos().posicionDe(monstruo));
        assertEquals(List.of(monstruo), plano.monstruos().todos());

        plano.monstruos().mover(monstruo, destino);

        assertNull(plano.monstruos().en(inicial));
        assertSame(monstruo, plano.monstruos().en(destino));
        assertEquals(destino, plano.monstruos().posicionDe(monstruo));
        assertEquals(inicial, plano.monstruos().posicionInicialDe(monstruo));

        plano.monstruos().devolverAlInicio(monstruo);

        assertSame(monstruo, plano.monstruos().en(inicial));
        assertEquals(inicial, plano.monstruos().posicionDe(monstruo));
    }

    @Test
    void operacionesDeMonstruosRechazanNulosPosicionesInvalidasYOtrosPlanos() {
        Plano plano = conPisos(new Plano(2, 2, 0, 0, new Posicion(1, 1)));
        Monstruo monstruo = monstruo();
        Monstruo ajeno = monstruo();

        assertThrows(IllegalArgumentException.class,
                () -> plano.monstruos().agregar(null, new Posicion(1, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> plano.monstruos().agregar(monstruo, null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> plano.monstruos().agregar(monstruo, new Posicion(3, 1)));

        plano.monstruos().agregar(monstruo, new Posicion(1, 1));

        assertThrows(IllegalArgumentException.class,
                () -> plano.monstruos().agregar(monstruo, new Posicion(2, 2)));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().posicionDe(null));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().posicionDe(ajeno));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().mover(null, new Posicion(2, 2)));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().mover(monstruo, null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> plano.monstruos().mover(monstruo, new Posicion(3, 1)));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().mover(ajeno, new Posicion(2, 2)));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().devolverAlInicio(null));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().devolverAlInicio(ajeno));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().posicionInicialDe(null));
        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().posicionInicialDe(ajeno));
    }

    @Test
    void elPlanoAsociaLosCofresConPosicionesYLosQuitaPorPosicion() {
        Plano plano = conPisos(new Plano(2, 2, 0, 0, new Posicion(1, 1)));
        Cofre cofre = new Cofre(contenido());
        Posicion posicion = new Posicion(2, 1);

        plano.cofres().poner(posicion, cofre);

        assertSame(cofre, plano.cofres().en(posicion));
        assertEquals(List.of(cofre), plano.cofres().todos());

        plano.cofres().quitar(posicion);

        assertNull(plano.cofres().en(posicion));
        assertTrue(plano.cofres().todos().isEmpty());
    }

    @Test
    void operacionesDeCofresRechazanNulosYPosicionesFueraDelPlano() {
        Plano plano = new Plano(2, 2, 0, 0, new Posicion(1, 1));

        assertThrows(IllegalArgumentException.class,
                () -> plano.cofres().poner(null, new Cofre(contenido())));
        assertThrows(IllegalArgumentException.class,
                () -> plano.cofres().poner(new Posicion(1, 1), null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> plano.cofres().poner(new Posicion(3, 1), new Cofre(contenido())));
        assertThrows(IllegalArgumentException.class, () -> plano.cofres().en(null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> plano.cofres().en(new Posicion(1, 3)));
        assertThrows(IllegalArgumentException.class, () -> plano.cofres().quitar(null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> plano.cofres().quitar(new Posicion(3, 1)));
    }

    @Test
    void rechazaIndicesNegativosYUnaEntradaFueraDelTablero() {
        Posicion entrada = new Posicion(1, 1);

        assertThrows(IllegalArgumentException.class,
                () -> new Plano(4, 5, -1, 0, entrada));
        assertThrows(IllegalArgumentException.class,
                () -> new Plano(4, 5, 0, -1, entrada));
        assertThrows(IndexOutOfBoundsException.class,
                () -> new Plano(4, 5, 0, 0, new Posicion(5, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> new Plano(4, 5, 0, 0, null));
    }

    @Test
    void registraLasCeldasVisitadasYPuedeMarcarTodoElPlano() {
        Plano plano = conPisos(new Plano(2, 3, 0, 0, new Posicion(1, 1)));
        Posicion visitada = new Posicion(2, 2);

        assertFalse(plano.fueVisitada(visitada));
        plano.marcarVisitada(visitada);
        assertTrue(plano.fueVisitada(visitada));
        assertFalse(plano.fueVisitada(new Posicion(1, 1)));

        plano.marcarTodoVisitado();

        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                assertTrue(plano.fueVisitada(new Posicion(fila, columna)));
            }
        }
    }

    @Test
    void delegaElAccesoALasCeldasEnTablero() {
        Plano plano = new Plano(2, 3, 0, 0, new Posicion(1, 1));
        Posicion posicion = new Posicion(2, 3);
        CeldaDeMazmorra celda = celdaTransitable(1);

        plano.poner(posicion, celda);

        assertSame(celda, plano.celdaEn(posicion));
    }

    @Test
    void vecinosTransitablesDevuelveSoloVecinosTransitablesEnOrden() {
        Plano plano = new Plano(3, 3, 0, 0, new Posicion(1, 1));
        Posicion centro = new Posicion(2, 2);
        Posicion arriba = new Posicion(1, 2);
        Posicion abajo = new Posicion(3, 2);
        Posicion izquierda = new Posicion(2, 1);
        Posicion derecha = new Posicion(2, 3);

        plano.poner(arriba, celdaTransitable(1));
        plano.poner(abajo, celdaTransitable(1));
        plano.poner(izquierda, celdaTransitable(1));
        plano.poner(derecha, celdaNoTransitable());

        assertEquals(List.of(arriba, abajo, izquierda),
                plano.grafo().vecinosTransitables(centro));
        assertTrue(plano.grafo().vecinosTransitables(derecha).isEmpty());
    }

    @Test
    void comoGrafoUsaCeldasTransitablesYElCostoDeLaCeldaDeDestino() {
        Plano plano = new Plano(2, 2, 0, 0, new Posicion(1, 1));
        Posicion origen = new Posicion(1, 1);
        Posicion derecha = new Posicion(1, 2);
        Posicion abajo = new Posicion(2, 1);
        Posicion pared = new Posicion(2, 2);
        plano.poner(origen, celdaTransitable(2));
        plano.poner(derecha, celdaTransitable(7));
        plano.poner(abajo, celdaTransitable(3));
        plano.poner(pared, celdaNoTransitable());

        Graph<Posicion, DefaultWeightedEdge> grafo = plano.grafo().comoGrafo();

        assertEquals(Set.of(origen, derecha, abajo), grafo.vertexSet());
        assertNotNull(grafo.getEdge(origen, derecha));
        assertEquals(7.0, grafo.getEdgeWeight(grafo.getEdge(origen, derecha)));
        assertEquals(2.0, grafo.getEdgeWeight(grafo.getEdge(derecha, origen)));
        assertEquals(3.0, grafo.getEdgeWeight(grafo.getEdge(origen, abajo)));
        assertNull(grafo.getEdge(origen, pared));
    }

    @Test
    void comoGrafoReutilizaLaCacheYLaInvalidaCuandoCambiaUnaCelda() {
        Plano plano = new Plano(1, 2, 0, 0, new Posicion(1, 1));
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(1, 2);
        plano.poner(origen, celdaTransitable(1));
        plano.poner(destino, celdaTransitable(2));

        Graph<Posicion, DefaultWeightedEdge> primero = plano.grafo().comoGrafo();

        assertSame(primero, plano.grafo().comoGrafo());
        assertTrue(primero.containsVertex(destino));

        plano.poner(destino, celdaNoTransitable());
        Graph<Posicion, DefaultWeightedEdge> actualizado = plano.grafo().comoGrafo();

        assertNotSame(primero, actualizado);
        assertFalse(actualizado.containsVertex(destino));
    }

    @Test
    void rechazaPosicionesNulasOFueraDelPlanoEnSusOperaciones() {
        Plano plano = new Plano(2, 3, 0, 0, new Posicion(1, 1));

        assertThrows(IllegalArgumentException.class, () -> plano.ubicacionDe(null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> plano.ubicacionDe(new Posicion(3, 1)));
        assertThrows(IllegalArgumentException.class, () -> plano.marcarVisitada(null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> plano.fueVisitada(new Posicion(1, 4)));
    }

    @Test
    void igualdadHashcodeYToStringMantienenLaIdentidadDelPlanoYMuestranSuEstado() {
        Plano plano = conPisos(new Plano(2, 3, 0, 0, new Posicion(1, 1)));
        Plano mismoPlano = new Plano(2, 3, 0, 0, new Posicion(1, 1));
        plano.marcarVisitada(new Posicion(2, 3));

        assertEquals(plano, mismoPlano);
        assertEquals(plano.hashCode(), mismoPlano.hashCode());
        assertTrue(plano.toString().contains("entrada="));
        assertTrue(plano.toString().contains("monstruos="));
        assertTrue(plano.toString().contains("grilla="));
    }

    @Test
    void gettersDeEntidadesDevuelvenListasNoModificables() {
        Plano plano = conPisos(new Plano(2, 3, 0, 0, new Posicion(1, 1)));
        Monstruo monstruo = monstruo();
        Cofre cofre = new Cofre(contenido());
        plano.monstruos().agregar(monstruo, new Posicion(1, 2));
        plano.cofres().poner(new Posicion(2, 2), cofre);

        assertThrows(UnsupportedOperationException.class, () -> plano.monstruos().todos().clear());
        assertThrows(UnsupportedOperationException.class, () -> plano.cofres().todos().clear());
    }

    private Monstruo monstruo() {
        return new Monstruo() {
            @Override
            protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
                return heroe;
            }

            @Override
            protected void alAlcanzarAlHeroe(ContextoDeJuego contexto) {
            }

            @Override
            public String tipo() {
                return "test";
            }
        };
    }

    private Aplicable contenido() {
        return new Aplicable() {
            @Override
            public void aplicar(ContextoDeJuego contexto) {
            }

            @Override
            public String tipo() {
                return "test";
            }
        };
    }

    /** Las celdas de arriba van adentro de una celda: el plano necesita sus celdas antes de los monstruos y cofres. */
    private Plano conPisos(Plano plano) {
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                plano.poner(new Posicion(fila, columna), celdaTransitable(1));
            }
        }
        return plano;
    }

    /** Una celda que deja pasar a todos, con ese costo (como un piso). */
    private CeldaDeMazmorra celdaTransitable(int costo) {
        return new CeldaDeMazmorra(costo) {
            @Override
            public boolean admite(CeldeableDeMazmorra quien) {
                return true;
            }

            @Override
            public char simbolo() {
                return '.';
            }
        };
    }

    /** Una celda que no deja pasar a nadie (como una pared sin Escalador). */
    private CeldaDeMazmorra celdaNoTransitable() {
        return new CeldaDeMazmorra(0) {
            @Override
            public boolean admite(CeldeableDeMazmorra quien) {
                return false;
            }

            @Override
            public char simbolo() {
                return '#';
            }
        };
    }
}
