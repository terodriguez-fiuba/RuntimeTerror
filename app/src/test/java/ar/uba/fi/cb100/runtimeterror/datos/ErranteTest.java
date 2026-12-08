package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class ErranteTest {

    @Test
    void identificaCorrectamenteSuTipo() {
        Errante errante = new Errante(new Random(123));

        assertEquals("ERRANTE", errante.tipo());
    }

    @Test
    void rechazaUnGeneradorAleatorioNulo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Errante(null)
        );
    }

    @Test
    void eligeElVecinoIndicadoPorRandom() {
        Posicion actual = new Posicion(3, 3);
        Posicion primerVecino = new Posicion(2, 3);
        Posicion ultimoVecino = new Posicion(3, 4);

        Errante errante = new Errante(new RandomUltimo());

        Plano plano = planoCon(errante, actual, List.of(primerVecino, ultimoVecino));

        Posicion siguiente = errante.decidirMovimiento(
                plano, new Posicion(1, 1));

        assertEquals(ultimoVecino, siguiente);
    }

    @Test
    void permaneceQuietoSiNoTieneVecinosTransitables() {
        Posicion actual = new Posicion(3, 3);

        Errante errante = new Errante(new Random(123));

        Plano plano = planoCon(errante, actual, List.of());

        Posicion siguiente = errante.decidirMovimiento(
                plano, new Posicion(1, 1));

        assertEquals(actual, siguiente);
    }

    @Test
    void ignoraLaPosicionDelHeroe() {
        Posicion actual = new Posicion(3, 3);

        Posicion vecinoArriba = new Posicion(2, 3);
        Posicion vecinoAbajo = new Posicion(4, 3);
        Posicion vecinoDerecha = new Posicion(3, 4);

        Errante errante = new Errante(new RandomUltimo());

        Plano plano = planoCon(errante, actual, List.of(vecinoArriba, vecinoAbajo, vecinoDerecha));

        // El heroe esta en el primer vecino.
        assertEquals(
                vecinoDerecha,
                errante.decidirMovimiento(plano, vecinoArriba));

        // El heroe esta en el segundo vecino.
        assertEquals(
                vecinoDerecha,
                errante.decidirMovimiento(plano, vecinoAbajo));
    }

    @Test
    void eligeUnVecinoTransitableEnPlanoReal() {
        Posicion inicial = new Posicion(2, 2);
        Posicion destino = new Posicion(2, 3);

        Plano plano = new Plano(3, 3, 0, 0, new Posicion(1, 1));

        plano.poner(inicial, new Piso(1));
        plano.poner(destino, new Piso(1));

        Errante errante = new Errante(new Random(123));

        plano.monstruos().agregar(errante, inicial);

        Posicion siguiente = errante.decidirMovimiento(
                plano, new Posicion(1, 1));

        assertEquals(destino, siguiente);

        plano.monstruos().mover(errante, siguiente);

        assertEquals(destino, plano.monstruos().posicionDe(errante));
    }

    /**
     * Un plano real de 5 x 5: paredes en todos lados y piso solo donde está el
     * monstruo y en las vecinas que se le pasan. El monstruo queda en {@code actual}.
     */
    private static Plano planoCon(Monstruo monstruo, Posicion actual, List<Posicion> pisos) {
        Plano plano = new Plano(5, 5, 0, 0, new Posicion(1, 1));
        for (int fila = 1; fila <= 5; fila++) {
            for (int columna = 1; columna <= 5; columna++) {
                plano.poner(new Posicion(fila, columna), new Pared(1));
            }
        }
        plano.poner(actual, new Piso(1));
        for (Posicion piso : pisos) {
            plano.poner(piso, new Piso(1));
        }
        plano.monstruos().agregar(monstruo, actual);
        return plano;
    }

    private static class RandomUltimo extends Random {

        @Override
        public int nextInt(int limite) {
            return limite - 1;
        }
    }
}
