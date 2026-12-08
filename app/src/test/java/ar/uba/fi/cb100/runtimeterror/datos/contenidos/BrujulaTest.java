package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import static org.junit.jupiter.api.Assertions.*;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BrujulaTest {
    @Test
    void abrirElCofreGuardaLaBrujulaSinUsarla() {
        var partida = PartidasDeContenidos.partida();
        Brujula brujula = new Brujula();

        brujula.aplicar(partida);

        assertEquals("BRUJULA", brujula.tipo());
        assertEquals(brujula.tipo(), brujula.id());
        assertSame(brujula, partida.mochila().sacar(brujula.id()));
        assertTrue(partida.bitacora().estaVacia());
    }

    @ParameterizedTest
    @CsvSource({"1,3,norte", "5,3,sur", "3,1,oeste", "3,5,este",
            "1,5,norte y al este", "5,1,sur y al oeste"})
    void orientaSegunLaPosicionDeLaSalida(int fila, int columna, String orientacion) {
        Plano plano = PartidasDeContenidos.plano(0, 0);
        var partida = PartidasDeContenidos.partida(new Plano[][]{{plano}},
                plano.ubicacionDe(new Posicion(fila, columna)),
                plano.ubicacionDe(plano.getEntrada()));

        new Brujula().usar(partida);

        assertTrue(partida.bitacora().ultimos(1).getFirst().contains(orientacion));
        assertEquals(plano.getEntrada(), partida.ubicacionHeroe().posicion());
        assertEquals(100, partida.heroe().getEnergia());
        assertTrue(partida.agenda().estaVacia());
    }

    @Test
    void indicaElPisoSiLaSalidaEstaEnOtroPlano() {
        Plano abajo = PartidasDeContenidos.plano(0, 0);
        Plano arriba = PartidasDeContenidos.plano(0, 1);
        var partida = PartidasDeContenidos.partida(new Plano[][]{{abajo, arriba}},
                arriba.ubicacionDe(arriba.getEntrada()), abajo.ubicacionDe(abajo.getEntrada()));

        new Brujula().usar(partida);

        String aviso = partida.bitacora().ultimos(1).getFirst();
        assertTrue(aviso.contains("tablero 1"));
        assertTrue(aviso.contains("piso 2"));
    }

    @Test
    void reconoceQueElHeroeYaEstaEnLaSalida() {
        Plano plano = PartidasDeContenidos.plano(0, 0);
        var inicio = plano.ubicacionDe(plano.getEntrada());
        var partida = PartidasDeContenidos.partida(new Plano[][]{{plano}}, inicio, inicio);

        new Brujula().usar(partida);

        assertTrue(partida.bitacora().ultimos(1).getFirst().contains("ya estás en la salida"));
    }

    @Test
    void rechazaContextosNulos() {
        Brujula brujula = new Brujula();
        assertThrows(IllegalArgumentException.class, () -> brujula.aplicar(null));
        assertThrows(IllegalArgumentException.class, () -> brujula.usar(null));
    }
}
