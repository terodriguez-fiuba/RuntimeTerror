package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.runtimeterror.datos.Referencia;
import org.junit.jupiter.api.Test;

/**
 * Las validaciones de entrada de las piezas chicas del motor: la regla de mover,
 * los trucos y el guardado de la agenda.
 */
class ValidacionesDelMotorTest {

    @Test
    void laReglaDeMoverRechazaUnDesgasteNulo() {
        assertThrows(IllegalArgumentException.class, () -> new ReglaDeMover(null));
    }

    @Test
    void losTrucosRechazanUnaPartidaNula() {
        assertThrows(IllegalArgumentException.class, () -> new TrucoDeEnergia().activar(null));
        assertThrows(IllegalArgumentException.class, () -> new TrucoDeMonstruos().activar(null));
        assertThrows(IllegalArgumentException.class, () -> new TrucoDeAgua().activar(null));
    }

    @Test
    void elCatalogoDeAccionesRechazaUnTipoOUnaReferenciaNulos() {
        Referencia referencia = Referencia.aEfecto(0);

        assertThrows(IllegalArgumentException.class, () -> CatalogoDeAcciones.armar(null, referencia, null, null));
        assertThrows(IllegalArgumentException.class, () -> CatalogoDeAcciones.armar("QUITAR_EFECTO", null, null, null));
    }

    @Test
    void guardarLaAgendaRechazaUnaAgendaNula() {
        assertThrows(IllegalArgumentException.class, () -> EventoGuardado.deAgenda(null, null, null));
    }
}
