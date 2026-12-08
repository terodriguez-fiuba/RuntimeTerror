package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Lo que la agenda de la mazmorra suma a la genérica: cuándo se termina un efecto.
 */
class AgendaDeMazmorraTest {

    private static final class EfectoDePrueba extends Efecto {
        @Override
        public String tipo() {
            return "DE_PRUEBA";
        }
    }

    @Test
    void pasoEnQueSeQuitaDevuelveElPrimerEventoQueQuitaEseEfecto() {
        AgendaDeMazmorra agenda = new AgendaDeMazmorra();
        Efecto escalador = new EfectoDePrueba();
        Efecto otro = new EfectoDePrueba();
        agenda.programar(9, new QuitarEfecto(escalador));
        agenda.programar(6, new QuitarEfecto(escalador));
        agenda.programar(2, new QuitarEfecto(otro));

        assertEquals(6, agenda.pasoEnQueSeQuita(escalador));
        assertEquals(2, agenda.pasoEnQueSeQuita(otro));
    }

    @Test
    void pasoEnQueSeQuitaSinEventoDevuelveNull() {
        AgendaDeMazmorra agenda = new AgendaDeMazmorra();

        assertNull(agenda.pasoEnQueSeQuita(new EfectoDePrueba()));
        assertThrows(IllegalArgumentException.class, () -> agenda.pasoEnQueSeQuita(null));
    }
}
