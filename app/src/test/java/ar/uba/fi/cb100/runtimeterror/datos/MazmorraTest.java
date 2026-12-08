package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MazmorraTest {
    @Test
    void obtienePlanosPorTableroYPisoYPorUbicacion() {
        Plano primero = plano(0, 0);
        Plano segundo = plano(0, 1);
        Plano[][] planos = {{primero, segundo}};
        Mazmorra mazmorra = new Mazmorra(
                planos,
                new Ubicacion(0, 0, new Posicion(1, 1)));

        assertSame(primero, mazmorra.plano(0, 0));
        assertSame(segundo, mazmorra.planoDe(
                new Ubicacion(0, 1, new Posicion(2, 2))));
    }

    @Test
    void devuelveLaSalidaYTodosLosPlanosEnOrdenSinPermitirModificaciones() {
        Plano primero = plano(0, 0);
        Plano segundo = plano(0, 1);
        Plano tercero = plano(1, 0);
        Ubicacion salida = new Ubicacion(1, 0, new Posicion(2, 2));
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{primero, segundo}, {tercero, plano(1, 1)}},
                salida);

        assertEquals(salida, mazmorra.getSalida());
        assertEquals(List.of(primero, segundo, tercero, mazmorra.plano(1, 1)),
                mazmorra.todosLosPlanos());
        assertThrows(UnsupportedOperationException.class,
                () -> mazmorra.todosLosPlanos().clear());
    }

    @Test
    void admiteTablerosConDistintaCantidadDePisos() {
        Plano primerPiso = plano(0, 0);
        Plano segundoTablero = plano(1, 0);
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{primerPiso, plano(0, 1)}, {segundoTablero}},
                new Ubicacion(1, 0, new Posicion(1, 1)));

        assertEquals(2, mazmorra.getCantidadDeTableros());
        assertEquals(2, mazmorra.getCantidadDePisos(0));
        assertEquals(1, mazmorra.getCantidadDePisos(1));
        assertThrows(IndexOutOfBoundsException.class,
                () -> mazmorra.getCantidadDePisos(-1));
        assertThrows(IndexOutOfBoundsException.class,
                () -> mazmorra.getCantidadDePisos(2));
        assertSame(primerPiso, mazmorra.plano(0, 0));
        assertSame(segundoTablero, mazmorra.plano(1, 0));
    }

    @Test
    void agregaConexionesDirigidasYDevuelveUnaListaNoModificable() {
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{plano(0, 0)}, {plano(1, 0)}},
                new Ubicacion(0, 0, new Posicion(1, 1)));
        Conexion ida = new Conexion(
                new Ubicacion(0, 0, new Posicion(1, 2)),
                new Ubicacion(1, 0, new Posicion(2, 1)));
        Conexion vuelta = new Conexion(ida.destino(), ida.origen());

        mazmorra.agregarConexion(ida);
        mazmorra.agregarConexion(vuelta);

        assertEquals(List.of(ida, vuelta), mazmorra.getConexiones());
        assertThrows(UnsupportedOperationException.class,
                () -> mazmorra.getConexiones().clear());
    }

    @Test
    void agregarConexionRechazaNulosOUbicacionesFueraDeLaMazmorra() {
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{plano(0, 0)}},
                new Ubicacion(0, 0, new Posicion(1, 1)));

        assertThrows(IllegalArgumentException.class, () -> mazmorra.agregarConexion(null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> mazmorra.agregarConexion(new Conexion(
                        new Ubicacion(0, 0, new Posicion(1, 1)),
                        new Ubicacion(1, 0, new Posicion(1, 1)))));
        assertThrows(IndexOutOfBoundsException.class,
                () -> mazmorra.agregarConexion(new Conexion(
                        new Ubicacion(0, 0, new Posicion(1, 1)),
                        new Ubicacion(0, 0, new Posicion(3, 1)))));
    }

    @Test
    void esAlcanzableRechazaNulosOUbicacionesFueraDeLaMazmorra() {
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{plano(0, 0)}},
                new Ubicacion(0, 0, new Posicion(1, 1)));
        Ubicacion desde = new Ubicacion(0, 0, new Posicion(1, 1));
        Ubicacion hasta = new Ubicacion(0, 0, new Posicion(2, 2));

        assertThrows(IllegalArgumentException.class,
                () -> mazmorra.esAlcanzable(null, hasta));
        assertThrows(IndexOutOfBoundsException.class,
                () -> mazmorra.esAlcanzable(
                        desde, new Ubicacion(1, 0, new Posicion(1, 1))));
    }

    @Test
    void esAlcanzableBuscaUnCaminoDentroDelPlanoEvitandoParedes() {
        Plano plano = new Plano(2, 3, 0, 0, new Posicion(1, 1));
        plano.poner(new Posicion(1, 1), new Piso(1));
        plano.poner(new Posicion(1, 2), new Pared(1));
        plano.poner(new Posicion(1, 3), new Piso(1));
        plano.poner(new Posicion(2, 1), new Piso(1));
        plano.poner(new Posicion(2, 2), new Piso(1));
        plano.poner(new Posicion(2, 3), new Piso(1));
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{plano}},
                new Ubicacion(0, 0, new Posicion(1, 3)));

        assertTrue(mazmorra.esAlcanzable(
                new Ubicacion(0, 0, new Posicion(1, 1)),
                new Ubicacion(0, 0, new Posicion(1, 3))));
    }

    @Test
    void esAlcanzableNoAtraviesaParedes() {
        Plano plano = new Plano(1, 3, 0, 0, new Posicion(1, 1));
        plano.poner(new Posicion(1, 1), new Piso(1));
        plano.poner(new Posicion(1, 2), new Pared(1));
        plano.poner(new Posicion(1, 3), new Piso(1));
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{plano}},
                new Ubicacion(0, 0, new Posicion(1, 3)));

        assertFalse(mazmorra.esAlcanzable(
                new Ubicacion(0, 0, new Posicion(1, 1)),
                new Ubicacion(0, 0, new Posicion(1, 3))));
    }

    @Test
    void esAlcanzableCruzaConexionesSoloEnElSentidoDefinido() {
        Plano primero = new Plano(1, 2, 0, 0, new Posicion(1, 1));
        Plano segundo = new Plano(1, 2, 1, 0, new Posicion(1, 1));
        primero.poner(new Posicion(1, 1), new Piso(1));
        primero.poner(new Posicion(1, 2), new Piso(1));
        segundo.poner(new Posicion(1, 1), new Piso(1));
        segundo.poner(new Posicion(1, 2), new Piso(1));
        Ubicacion origen = new Ubicacion(0, 0, new Posicion(1, 2));
        Ubicacion destino = new Ubicacion(1, 0, new Posicion(1, 1));
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{primero}, {segundo}}, destino);
        mazmorra.agregarConexion(new Conexion(origen, destino));
        Ubicacion inicio = new Ubicacion(0, 0, new Posicion(1, 1));
        Ubicacion finalEnSegundo = new Ubicacion(1, 0, new Posicion(1, 2));

        assertTrue(mazmorra.esAlcanzable(inicio, finalEnSegundo));
        assertFalse(mazmorra.esAlcanzable(finalEnSegundo, inicio));
    }

    @Test
    void rechazaMatrizDePlanosVaciaOVaciaPorTablero() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mazmorra(new Plano[0][0],
                        new Ubicacion(0, 0, new Posicion(1, 1))));
        assertThrows(IllegalArgumentException.class,
                () -> new Mazmorra(new Plano[][]{null},
                        new Ubicacion(0, 0, new Posicion(1, 1))));
        assertThrows(IllegalArgumentException.class,
                () -> new Mazmorra(new Plano[][]{{plano(0, 0)}, {}},
                        new Ubicacion(0, 0, new Posicion(1, 1))));
        assertThrows(IllegalArgumentException.class,
                () -> new Mazmorra(null, new Ubicacion(0, 0, new Posicion(1, 1))));
        assertThrows(IllegalArgumentException.class,
                () -> new Mazmorra(new Plano[][]{{null}},
                        new Ubicacion(0, 0, new Posicion(1, 1))));
    }

    @Test
    void rechazaPlanosEnIndicesIncorrectosYSalidaInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> new Mazmorra(new Plano[][]{{plano(0, 1)}},
                        new Ubicacion(0, 0, new Posicion(1, 1))));

        Plano[][] planos = {{plano(0, 0)}};
        assertThrows(IllegalArgumentException.class, () -> new Mazmorra(planos, null));
        assertThrows(IndexOutOfBoundsException.class,
                () -> new Mazmorra(planos,
                        new Ubicacion(0, 0, new Posicion(3, 1))));
        assertThrows(IndexOutOfBoundsException.class,
                () -> new Mazmorra(planos,
                        new Ubicacion(1, 0, new Posicion(1, 1))));
    }

    @Test
    void rechazaIndicesDePlanoInexistentes() {
        Mazmorra mazmorra = new Mazmorra(
                new Plano[][]{{plano(0, 0)}},
                new Ubicacion(0, 0, new Posicion(1, 1)));

        assertThrows(IndexOutOfBoundsException.class, () -> mazmorra.plano(-1, 0));
        assertThrows(IndexOutOfBoundsException.class, () -> mazmorra.plano(0, 1));
        assertThrows(IllegalArgumentException.class, () -> mazmorra.planoDe(null));
    }

    private Plano plano(int tablero, int piso) {
        return new Plano(2, 2, tablero, piso, new Posicion(1, 1));
    }
}
