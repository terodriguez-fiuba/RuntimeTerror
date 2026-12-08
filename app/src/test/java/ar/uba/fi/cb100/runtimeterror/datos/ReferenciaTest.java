package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ReferenciaTest {

    @Test
    void aMonstruoYAPlanoRechazanUnPlanoNulo() {
        assertThrows(IllegalArgumentException.class, () -> Referencia.aMonstruo(null, 0));
        assertThrows(IllegalArgumentException.class, () -> Referencia.aPlano(null));
    }

    @Test
    void unaReferenciaAEfectoNoTienePlano() {
        Referencia referencia = Referencia.aEfecto(2);

        assertNull(referencia.tablero());
        assertNull(referencia.piso());
        assertEquals(2, referencia.indice());
    }

    @Test
    void unaReferenciaAPlanoNoTieneIndice() {
        Referencia referencia = new Referencia(1, 2, null);

        assertEquals(1, referencia.tablero());
        assertEquals(2, referencia.piso());
        assertNull(referencia.indice());
    }

    @Test
    void elMenosUnoDeLosGuardadosViejosSeLeeComoNull() {
        assertEquals(new Referencia(null, null, 0), new Referencia(-1, -1, 0));
        assertEquals(new Referencia(0, 1, null), new Referencia(0, 1, -1));
    }

    @Test
    void rechazaNumerosNegativos() {
        assertThrows(IllegalArgumentException.class, () -> Referencia.aEfecto(-2));
        assertThrows(IllegalArgumentException.class, () -> new Referencia(-3, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Referencia(0, -3, 0));
    }

    @Test
    void rechazaTableroSinPisoOPisoSinTablero() {
        assertThrows(IllegalArgumentException.class, () -> new Referencia(0, null, 1));
        assertThrows(IllegalArgumentException.class, () -> new Referencia(null, 0, 1));
    }

    @Test
    void rechazaUnaReferenciaQueNoApuntaANada() {
        assertThrows(IllegalArgumentException.class, () -> new Referencia(null, null, null));
    }
}
