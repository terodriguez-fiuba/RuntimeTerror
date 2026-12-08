package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConexionTest {
    @Test
    void rechazaUnOrigenODestinoNulo() {
        Ubicacion ubicacion = new Ubicacion(0, 0, new Posicion(1, 1));

        assertThrows(IllegalArgumentException.class, () -> new Conexion(null, ubicacion));
        assertThrows(IllegalArgumentException.class, () -> new Conexion(ubicacion, null));
    }

    @Test
    void conservaLasUbicacionesDeOrigenYDestino() {
        Ubicacion origen = new Ubicacion(0, 0, new Posicion(1, 2));
        Ubicacion destino = new Ubicacion(0, 1, new Posicion(1, 2));

        Conexion conexion = new Conexion(origen, destino);

        assertEquals(origen, conexion.origen());
        assertEquals(destino, conexion.destino());
    }

    @Test
    void igualdadHashcodeYToStringRepresentanOrigenYDestino() {
        Conexion conexion = new Conexion(
                new Ubicacion(0, 0, new Posicion(1, 2)),
                new Ubicacion(0, 1, new Posicion(1, 2)));
        Conexion igual = new Conexion(
                new Ubicacion(0, 0, new Posicion(1, 2)),
                new Ubicacion(0, 1, new Posicion(1, 2)));

        assertEquals(conexion, igual);
        assertEquals(conexion.hashCode(), igual.hashCode());
        assertTrue(conexion.toString().contains("origen="));
        assertTrue(conexion.toString().contains("destino="));
    }
}
