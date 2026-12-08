package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.datos.AguaComoPiso;
import ar.uba.fi.cb100.runtimeterror.datos.AtraviesaParedes;
import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.Escudo;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CatalogoDeEfectosTest {

    @Test
    void creaAguaComoPisoConElCostoRecibido() {
        Catalogo<Efecto> catalogo = CatalogoDeEfectos.crear(2);

        AguaComoPiso efecto = assertInstanceOf(AguaComoPiso.class,
                catalogo.crear("ZAPATOS_DE_AGUA"));

        assertEquals("ZAPATOS_DE_AGUA", efecto.tipo());
        assertEquals(2, efecto.getCostoPiso());
        assertEquals(2, efecto.costoAgua(7));
    }

    @Test
    void creaElEfectoQuePermiteAtravesarParedes() {
        Catalogo<Efecto> catalogo = CatalogoDeEfectos.crear(1);
        Heroe heroe = new Heroe("Manu", 100);

        Efecto efecto = catalogo.crear("ESCALADOR");
        heroe.agregarEfecto(efecto);

        assertInstanceOf(AtraviesaParedes.class, efecto);
        assertEquals("ESCALADOR", efecto.tipo());
        assertTrue(heroe.atraviesaParedes());
    }

    @Test
    void creaElEscudoQueAbsorbeUnSoloGolpe() {
        Catalogo<Efecto> catalogo = CatalogoDeEfectos.crear(1);
        Heroe heroe = new Heroe("Manu", 100);

        Efecto efecto = catalogo.crear("ESCUDO");
        heroe.agregarEfecto(efecto);

        assertInstanceOf(Escudo.class, efecto);
        assertEquals("ESCUDO", efecto.tipo());
        heroe.recibirGolpe(30);
        assertEquals(100, heroe.getEnergia());
        assertTrue(heroe.getEfectos().isEmpty());
        heroe.recibirGolpe(30);
        assertEquals(70, heroe.getEnergia());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ZAPATOS_DE_AGUA", "ESCALADOR", "ESCUDO"})
    void cadaCreacionDevuelveUnaInstanciaNueva(String tipo) {
        Catalogo<Efecto> catalogo = CatalogoDeEfectos.crear(1);

        Efecto primero = catalogo.crear(tipo);
        Efecto segundo = catalogo.crear(tipo);

        assertNotSame(primero, segundo);
        assertEquals(tipo, primero.tipo());
        assertEquals(tipo, segundo.tipo());
    }

    @Test
    void permiteUnCostoDePisoCero() {
        Catalogo<Efecto> catalogo = CatalogoDeEfectos.crear(0);

        assertEquals(0, catalogo.crear("ZAPATOS_DE_AGUA").costoAgua(3));
    }

    @Test
    void rechazaElCostoNegativoAlCrearElCatalogo() {
        assertThrows(IllegalArgumentException.class, () -> CatalogoDeEfectos.crear(-1));
    }

    @Test
    void cadaCatalogoConservaElCostoDeSuPartida() {
        Catalogo<Efecto> primero = CatalogoDeEfectos.crear(2);
        Catalogo<Efecto> segundo = CatalogoDeEfectos.crear(5);

        assertEquals(2, primero.crear("ZAPATOS_DE_AGUA").costoAgua(9));
        assertEquals(5, segundo.crear("ZAPATOS_DE_AGUA").costoAgua(9));
    }

    @Test
    void modificarUnCatalogoNoCambiaLosDemas() {
        Catalogo<Efecto> primero = CatalogoDeEfectos.crear(1);
        Catalogo<Efecto> segundo = CatalogoDeEfectos.crear(1);

        primero.registrar("EXTRA", () -> new Efecto() {
            @Override
            public String tipo() {
                return "EXTRA";
            }
        });

        assertEquals("EXTRA", primero.crear("EXTRA").tipo());
        assertThrows(IllegalArgumentException.class, () -> segundo.crear("EXTRA"));
    }
}
