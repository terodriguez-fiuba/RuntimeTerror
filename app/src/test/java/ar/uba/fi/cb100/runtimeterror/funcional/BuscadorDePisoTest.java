package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Pared;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import org.junit.jupiter.api.Test;

class BuscadorDePisoTest {

    private final BuscadorDePiso buscador = new BuscadorDePiso();
    private final Heroe heroe = new Heroe("Mili", 100);

    @Test
    void siYaPuedePisarDondeEstaSeQuedaAhi() {
        Plano plano = plano("...", "...");

        assertEquals(new Posicion(1, 2), buscador.masCercano(plano, new Posicion(1, 2), heroe));
    }

    @Test
    void desdeUnaParedVaAlPisoMasCercano() {
        Plano plano = plano(
                "#####",
                "####.",
                "#####");

        assertEquals(new Posicion(2, 5), buscador.masCercano(plano, new Posicion(2, 3), heroe));
    }

    @Test
    void cuentaCeldasAunqueEnElMedioHayaParedes() {
        Plano plano = plano(
                ".####",
                "#####",
                "###.#");

        // desde (1, 4): (1, 1) está a 3 celdas y (3, 4) a 2
        assertEquals(new Posicion(3, 4), buscador.masCercano(plano, new Posicion(1, 4), heroe));
    }

    @Test
    void conDosAlaMismaDistanciaGanaElOrdenDeDireccion() {
        Plano plano = plano(
                "#.#",
                "###",
                "#.#");

        // arriba (1, 2) y abajo (3, 2) están a 1: gana arriba
        assertEquals(new Posicion(1, 2), buscador.masCercano(plano, new Posicion(2, 2), heroe));
    }

    @Test
    void siNoHayNingunPisoLanzaExcepcion() {
        Plano plano = plano("##", "##");

        assertThrows(IllegalStateException.class, () -> buscador.masCercano(plano, new Posicion(1, 1), heroe));
    }

    private static Plano plano(String... filas) {
        Plano plano = new Plano(filas.length, filas[0].length(), 0, 0, new Posicion(1, 1));
        for (int fila = 0; fila < filas.length; fila++) {
            for (int columna = 0; columna < filas[fila].length(); columna++) {
                Posicion posicion = new Posicion(fila + 1, columna + 1);
                if (filas[fila].charAt(columna) == '#') {
                    plano.poner(posicion, new Pared(1));
                } else {
                    plano.poner(posicion, new Piso(1));
                }
            }
        }
        return plano;
    }
}
