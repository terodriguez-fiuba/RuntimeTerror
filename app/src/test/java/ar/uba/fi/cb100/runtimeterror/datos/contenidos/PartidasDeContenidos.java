package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import java.util.Random;

/**
 * Arma planos y partidas pequeñas para probar los contenidos con el motor real.
 * Cada llamada crea objetos nuevos, para que una prueba no cambie el estado de otra.
 */
public final class PartidasDeContenidos {
    private PartidasDeContenidos() { }

    /**
     * Pre: tablero y piso son mayores o iguales a 0.
     * Post: devuelve un plano de 5 por 5, con entrada en (3, 3) y piso de costo 1
     *       en todas sus celdas. Empieza sin cofres ni monstruos.
     */
    public static Plano plano(int tablero, int piso) {
        Plano plano = new Plano(5, 5, tablero, piso, new Posicion(3, 3));
        for (int fila = 1; fila <= 5; fila++) {
            for (int columna = 1; columna <= 5; columna++) {
                plano.poner(new Posicion(fila, columna), new Piso(1));
            }
        }
        return plano;
    }

    /**
     * Post: devuelve una partida Fácil con un plano, energía 100, mochila vacía,
     *       inicio en (3, 3) y salida en (5, 5). La semilla es siempre la misma.
     */
    public static PartidaDeMazmorra partida() {
        Plano plano = plano(0, 0);
        return partida(new Plano[][]{{plano}}, plano.ubicacionDe(new Posicion(5, 5)),
                plano.ubicacionDe(plano.getEntrada()));
    }

    /**
     * Pre: planos, salida e inicio no son null; los planos tienen sus índices
     *      correctos y ambas ubicaciones están dentro de ellos.
     * Post: devuelve una partida Fácil nueva con esos planos y ubicaciones,
     *       energía 100, mochila vacía y Random con semilla 1234.
     */
    public static PartidaDeMazmorra partida(Plano[][] planos, Ubicacion salida, Ubicacion inicio) {
        return PartidaDeMazmorra.nueva(new Heroe("Manu", 100), Dificultad.FACIL,
                new Mazmorra(planos, salida), inicio, new Mochila(), new Random(1234));
    }
}
