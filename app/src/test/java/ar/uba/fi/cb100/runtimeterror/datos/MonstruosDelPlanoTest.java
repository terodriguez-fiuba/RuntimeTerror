package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import org.junit.jupiter.api.Test;

/**
 * Sacar un monstruo del plano (el truco de Ctrl+M).
 */
class MonstruosDelPlanoTest {

    private static Plano planoDePiso() {
        Plano plano = new Plano(3, 3, 0, 0, new Posicion(1, 1));
        for (int fila = 1; fila <= 3; fila++) {
            for (int columna = 1; columna <= 3; columna++) {
                plano.poner(new Posicion(fila, columna), new Piso(1));
            }
        }
        return plano;
    }

    @Test
    void quitarLoSacaDeLaListaYDeSuCelda() {
        Plano plano = planoDePiso();
        Cazador cazador = new Cazador();
        Posicion donde = new Posicion(2, 2);
        plano.monstruos().agregar(cazador, donde);

        plano.monstruos().quitar(cazador);

        assertTrue(plano.monstruos().todos().isEmpty());
        assertNull(plano.monstruos().en(donde));
        assertFalse(plano.contiene(cazador));
    }

    @Test
    void noSePuedeQuitarUnoQueNoEsDelPlano() {
        Plano plano = planoDePiso();

        assertThrows(IllegalArgumentException.class, () -> plano.monstruos().quitar(new Cazador()));
    }
}
