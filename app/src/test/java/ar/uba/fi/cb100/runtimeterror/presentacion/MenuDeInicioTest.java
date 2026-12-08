package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Desgaste;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeCofres;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeMonstruos;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;

import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * El texto de cada dificultad, que comparten el menú por consola y el gráfico.
 */
class MenuDeInicioTest {

    private final Configuracion configuracion = new Configuracion(100, new Costos(1, 3, 8), null,
            new ParametrosDificultad(1, 1, 25, 40, 12, 4),
            new ParametrosDificultad(1, 3, 15, 20, 6, 6),
            new ParametrosDificultad(3, 3, 15, 20, 3, 10),
            new ParametrosDeCofres(20, 25, 10, 10), new ParametrosDeMonstruos(3),
            Map.of(Dificultad.FACIL, Desgaste.NINGUNO, Dificultad.MEDIO, new Desgaste(10),
                    Dificultad.DIFICIL, new Desgaste(5)));

    @Test
    void conUnSoloPlanoLoDiceEnSingular() {
        assertEquals("FACIL: 1 plano de 25 × 40, 12 cofres y 4 monstruos",
                MenuDeInicio.descripcion(Dificultad.FACIL, configuracion));
    }

    @Test
    void losPlanosSonTablerosPorPisos() {
        assertEquals("MEDIO: 3 planos de 15 × 20, 6 cofres y 6 monstruos",
                MenuDeInicio.descripcion(Dificultad.MEDIO, configuracion));
        assertEquals("DIFICIL: 9 planos de 15 × 20, 3 cofres y 10 monstruos",
                MenuDeInicio.descripcion(Dificultad.DIFICIL, configuracion));
    }
}
