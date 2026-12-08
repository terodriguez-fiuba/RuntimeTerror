package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class CarreraTest {

    @Test
    void laCarreraTieneTresFacilesTresMediosYCuatroDificiles() {
        Carrera carrera = Carrera.completa();

        assertEquals(10, carrera.cantidadDeNiveles());
        assertEquals(1, carrera.numeroDeNivel());
        assertEquals(Dificultad.FACIL, carrera.dificultadActual());
        assertEquals(List.of(Dificultad.FACIL, Dificultad.FACIL, Dificultad.FACIL,
                Dificultad.MEDIO, Dificultad.MEDIO, Dificultad.MEDIO,
                Dificultad.DIFICIL, Dificultad.DIFICIL, Dificultad.DIFICIL, Dificultad.DIFICIL), carrera.niveles());
        assertTrue(carrera.esCarrera());
    }

    @Test
    void pasarDeNivelSumaElPuntajeYAvanza() {
        Carrera carrera = Carrera.completa()
                .siguiente(new Puntaje(2, 80, 30))
                .siguiente(new Puntaje(1, 60, 40));

        assertEquals(3, carrera.numeroDeNivel());
        assertEquals(new Puntaje(3, 140, 70), carrera.acumulado());
        assertEquals(3 * 100 + 140 * 2, carrera.totalCon(new Puntaje(0, 0, 0)).total());
    }

    @Test
    void despuesDelTerceroVieneMedioYDespuesDelSextoDificil() {
        Carrera carrera = Carrera.completa();
        for (int i = 0; i < 3; i++) {
            carrera = carrera.siguiente(new Puntaje(0, 0, 0));
        }
        assertEquals(Dificultad.MEDIO, carrera.dificultadActual());
        for (int i = 0; i < 3; i++) {
            carrera = carrera.siguiente(new Puntaje(0, 0, 0));
        }
        assertEquals(Dificultad.DIFICIL, carrera.dificultadActual());
    }

    @Test
    void despuesDelUltimoNoHaySiguiente() {
        Carrera ultimo = new Carrera(Carrera.NIVELES_DE_LA_CARRERA, 9, new Puntaje(0, 0, 0));

        assertFalse(ultimo.haySiguiente());
        assertThrows(IllegalStateException.class, () -> ultimo.siguiente(new Puntaje(0, 0, 0)));
    }

    @Test
    void unaPartidaSueltaEsUnaCarreraDeUnNivel() {
        Carrera suelta = Carrera.deUnaPartida(Dificultad.MEDIO);

        assertFalse(suelta.esCarrera());
        assertFalse(suelta.haySiguiente());
        assertEquals(Dificultad.MEDIO, suelta.dificultadActual());
    }

    @Test
    void laMarcaDeTrucosNoSeVaAlPasarDeNivel() {
        Carrera carrera = Carrera.completa();
        assertFalse(carrera.conTrucos());

        Carrera siguiente = carrera.marcadaConTrucos().siguiente(new Puntaje(0, 0, 0));

        assertTrue(siguiente.conTrucos());
    }

    @Test
    void rechazaNivelesQueNoExisten() {
        Puntaje nada = new Puntaje(0, 0, 0);
        assertThrows(IllegalArgumentException.class, () -> new Carrera(List.of(), 0, nada));
        assertThrows(IllegalArgumentException.class, () -> new Carrera(List.of(Dificultad.FACIL), 1, nada));
    }
}
