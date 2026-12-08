package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeGeneracion;
import ar.uba.fi.cb100.runtimeterror.datos.ResultadoDeValidacion;
import org.junit.jupiter.api.Test;

class ValidadorDePlanosTest {
    private static final String[] PLANO_VALIDO = {
        "############",
        "#E..#......#",
        "#.#.#.##.#.#",
        "#.#...#..~.#",
        "#.###.#.##.#",
        "#...#...C..#",
        "#.#.#.#.##.#",
        "#.M.....#S.#",
        "############"
    };

    private final ValidadorDePlanos validador = new ValidadorDePlanos();

    @Test
    void aceptaElPlanoVerificadoDelAnexo() {
        assertTrue(validar(PLANO_VALIDO).esValido());
    }

    @Test
    void rechazaDimensionesIncorrectasR1() {
        String[] plano = java.util.Arrays.copyOf(PLANO_VALIDO, 8);
        assertRegla(plano, "R1:");
    }

    @Test
    void rechazaSimbolosDesconocidosR2() {
        assertRegla(reemplazar(PLANO_VALIDO, 1, 2, 'X'), "R2:");
    }

    @Test
    void rechazaBordeAbiertoR3() {
        assertRegla(reemplazar(PLANO_VALIDO, 0, 1, '.'), "R3:");
    }

    @Test
    void rechazaCantidadIncorrectaDeEntradasOSalidasR4() {
        assertRegla(reemplazar(PLANO_VALIDO, 1, 1, '.'), "R4:");
    }

    @Test
    void rechazaUnaCeldaTransitableAisladaR5() {
        String[] plano = reemplazar(PLANO_VALIDO, 1, 9, '#');
        plano = reemplazar(plano, 2, 10, '#');

        assertRegla(plano, "R5:");
    }

    @Test
    void rechazaUnPlanoSinSuficientesBifurcacionesR6() {
        String[] plano = {
            "############", "#E.........#", "##########.#",
            "#..........#", "#.##########", "#..........#",
            "##########S#", "############", "############"
        };
        assertRegla(plano, "R6:");
    }

    @Test
    void rechazaProporcionTransitableFueraDelRangoR7() {
        String[] plano = {
            "############", "#E##########", "#.##########",
            "#.##########", "#.##########", "#.##########",
            "#S##########", "############", "############"
        };
        assertRegla(plano, "R7:");
    }

    @Test
    void rechazaCantidadesIncorrectasR8() {
        assertRegla(reemplazar(PLANO_VALIDO, 5, 8, '.'), "R8:");
    }

    @Test
    void rechazaSalidaQueNoEsLaMasLejanaR9() {
        String[] plano = reemplazar(PLANO_VALIDO, 7, 9, '.');
        plano = reemplazar(plano, 1, 3, 'S');
        assertRegla(plano, "R9:");
    }

    @Test
    void rechazaDemasiadaAguaYLavaR10() {
        String[] plano = PLANO_VALIDO.clone();
        int reemplazos = 0;
        for (int fila = 0; fila < plano.length && reemplazos < 13; fila++) {
            char[] caracteres = plano[fila].toCharArray();
            for (int columna = 0;
                    columna < caracteres.length && reemplazos < 13; columna++) {
                if (caracteres[columna] == '.') {
                    caracteres[columna] = '~';
                    reemplazos++;
                }
            }
            plano[fila] = new String(caracteres);
        }
        assertRegla(plano, "R10:");
    }

    @Test
    void rechazaMonstruoJuntoALaEntradaR11() {
        String[] plano = reemplazar(PLANO_VALIDO, 7, 2, '.');
        plano = reemplazar(plano, 1, 2, 'M');
        assertRegla(plano, "R11:");
    }

    private ResultadoDeValidacion validar(String[] plano) {
        return validador.validar(plano, new ParametrosDeGeneracion(
                Dificultad.MEDIO, 9, 12, 7L, 1, 1, true));
    }

    private void assertRegla(String[] plano, String regla) {
        ResultadoDeValidacion resultado = validar(plano);
        assertFalse(resultado.esValido());
        assertTrue(resultado.errores().stream()
                .anyMatch(error -> error.startsWith(regla)),
                () -> "Se esperaba " + regla + " en " + resultado.errores());
    }

    private String[] reemplazar(
            String[] original, int fila, int columna, char simbolo) {
        String[] copia = original.clone();
        char[] caracteres = copia[fila].toCharArray();
        caracteres[columna] = simbolo;
        copia[fila] = new String(caracteres);
        return copia;
    }
}
