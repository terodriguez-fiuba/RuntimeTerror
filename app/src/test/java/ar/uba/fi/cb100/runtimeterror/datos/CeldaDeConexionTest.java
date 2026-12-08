package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CeldaDeConexionTest {
    @Test
    void comparteTransitabilidadYCostoYDejaElSimboloALasSubclases() {
        CeldaDeConexion celda = new CeldaDeConexion(
                2,
                new Conexion(
                        new Ubicacion(0, 0, new Posicion(1, 1)),
                        new Ubicacion(0, 1, new Posicion(1, 1)))) {
            @Override
            public char simbolo() {
                return 'H';
            }
        };

        assertTrue(celda.admite(CeldeableDeMazmorra.COMUN));
        assertEquals(2, celda.costoBase());
        assertEquals('H', celda.simbolo());
        assertThrows(IllegalArgumentException.class, () -> celda.admite(null));
        assertThrows(IllegalArgumentException.class, () -> celda.costoPara(null));
        assertThrows(IllegalArgumentException.class, () -> celda.alEntrar(null));
    }

    @Test
    void rechazaCostosNegativosYConexionesNulas() {
        Conexion conexion = new Conexion(
                new Ubicacion(0, 0, new Posicion(1, 1)),
                new Ubicacion(0, 1, new Posicion(1, 1)));

        assertThrows(IllegalArgumentException.class,
                () -> new CeldaDeConexion(-1, conexion) {
                    @Override
                    public char simbolo() {
                        return 'H';
                    }
                });
        assertThrows(IllegalArgumentException.class,
                () -> new CeldaDeConexion(1, null) {
                    @Override
                    public char simbolo() {
                        return 'H';
                    }
                });
    }

    @Test
    void igualdadHashcodeYToStringIncluyenCostoYConexion() {
        Conexion conexion = new Conexion(
                new Ubicacion(0, 0, new Posicion(1, 1)),
                new Ubicacion(0, 1, new Posicion(1, 1)));
        Escalera primera = new Escalera(1, conexion);
        Escalera igual = new Escalera(1, conexion);

        assertEquals(primera, igual);
        assertEquals(primera.hashCode(), igual.hashCode());
        assertTrue(primera.toString().contains("conexion="));
    }
}
