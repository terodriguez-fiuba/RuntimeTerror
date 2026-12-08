package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DireccionTest {
    @Test
    void aplicarDesplazaUnaCeldaEnCadaDireccion() {
        Posicion origen = new Posicion(4, 7);

        assertEquals(new Posicion(3, 7), Direccion.ARRIBA.aplicar(origen));
        assertEquals(new Posicion(5, 7), Direccion.ABAJO.aplicar(origen));
        assertEquals(new Posicion(4, 6), Direccion.IZQUIERDA.aplicar(origen));
        assertEquals(new Posicion(4, 8), Direccion.DERECHA.aplicar(origen));
    }

    @Test
    void aplicarFallaSiLaCoordenadaDesbordaUnEntero() {
        Posicion enBorde = new Posicion(1, Integer.MAX_VALUE);

        assertThrows(ArithmeticException.class, () -> Direccion.DERECHA.aplicar(enBorde));
    }

    @Test
    void aplicarRechazaNullYCoordenadasFueraDelPlano() {
        assertThrows(IllegalArgumentException.class, () -> Direccion.ARRIBA.aplicar(null));
        assertThrows(IllegalArgumentException.class,
                () -> Direccion.ARRIBA.aplicar(new Posicion(1, 1)));
    }
}
