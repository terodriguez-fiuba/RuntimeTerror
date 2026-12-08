
package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LadronTest {

    @Test
    void identificaCorrectamenteSuTipo() {
        Ladron ladron = new Ladron();

        assertEquals("LADRON", ladron.tipo());
        assertFalse(ladron.estaDormido());
    }

    @Test
    void avanzaUnaCeldaHaciaElHeroe() {
        Plano plano = ContextoMonstruosDePrueba.crearPlanoTransitable();
        Ladron ladron = new Ladron();

        Posicion inicial = new Posicion(2, 2);
        Posicion heroe = new Posicion(2, 4);

        plano.monstruos().agregar(ladron, inicial);

        ContextoMonstruosDePrueba ctx =
                new ContextoMonstruosDePrueba(plano, heroe);

        ladron.actuar(ctx);

        assertEquals(new Posicion(2, 3), plano.monstruos().posicionDe(ladron));
        assertEquals(100, ctx.heroe().getEnergia());
    }

    @Test
    void conMochilaVaciaQuitaEnergiaYRegresaAlInicio() {
        Plano plano = ContextoMonstruosDePrueba.crearPlanoTransitable();
        Ladron ladron = new Ladron();

        Posicion inicial = new Posicion(2, 2);
        Posicion heroe = new Posicion(2, 3);

        plano.monstruos().agregar(ladron, inicial);

        ContextoMonstruosDePrueba ctx =
                new ContextoMonstruosDePrueba(plano, heroe);

        assertTrue(ctx.mochila().estaVacia());

        ladron.actuar(ctx);

        assertEquals(70, ctx.heroe().getEnergia());
        assertEquals(inicial, plano.monstruos().posicionDe(ladron));
    }

    @Test
    void noSeMueveNiAtacaMientrasEstaDormido() {
        Plano plano = ContextoMonstruosDePrueba.crearPlanoTransitable();
        Ladron ladron = new Ladron();

        Posicion inicial = new Posicion(2, 2);
        Posicion heroe = new Posicion(2, 3);

        plano.monstruos().agregar(ladron, inicial);
        ladron.dormir();

        ContextoMonstruosDePrueba ctx =
                new ContextoMonstruosDePrueba(plano, heroe);

        ladron.actuar(ctx);

        assertEquals(inicial, plano.monstruos().posicionDe(ladron));
        assertEquals(100, ctx.heroe().getEnergia());
    }


    @Test
    void conObjetosEnLaMochilaRobaUnaUnidadSinQuitarEnergia() {
        Plano plano = ContextoMonstruosDePrueba.crearPlanoTransitable();
        Ladron ladron = new Ladron();

        Posicion inicial = new Posicion(2, 2);
        Posicion heroe = new Posicion(2, 3);

        plano.monstruos().agregar(ladron, inicial);

        ContextoMonstruosDePrueba ctx =
                new ContextoMonstruosDePrueba(plano, heroe);

        Usable objeto = new ObjetoDePrueba("OBJETO_PRUEBA");

        ctx.mochila().agregar(objeto);
        ctx.mochila().agregar(objeto);

        assertEquals(2, ctx.mochila().cantidad("OBJETO_PRUEBA"));

        ladron.actuar(ctx);

        assertEquals(1, ctx.mochila().cantidad("OBJETO_PRUEBA"));
        assertEquals(100, ctx.heroe().getEnergia());
        assertEquals(inicial, plano.monstruos().posicionDe(ladron));
    }


    private record ObjetoDePrueba(String id) implements Usable {

        @Override
        public void usar(ContextoDeJuego ctx) {
            // No se necesita ejecutar el objeto en esta prueba.
        }
    }

}
