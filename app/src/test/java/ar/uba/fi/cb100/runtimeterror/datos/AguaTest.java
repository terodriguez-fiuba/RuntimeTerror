package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AguaTest {
    @Test
    void esTransitableYExponeElCostoBaseYElSimbolo() {
        Agua agua = new Agua(3);

        assertTrue(agua.admite(CeldeableDeMazmorra.COMUN));
        assertEquals(3, agua.costoBase());
        assertEquals('~', agua.simbolo());
        assertThrows(IllegalArgumentException.class, () -> agua.admite(null));
        assertThrows(IllegalArgumentException.class, () -> agua.costoPara(null));
    }

    @Test
    void rechazaUnCostoNegativo() {
        assertThrows(IllegalArgumentException.class, () -> new Agua(-1));
    }

    @Test
    void entrarAlAguaNoProduceEfectos() {
        assertThrows(IllegalArgumentException.class, () -> new Agua(3).alEntrar(null));
    }

    @Test
    void secaEsPisoYSiYaSeHabiaVistoSigueVisto() {
        Agua agua = new Agua(3);
        agua.marcarVisitada();

        CeldaDeMazmorra seca = agua.secada();

        assertEquals('.', seca.simbolo());
        assertTrue(seca.fueVisitada());
    }

    @Test
    void lasOtrasCeldasSecasQuedanIgual() {
        Piso piso = new Piso(1);
        Lava lava = new Lava(8);

        assertSame(piso, piso.secada());
        assertSame(lava, lava.secada());
    }
}
