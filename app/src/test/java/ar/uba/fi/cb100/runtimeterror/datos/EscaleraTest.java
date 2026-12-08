package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EscaleraTest {
    @Test
    void conservaCostoYConexionYUsaElSimboloDeEscalera() {
        Conexion conexion = new Conexion(
                new Ubicacion(0, 0, new Posicion(2, 3)),
                new Ubicacion(0, 1, new Posicion(2, 3)));
        Escalera escalera = new Escalera(1, conexion);

        assertTrue(escalera.admite(CeldeableDeMazmorra.COMUN));
        assertEquals(1, escalera.costoBase());
        assertEquals('H', escalera.simbolo());
        assertThrows(IllegalArgumentException.class, () -> escalera.admite(null));
        assertThrows(IllegalArgumentException.class, () -> escalera.costoPara(null));
    }
}
