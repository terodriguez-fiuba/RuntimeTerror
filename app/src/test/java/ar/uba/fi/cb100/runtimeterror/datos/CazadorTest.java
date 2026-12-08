
package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CazadorTest {

    @Test
    void identificaCorrectamenteSuTipo() {
        Cazador cazador = new Cazador();

        assertEquals("CAZADOR", cazador.tipo());
        assertFalse(cazador.estaDormido());
    }

    @Test
    void avanzaUnaCeldaHaciaElHeroe() {
        Plano plano = ContextoMonstruosDePrueba.crearPlanoTransitable();
        Cazador cazador = new Cazador();

        Posicion inicial = new Posicion(2, 2);
        Posicion heroe = new Posicion(2, 4);

        plano.monstruos().agregar(cazador, inicial);

        ContextoMonstruosDePrueba ctx =
                new ContextoMonstruosDePrueba(plano, heroe);

        cazador.actuar(ctx);

        assertEquals(new Posicion(2, 3), plano.monstruos().posicionDe(cazador));
        assertEquals(100, ctx.heroe().getEnergia());
    }

    @Test
    void permaneceQuietoCuandoYaEstaEnLaPosicionDelHeroe() {
        Plano plano = ContextoMonstruosDePrueba.crearPlanoTransitable();
        Cazador cazador = new Cazador();

        Posicion posicion = new Posicion(2, 2);
        plano.monstruos().agregar(cazador, posicion);

        assertEquals(posicion,
                cazador.decidirMovimiento(plano, posicion));
    }

    @Test
    void alAlcanzarAlHeroeQuitaEnergiaYRegresaAlInicio() {
        Plano plano = ContextoMonstruosDePrueba.crearPlanoTransitable();
        Cazador cazador = new Cazador();

        Posicion inicial = new Posicion(2, 2);
        Posicion heroe = new Posicion(2, 3);

        plano.monstruos().agregar(cazador, inicial);

        ContextoMonstruosDePrueba ctx =
                new ContextoMonstruosDePrueba(plano, heroe);

        cazador.actuar(ctx);

        assertEquals(70, ctx.heroe().getEnergia());
        assertEquals(inicial, plano.monstruos().posicionDe(cazador));
    }

    @Test
    void eligeElCaminoMasBaratoAunqueSeaMasLargo() {
        Plano plano = ContextoMonstruosDePrueba.crearPlanoTransitable();

        Posicion inicial = new Posicion(3, 2);
        Posicion heroe = new Posicion(3, 4);
        Posicion siguienteEsperada = new Posicion(2, 2);

        // El camino directo es mas corto en pasos,
        // pero atravesar lava resulta mas costoso.
        plano.poner(new Posicion(3, 3), new Lava(8));

        // Evita que exista otro camino optimo por abajo.
        plano.poner(new Posicion(4, 2), new Lava(8));

        Cazador cazador = new Cazador();
        plano.monstruos().agregar(cazador, inicial);

        ContextoMonstruosDePrueba ctx =
                new ContextoMonstruosDePrueba(plano, heroe);

        cazador.actuar(ctx);

        assertEquals(siguienteEsperada, plano.monstruos().posicionDe(cazador));
        assertEquals(100, ctx.heroe().getEnergia());
    }
}
