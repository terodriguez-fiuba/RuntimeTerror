package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UbicacionTest {
    @Test
    void rechazaIndicesNegativosYPosicionNula() {
        Posicion posicion = new Posicion(1, 1);

        assertThrows(IllegalArgumentException.class, () -> new Ubicacion(-1, 0, posicion));
        assertThrows(IllegalArgumentException.class, () -> new Ubicacion(0, -1, posicion));
        assertThrows(IllegalArgumentException.class, () -> new Ubicacion(0, 0, null));
    }

    @Test
    void conPosicionConservaElTableroYPiso() {
        Ubicacion original = new Ubicacion(1, 2, new Posicion(3, 4));
        Posicion nuevaPosicion = new Posicion(5, 6);

        Ubicacion resultado = original.conPosicion(nuevaPosicion);

        assertEquals(new Ubicacion(1, 2, nuevaPosicion), resultado);
        assertNotSame(original, resultado);
    }

    @Test
    void mismoPlanoComparaTableroYPisoPeroNoPosicion() {
        Ubicacion primera = new Ubicacion(1, 2, new Posicion(3, 4));
        Ubicacion mismaPlanta = new Ubicacion(1, 2, new Posicion(8, 9));

        assertTrue(primera.mismoPlano(mismaPlanta));
        assertFalse(primera.mismoPlano(new Ubicacion(2, 2, new Posicion(3, 4))));
        assertFalse(primera.mismoPlano(new Ubicacion(1, 3, new Posicion(3, 4))));
        assertThrows(IllegalArgumentException.class, () -> primera.mismoPlano(null));
    }

    @Test
    void igualdadHashcodeYToStringRepresentanTodosSusComponentes() {
        Ubicacion ubicacion = new Ubicacion(1, 2, new Posicion(3, 4));
        Ubicacion igual = new Ubicacion(1, 2, new Posicion(3, 4));

        assertEquals(ubicacion, igual);
        assertEquals(ubicacion.hashCode(), igual.hashCode());
        assertEquals("Ubicacion[tablero=1, piso=2, posicion=Posicion[fila=3, columna=4]]",
                ubicacion.toString());
    }
}
