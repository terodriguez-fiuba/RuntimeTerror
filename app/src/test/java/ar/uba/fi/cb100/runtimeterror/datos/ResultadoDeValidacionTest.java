package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ResultadoDeValidacionTest {

    @Test
    void creaResultadoValidoSinErrores() {
        ResultadoDeValidacion resultado = ResultadoDeValidacion.valido();

        assertTrue(resultado.esValido());
        assertTrue(resultado.errores().isEmpty());
    }

    @Test
    void creaResultadoInvalidoConErrores() {
        ResultadoDeValidacion resultado = ResultadoDeValidacion.invalido(
                List.of("R1: dimensiones inválidas"));

        assertFalse(resultado.esValido());
        assertEquals(List.of("R1: dimensiones inválidas"), resultado.errores());
    }

    @Test
    void protegeLaListaDeErrores() {
        List<String> errores = new ArrayList<>();
        errores.add("R2: símbolo inválido");

        ResultadoDeValidacion resultado = ResultadoDeValidacion.invalido(errores);
        errores.add("R3: borde abierto");

        assertEquals(List.of("R2: símbolo inválido"), resultado.errores());
        assertThrows(UnsupportedOperationException.class,
                () -> resultado.errores().add("otro"));
    }

    @Test
    void rechazaResultadosInconsistentes() {
        assertThrows(IllegalArgumentException.class,
                () -> new ResultadoDeValidacion(true, List.of("error")));
        assertThrows(IllegalArgumentException.class,
                () -> new ResultadoDeValidacion(false, List.of()));
    }

    @Test
    void rechazaErroresNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> new ResultadoDeValidacion(false, null));
        assertThrows(NullPointerException.class,
                () -> new ResultadoDeValidacion(false, List.of("R1", null)));
    }
}
