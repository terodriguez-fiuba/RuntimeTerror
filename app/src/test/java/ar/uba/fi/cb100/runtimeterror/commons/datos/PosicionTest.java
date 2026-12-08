package ar.uba.fi.cb100.runtimeterror.commons.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PosicionTest {
    @Test
    void rechazaCoordenadasMenoresQueUno() {
        assertThrows(IllegalArgumentException.class, () -> new Posicion(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Posicion(1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Posicion(-1, 1));
    }

    @Test
    void vecinaDelegaElDesplazamientoEnLaDireccion() {
        Posicion origen = new Posicion(2, 3);

        assertEquals(new Posicion(2, 4), origen.vecina(Direccion.DERECHA));
        assertThrows(IllegalArgumentException.class, () -> origen.vecina(null));
    }

    @Test
    void distanciaCalculaLaDistanciaManhattan() {
        Posicion origen = new Posicion(2, 3);
        Posicion destino = new Posicion(5, 7);

        assertEquals(7, origen.distancia(destino));
    }

    @Test
    void distanciaEntreLaMismaPosicionEsCero() {
        Posicion posicion = new Posicion(4, 6);

        assertEquals(0, posicion.distancia(posicion));
    }

    @Test
    void distanciaLanzaExcepcionSiNoEntraEnUnEntero() {
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(Integer.MAX_VALUE, Integer.MAX_VALUE);

        assertThrows(ArithmeticException.class, () -> origen.distancia(destino));
    }

    @Test
    void distanciaRechazaUnaPosicionNula() {
        Posicion posicion = new Posicion(1, 1);

        assertThrows(IllegalArgumentException.class, () -> posicion.distancia(null));
    }

    @Test
    void igualdadHashcodeYToStringRepresentanSusCoordenadas() {
        Posicion posicion = new Posicion(2, 3);
        Posicion igual = new Posicion(2, 3);

        assertEquals(posicion, igual);
        assertEquals(posicion.hashCode(), igual.hashCode());
        assertEquals("Posicion[fila=2, columna=3]", posicion.toString());
    }
}
