package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class GuardianTest {

    /**
     * Un plano real de 5 x 5: paredes en todos lados y piso solo donde está el
     * monstruo y en las vecinas que se le pasan. El monstruo empieza en {@code inicial} (el centro
     * de su patrulla) y queda en {@code actual}.
     */
    private static Plano planoCon(Monstruo monstruo, Posicion inicial, Posicion actual, List<Posicion> pisos) {
        Plano plano = new Plano(5, 5, 0, 0, new Posicion(1, 1));
        for (int fila = 1; fila <= 5; fila++) {
            for (int columna = 1; columna <= 5; columna++) {
                plano.poner(new Posicion(fila, columna), new Pared(1));
            }
        }
        plano.poner(inicial, new Piso(1));
        plano.poner(actual, new Piso(1));
        for (Posicion piso : pisos) {
            plano.poner(piso, new Piso(1));
        }
        plano.monstruos().agregar(monstruo, inicial);
        plano.monstruos().mover(monstruo, actual);
        return plano;
    }

    private static class RandomUltimo extends Random {

        @Override
        public int nextInt(int limite) {
            return limite - 1;
        }
    }

    @Test
    void identificaCorrectamenteSuTipo() {
        Guardian guardian = new Guardian(2, new Random(123));

        assertEquals("GUARDIAN", guardian.tipo());
    }

    @Test
    void eligeUnVecinoDentroDelRadio() {
        Posicion centro = new Posicion(3, 3);
        Posicion permitido = new Posicion(3, 3);
        Posicion fueraDelRadio = new Posicion(3, 5);

        Guardian guardian = new Guardian(1, new Random(123));

        Plano plano = planoCon(guardian, centro, new Posicion(3, 4), List.of(fueraDelRadio, permitido));

        assertEquals(
                permitido,
                guardian.decidirMovimiento(plano, new Posicion(1, 1)));
    }

    @Test
    void permaneceQuietoSiNoHayVecinosDentroDelRadio() {
        Posicion centro = new Posicion(3, 3);

        Guardian guardian = new Guardian(0, new Random(123));

        Plano plano = planoCon(guardian, centro, centro, List.of(new Posicion(3, 4), new Posicion(2, 3)));

        assertEquals(
                centro,
                guardian.decidirMovimiento(plano, new Posicion(1, 1)));
    }

    @Test
    void utilizaElGeneradorAleatorioParaElegir() {
        Posicion centro = new Posicion(3, 3);
        // En un plano real las vecinas vienen en el orden de Direccion (arriba, abajo,
        // izquierda, derecha): la última de (2,3), (4,3) y (3,4) es la de la derecha.
        Posicion ultimoVecino = new Posicion(3, 4);

        Guardian guardian = new Guardian(1, new RandomUltimo());

        Plano plano = planoCon(guardian, centro, centro, List.of(
                        new Posicion(2, 3),
                        new Posicion(3, 4),
                        ultimoVecino));

        assertEquals(
                ultimoVecino,
                guardian.decidirMovimiento(plano, new Posicion(1, 1)));
    }

    @Test
    void rechazaUnRadioNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Guardian(-1, new Random()));
    }

    @Test
    void patrullaAlrededorDeDondeFueAgregadoEnPlanoReal() {
        Posicion inicial = new Posicion(2, 2);
        Posicion actual = new Posicion(2, 3);
        Posicion fueraDelRadio = new Posicion(2, 4);

        Plano plano = new Plano(5, 5, 0, 0, new Posicion(1, 1));

        plano.poner(inicial, new Piso(1));
        plano.poner(actual, new Piso(1));
        plano.poner(fueraDelRadio, new Piso(1));

        Guardian guardian = new Guardian(1, new Random(123));

        plano.monstruos().agregar(guardian, inicial);
        plano.monstruos().mover(guardian, actual);

        Posicion siguiente = guardian.decidirMovimiento(
                plano, new Posicion(5, 5));

        assertEquals(inicial, siguiente);
    }

    @Test
    void exponeSuRadioDePatrulla() {
        int radio = 2;

        Guardian guardian = new Guardian(radio, new Random(123));

        assertEquals(radio, guardian.radioDePatrulla());
    }
}
