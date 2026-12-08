package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Brujula;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Llave;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Trampa;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * equals, hashCode y toString: los valores y contenedores se comparan por lo
 * que tienen; las entidades del juego (cofres, monstruos, efectos) por identidad.
 */
class MetodosDeObjectTest {

    @Test
    void dosContenidosConLosMismosDatosSonIguales() {
        assertEquals(new Trampa(5), new Trampa(5));
        assertEquals(new Trampa(5).hashCode(), new Trampa(5).hashCode());
        assertEquals(new Llave(), new Llave());
        assertEquals(new Llave().hashCode(), new Llave().hashCode());
    }

    @Test
    void contenidosDeDistintoTipoODatosNoSonIguales() {
        assertNotEquals(new Trampa(5), new Trampa(6));
        assertNotEquals(new Llave(), new Brujula());
        assertNotEquals(new Llave(), null);
    }

    @Test
    void elToStringDeUnContenidoMuestraSuTipoYSusDatos() {
        assertEquals("TRAMPA[danio=5]", new Trampa(5).toString());
        assertEquals("LLAVE", new Llave().toString());
    }

    @Test
    void dosMochilasConLosMismosObjetosSonIguales() {
        Mochila una = new Mochila();
        Mochila otra = new Mochila();
        una.agregar(new Llave());
        otra.agregar(new Llave());

        assertEquals(una, otra);
        assertEquals(una.hashCode(), otra.hashCode());
        assertEquals("Mochila{LLAVE=1}", una.toString());

        otra.agregar(new Llave());
        assertNotEquals(una, otra);
    }

    @Test
    void dosBitacorasConLosMismosMensajesSonIguales() {
        Bitacora una = new Bitacora(List.of("hola"));
        Bitacora otra = new Bitacora(List.of("hola"));

        assertEquals(una, otra);
        assertEquals(una.hashCode(), otra.hashCode());
        assertNotEquals(una, new Bitacora());
        assertEquals("Bitacora[hola]", una.toString());
    }

    @Test
    void dosRankingsConLasMismasEntradasSonIguales() {
        Ranking uno = new Ranking();
        Ranking otro = new Ranking();
        EntradaDeRanking entrada = new EntradaDeRanking("Mili", 300, Dificultad.FACIL, "2026-12-01");
        uno.agregar(entrada);
        otro.agregar(entrada);

        assertEquals(uno, otro);
        assertEquals(uno.hashCode(), otro.hashCode());
        assertNotEquals(uno, new Ranking());
        assertTrue(uno.toString().contains("Mili"));
    }

    @Test
    void dosCofresConElMismoContenidoSiguenSiendoDistintos() {
        Cofre uno = new Cofre(new Trampa(5));
        Cofre otro = new Cofre(new Trampa(5));

        assertNotEquals(uno, otro);
        assertEquals("Cofre[TRAMPA[danio=5]]", uno.toString());
    }

    @Test
    void dosMonstruosIgualesSiguenSiendoDistintos() {
        Errante uno = new Errante(new Random(1));
        Errante otro = new Errante(new Random(1));

        assertNotEquals(uno, otro);
        assertTrue(uno.toString().startsWith("Errante[dormido="));
    }

    @Test
    void dosEfectosIgualesSiguenSiendoDistintos() {
        assertNotEquals(new AguaComoPiso(1), new AguaComoPiso(1));
        assertEquals("ZAPATOS_DE_AGUA[costoPiso=1]", new AguaComoPiso(1).toString());
    }

    @Test
    void elToStringDelHeroeMuestraEnergiaYEfectos() {
        Heroe heroe = new Heroe("Mili", 100);
        heroe.agregarEfecto(new Escudo());

        assertEquals("Heroe[nombre=Mili, energia=100/100, efectos=[ESCUDO]]", heroe.toString());
    }
}
