package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;

import org.junit.jupiter.api.Test;

/**
 * "Reintentar" en la pantalla del final: se juega lo mismo, desde el principio.
 */
class EleccionTest {

    @Test
    void reintentarUnaPartidaSueltaEsUnaNuevaDeLaMismaDificultad() {
        Eleccion reintento = Eleccion.reintento(Carrera.deUnaPartida(Dificultad.MEDIO), "Mili");

        assertEquals(Eleccion.nueva(Dificultad.MEDIO, "Mili"), reintento);
    }

    @Test
    void reintentarLaCarreraLaEmpiezaDesdeElNivel1AunqueSeHayaPerdidoMasAdelante() {
        Carrera enElNivel3 = new Carrera(Carrera.NIVELES_DE_LA_CARRERA, 2, new Puntaje(1, 50, 10));

        assertEquals(Eleccion.carrera("Mili"), Eleccion.reintento(enElNivel3, "Mili"));
    }

    @Test
    void reintentarNuncaRetomaLaGuardada() {
        assertEquals(false, Eleccion.reintento(Carrera.deUnaPartida(Dificultad.FACIL), "Mili").retomar());
    }

    @Test
    void reintentarRechazaUnaCarreraNula() {
        assertThrows(IllegalArgumentException.class, () -> Eleccion.reintento(null, "Mili"));
    }
}
