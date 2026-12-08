package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ParametrosDeGeneracionTest {

    @Test
    void conservaLosParametrosIndicados() {
        ParametrosDeGeneracion parametros = new ParametrosDeGeneracion(
                Dificultad.FACIL, 25, 40, 1234L, 12, 4, false);

        assertAll(
                () -> assertEquals(Dificultad.FACIL, parametros.dificultad()),
                () -> assertEquals(25, parametros.filas()),
                () -> assertEquals(40, parametros.columnas()),
                () -> assertEquals(1234L, parametros.semilla()),
                () -> assertEquals(12, parametros.cofres()),
                () -> assertEquals(4, parametros.monstruos()),
                () -> assertFalse(parametros.conSalida()));
    }

    @Test
    void permiteSemillaNulaYCantidadesEnCero() {
        ParametrosDeGeneracion parametros = assertDoesNotThrow(
                () -> new ParametrosDeGeneracion(
                        Dificultad.MEDIO, 5, 5, null, 0, 0, true));

        assertNull(parametros.semilla());
    }

    @Test
    void rechazaDificultadNula() {
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosDeGeneracion(
                        null, 5, 5, 1L, 0, 0, true));
    }

    @Test
    void rechazaFilasNoPositivas() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> crearConDimensiones(0, 5)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> crearConDimensiones(-1, 5)));
    }

    @Test
    void rechazaColumnasNoPositivas() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> crearConDimensiones(5, 0)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> crearConDimensiones(5, -1)));
    }

    @Test
    void rechazaCantidadesNegativas() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ParametrosDeGeneracion(
                                Dificultad.DIFICIL, 5, 5, 1L, -1, 0, true)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> new ParametrosDeGeneracion(
                                Dificultad.DIFICIL, 5, 5, 1L, 0, -1, true)));
    }

    private ParametrosDeGeneracion crearConDimensiones(int filas, int columnas) {
        return new ParametrosDeGeneracion(
                Dificultad.FACIL, filas, columnas, 1L, 0, 0, false);
    }
}
