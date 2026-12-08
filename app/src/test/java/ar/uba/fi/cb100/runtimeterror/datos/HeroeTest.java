package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class HeroeTest {

    // Efectos de prueba: imitan a los de Manu (AguaComoPiso, Escudo, AtraviesaParedes) sin depender de ellos.
    // Cada uno redefine solo lo suyo; el resto usa los métodos por defecto de Efecto.
    private static final class AguaComoPisoDePrueba extends Efecto {
        public String tipo() { return "agua-como-piso-de-prueba"; }
        @Override public int costoAgua(int costo) { return 1; }
    }

    private static final class EfectoNeutroDePrueba extends Efecto {
        public String tipo() { return "neutro-de-prueba"; }
    }

    private static final class AtraviesaParedesDePrueba extends Efecto {
        public String tipo() { return "atraviesa-paredes-de-prueba"; }
        @Override public boolean atraviesaParedes() { return true; }
    }

    private static final class EscudoDePrueba extends Efecto {
        public String tipo() { return "escudo-de-prueba"; }
        @Override public boolean absorbeGolpe() { return true; }
    }

    private Heroe nuevoHeroe() {
        return new Heroe("Mili", 100);
    }

    @Test
    void elConstructorGuardaNombreYEnergia() {
        Heroe heroe = nuevoHeroe();

        assertEquals("Mili", heroe.getNombre());
        assertEquals(100, heroe.getEnergia());
        assertEquals(0, heroe.getPartidasGanadas());
        assertTrue(heroe.estaVivo());
    }

    @Test
    void elConstructorRechazaNombreVacioOEnergiaNoPositiva() {
        assertThrows(IllegalArgumentException.class, () -> new Heroe(null, 100));
        assertThrows(IllegalArgumentException.class, () -> new Heroe("   ", 100));
        assertThrows(IllegalArgumentException.class, () -> new Heroe("Mili", 0));
    }

    @Test
    void conElConstructorDeUnaEnergiaElTopeEsLaEnergiaInicial() {
        Heroe heroe = nuevoHeroe();

        assertEquals(100, heroe.getEnergiaMaxima());
    }

    @Test
    void alRetomarConservaLaEnergiaActualYElTope() {
        Heroe heroe = new Heroe("Mili", 100, 72);

        assertEquals(72, heroe.getEnergia());
        assertEquals(100, heroe.getEnergiaMaxima());
        assertTrue(heroe.getEfectos().isEmpty());
    }

    @Test
    void alRetomarPuedeRecuperarHastaElTopeYNoHastaLaEnergiaActual() {
        Heroe heroe = new Heroe("Mili", 100, 72);

        heroe.recuperarEnergia(20);
        assertEquals(92, heroe.getEnergia());

        heroe.recuperarEnergia(20);
        assertEquals(100, heroe.getEnergia());
    }

    @Test
    void alRetomarAceptaLosBordesDelRango() {
        assertEquals(0, new Heroe("Mili", 100, 0).getEnergia());
        assertEquals(100, new Heroe("Mili", 100, 100).getEnergia());
    }

    @Test
    void alRetomarRechazaTopeNoPositivoOEnergiaFueraDeRango() {
        assertThrows(IllegalArgumentException.class, () -> new Heroe("Mili", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new Heroe("Mili", 100, -1));
        assertThrows(IllegalArgumentException.class, () -> new Heroe("Mili", 100, 101));
        assertThrows(IllegalArgumentException.class, () -> new Heroe(null, 100, 50));
    }

    @Test
    void gastarEnergiaRestaYNuncaBajaDeCero() {
        Heroe heroe = nuevoHeroe();

        heroe.gastarEnergia(30);
        assertEquals(70, heroe.getEnergia());

        heroe.gastarEnergia(500);
        assertEquals(0, heroe.getEnergia());
        assertFalse(heroe.estaVivo());
    }

    @Test
    void gastarYRecuperarRechazanCantidadesNegativas() {
        Heroe heroe = nuevoHeroe();

        assertThrows(IllegalArgumentException.class, () -> heroe.gastarEnergia(-5));
        assertThrows(IllegalArgumentException.class, () -> heroe.recuperarEnergia(-5));
        assertEquals(100, heroe.getEnergia());
    }

    @Test
    void recuperarEnergiaNoPasaDeLaEnergiaInicial() {
        Heroe heroe = nuevoHeroe();
        heroe.gastarEnergia(10);

        heroe.recuperarEnergia(5);
        assertEquals(95, heroe.getEnergia());

        heroe.recuperarEnergia(30);
        assertEquals(100, heroe.getEnergia());
    }

    @Test
    void costoEnAguaPasaElCostoPorCadaEfecto() {
        Heroe heroe = nuevoHeroe();
        assertEquals(3, heroe.costoEnAgua(3));

        heroe.agregarEfecto(new EfectoNeutroDePrueba());
        assertEquals(3, heroe.costoEnAgua(3));

        heroe.agregarEfecto(new AguaComoPisoDePrueba());
        assertEquals(1, heroe.costoEnAgua(3));
    }

    @Test
    void atraviesaParedesConQueUnEfectoLoPermita() {
        Heroe heroe = nuevoHeroe();
        assertFalse(heroe.atraviesaParedes());

        heroe.agregarEfecto(new EfectoNeutroDePrueba());
        assertFalse(heroe.atraviesaParedes());

        heroe.agregarEfecto(new AtraviesaParedesDePrueba());
        assertTrue(heroe.atraviesaParedes());
    }

    @Test
    void recibirGolpeSinEscudoRestaEnergia() {
        Heroe heroe = nuevoHeroe();
        heroe.agregarEfecto(new EfectoNeutroDePrueba());

        heroe.recibirGolpe(30);

        assertEquals(70, heroe.getEnergia());
    }

    @Test
    void cadaEscudoAbsorbeUnSoloGolpe() {
        Heroe heroe = nuevoHeroe();
        heroe.agregarEfecto(new EscudoDePrueba());
        heroe.agregarEfecto(new EscudoDePrueba());

        heroe.recibirGolpe(30);
        assertEquals(100, heroe.getEnergia());

        heroe.recibirGolpe(30);
        assertEquals(100, heroe.getEnergia());

        heroe.recibirGolpe(30);
        assertEquals(70, heroe.getEnergia());
    }

    @Test
    void quitarEfectoDevuelveSiEstabaYNoFallaSiNoEsta() {
        Heroe heroe = nuevoHeroe();
        Efecto zapato = new AguaComoPisoDePrueba();
        heroe.agregarEfecto(zapato);

        assertTrue(heroe.quitarEfecto(zapato));
        assertEquals(3, heroe.costoEnAgua(3));
        assertFalse(heroe.quitarEfecto(zapato));
    }

    @Test
    void agregarEfectoRechazaNull() {
        Heroe heroe = nuevoHeroe();

        assertThrows(IllegalArgumentException.class, () -> heroe.agregarEfecto(null));
    }

    @Test
    void getEfectosDevuelveUnaCopiaEnOrden() {
        Heroe heroe = nuevoHeroe();
        Efecto primero = new AguaComoPisoDePrueba();
        Efecto segundo = new AtraviesaParedesDePrueba();
        heroe.agregarEfecto(primero);
        heroe.agregarEfecto(segundo);

        heroe.getEfectos().clear();

        assertEquals(java.util.List.of(primero, segundo), heroe.getEfectos());
    }

    @Test
    void costoEnAguaRechazaUnCostoBaseNegativo() {
        Heroe heroe = nuevoHeroe();

        assertThrows(IllegalArgumentException.class, () -> heroe.costoEnAgua(-1));
    }
}
