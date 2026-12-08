package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PasilloTest {
    @Test
    void cerradoNoEsTransitableParaElHeroePeroConservaCostoYSimbolo() {
        Pasillo pasillo = new Pasillo(1, conexion(), false);

        assertTrue(pasillo.admite(CeldeableDeMazmorra.COMUN));
        assertEquals(1, pasillo.costoBase());
        assertEquals(Pasillo.SIMBOLO_CERRADO, pasillo.simbolo());
        assertFalse(pasillo.estaAbierto());
        assertEquals(1, pasillo.getCosto());
        assertEquals(conexion(), pasillo.getConexion());
        assertThrows(IllegalArgumentException.class, () -> pasillo.admite(null));
        assertThrows(IllegalArgumentException.class, () -> pasillo.costoPara(null));
    }

    @Test
    void abrirPermiteElTransitoDelHeroe() {
        Pasillo pasillo = new Pasillo(1, conexion(), false);
        Abrible abrible = pasillo;

        abrible.abrir();

        assertTrue(abrible.estaAbierto());
    }

    @Test
    void puedeCrearseAbierto() {
        Pasillo pasillo = new Pasillo(1, conexion(), true);

        assertTrue(pasillo.estaAbierto());
        assertEquals(Pasillo.SIMBOLO_ABIERTO, pasillo.simbolo());
    }

    @Test
    void igualdadHashcodeYToStringIncluyenElEstado() {
        Conexion conexion = conexion();
        Pasillo primero = new Pasillo(1, conexion, false);
        Pasillo igual = new Pasillo(1, conexion, false);

        assertEquals(primero, igual);
        assertEquals(primero.hashCode(), igual.hashCode());
        assertTrue(primero.toString().contains("abierto=false"));

        primero.abrir();

        assertFalse(primero.equals(igual));
        assertTrue(primero.toString().contains("abierto=true"));
    }

    private Conexion conexion() {
        return new Conexion(
                new Ubicacion(0, 0, new Posicion(1, 1)),
                new Ubicacion(1, 0, new Posicion(1, 1)));
    }
}
