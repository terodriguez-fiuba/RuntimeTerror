package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

class ConfiguracionTest {

    private final Costos costos = new Costos(1, 3, 8);
    private final ParametrosDificultad facil = new ParametrosDificultad(1, 1, 25, 40, 12, 4);
    private final ParametrosDificultad medio = new ParametrosDificultad(1, 3, 15, 20, 6, 6);
    private final ParametrosDificultad dificil = new ParametrosDificultad(3, 3, 15, 20, 3, 10);
    private final ParametrosDeCofres cofres = new ParametrosDeCofres(20, 25, 10, 10);
    private final ParametrosDeMonstruos monstruos = new ParametrosDeMonstruos(3);
    private final Map<Dificultad, Desgaste> cansancio = Map.of(
            Dificultad.FACIL, Desgaste.NINGUNO,
            Dificultad.MEDIO, new Desgaste(10),
            Dificultad.DIFICIL, new Desgaste(5));
    private final Configuracion configuracion =
            new Configuracion(100, costos, null, facil, medio, dificil, cofres, monstruos, cansancio);

    @Test
    void devuelveParametrosDeCadaDificultad() {
        assertSame(facil, configuracion.para(Dificultad.FACIL));
        assertSame(medio, configuracion.para(Dificultad.MEDIO));
        assertSame(dificil, configuracion.para(Dificultad.DIFICIL));
    }

    @Test
    void rechazaDificultadNula() {
        assertThrows(IllegalArgumentException.class, () -> configuracion.para(null));
    }

    @Test
    void rechazaEnergiaInicialNoPositiva() {
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(0, costos, null, facil, medio, dificil, cofres, monstruos, cansancio));
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(-1, costos, null, facil, medio, dificil, cofres, monstruos, cansancio));
    }

    @Test
    void rechazaDatosRequeridosNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(100, null, null, facil, medio, dificil, cofres, monstruos, cansancio));
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(100, costos, null, null, medio, dificil, cofres, monstruos, cansancio));
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(100, costos, null, facil, null, dificil, cofres, monstruos, cansancio));
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(100, costos, null, facil, medio, null, cofres, monstruos, cansancio));
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(100, costos, null, facil, medio, dificil, null, monstruos, cansancio));
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(100, costos, null, facil, medio, dificil, cofres, null, cansancio));
        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(100, costos, null, facil, medio, dificil, cofres, monstruos, null));
    }

    // ----- cansancio -----

    @Test
    void devuelveElCansancioDeCadaDificultad() {
        assertEquals(Desgaste.NINGUNO, configuracion.cansancioPara(Dificultad.FACIL));
        assertEquals(new Desgaste(10), configuracion.cansancioPara(Dificultad.MEDIO));
        assertEquals(new Desgaste(5), configuracion.cansancioPara(Dificultad.DIFICIL));
    }

    @Test
    void rechazaElCansancioDeUnaDificultadNula() {
        assertThrows(IllegalArgumentException.class, () -> configuracion.cansancioPara(null));
    }

    @Test
    void rechazaQueFalteElCansancioDeUnaDificultad() {
        Map<Dificultad, Desgaste> sinDificil = Map.of(
                Dificultad.FACIL, Desgaste.NINGUNO, Dificultad.MEDIO, new Desgaste(10));

        assertThrows(IllegalArgumentException.class,
                () -> new Configuracion(100, costos, null, facil, medio, dificil, cofres, monstruos, sinDificil));
    }

    @Test
    void cambiarElMapaDespuesDeCrearlaNoCambiaLaConfiguracion() {
        Map<Dificultad, Desgaste> modificable = new EnumMap<>(cansancio);
        Configuracion conCopia =
                new Configuracion(100, costos, null, facil, medio, dificil, cofres, monstruos, modificable);

        modificable.put(Dificultad.FACIL, new Desgaste(1));

        assertEquals(Desgaste.NINGUNO, conCopia.cansancioPara(Dificultad.FACIL));
    }
}
