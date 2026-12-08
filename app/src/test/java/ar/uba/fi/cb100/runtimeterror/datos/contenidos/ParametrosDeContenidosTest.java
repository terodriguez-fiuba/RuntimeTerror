package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ParametrosDeContenidosTest {
    @Test
    void permitePisoGratuitoSinInventarCantidadesPorDefecto() {
        var parametros = new ParametrosDeContenidos(0, 40, 12, 8, 5);
        assertEquals(0, parametros.costoPiso());
        assertEquals(40, parametros.energiaRecuperada());
        assertEquals(12, parametros.danioTrampa());
        assertEquals(8, parametros.pasosEscalador());
        assertEquals(5, parametros.pasosSomnifero());
    }

    @ParameterizedTest
    @CsvSource({"-1,1,1,1,1", "1,0,1,1,1", "1,-1,1,1,1", "1,1,0,1,1",
            "1,1,-1,1,1", "1,1,1,0,1", "1,1,1,-1,1", "1,1,1,1,0", "1,1,1,1,-1"})
    void rechazaCostosNegativosCantidadesYDuracionesNoPositivas(
            int costo, int energia, int danio, int escalador, int somnifero) {
        assertThrows(IllegalArgumentException.class,
                () -> new ParametrosDeContenidos(costo, energia, danio, escalador, somnifero));
    }
}
