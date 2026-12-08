package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Desgaste;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeCofres;

class LectorDeConfiguracionTest {

    private static final String JSON = """
            {
              "energiaInicial": 100,
              "costos": { "piso": 1, "agua": 3, "lava": 8 },
              "semilla": null,
              "dificultades": {
                "FACIL": { "tableros": 1, "pisos": 1, "filas": 25, "columnas": 40, "cofres": 12, "monstruos": 4 },
                "MEDIO": { "tableros": 1, "pisos": 3, "filas": 15, "columnas": 20, "cofres": 6, "monstruos": 6 },
                "DIFICIL": { "tableros": 3, "pisos": 3, "filas": 15, "columnas": 20, "cofres": 3, "monstruos": 10 }
              },
              "cofres": { "danioTrampa": 20, "energiaRecuperada": 25, "pasosEscalador": 10, "pasosSomnifero": 7 },
              "monstruos": { "radioGuardian": 3 },
              "cansancio": { "FACIL": 0, "MEDIO": 10, "DIFICIL": 5 }
            }
            """;

    @TempDir
    Path directorioTemporal;

    @Test
    void leeConfiguracionConSemillaNula() throws IOException {
        Path archivo = escribirConfiguracion(JSON);

        Configuracion configuracion = new LectorDeConfiguracion().leer(archivo.toString());

        assertEquals(100, configuracion.energiaInicial());
        assertEquals(1, configuracion.costos().piso());
        assertEquals(3, configuracion.costos().agua());
        assertEquals(8, configuracion.costos().lava());
        assertNull(configuracion.semilla());
        assertEquals(1, configuracion.facil().tableros());
        assertEquals(25, configuracion.facil().filas());
        assertEquals(3, configuracion.medio().pisos());
        assertEquals(6, configuracion.medio().monstruos());
        assertEquals(3, configuracion.dificil().tableros());
        assertEquals(10, configuracion.dificil().monstruos());
    }

    @Test
    void leeSemillaNumerica() throws IOException {
        Path archivo = escribirConfiguracion(JSON.replace("\"semilla\": null", "\"semilla\": 12345"));

        Configuracion configuracion = new LectorDeConfiguracion().leer(archivo.toString());

        assertEquals(12345L, configuracion.semilla());
    }

    @Test
    void rechazaUnaRutaInexistente() {
        Path archivoInexistente = directorioTemporal.resolve("no-existe.json");

        assertThrows(IllegalArgumentException.class,
                () -> new LectorDeConfiguracion().leer(archivoInexistente.toString()));
    }

    @Test
    void rechazaJsonMalFormado() throws IOException {
        Path archivo = escribirConfiguracion("{ \"energiaInicial\": ");

        assertThrows(IllegalArgumentException.class,
                () -> new LectorDeConfiguracion().leer(archivo.toString()));
    }

    @Test
    void rechazaCampoRequeridoAusente() throws IOException {
        String jsonSinEnergia = JSON.replace("\"energiaInicial\": 100,", "");
        Path archivo = escribirConfiguracion(jsonSinEnergia);

        assertThrows(IllegalArgumentException.class,
                () -> new LectorDeConfiguracion().leer(archivo.toString()));
    }

    @Test
    void rechazaCostoDeAguaNegativo() throws IOException {
        String jsonConCostoNegativo = JSON.replace("\"agua\": 3", "\"agua\": -1");
        Path archivo = escribirConfiguracion(jsonConCostoNegativo);

        assertThrows(IllegalArgumentException.class,
                () -> new LectorDeConfiguracion().leer(archivo.toString()));
    }

    @Test
    void rechazaEnergiaInicialNoPositiva() throws IOException {
        String jsonSinEnergia = JSON.replace("\"energiaInicial\": 100", "\"energiaInicial\": 0");
        Path archivo = escribirConfiguracion(jsonSinEnergia);

        assertThrows(IllegalArgumentException.class,
                () -> new LectorDeConfiguracion().leer(archivo.toString()));
    }

    // ----- cofres, monstruos y cansancio -----

    @Test
    void leeLosValoresDeLosCofres() throws IOException {
        Configuracion configuracion = new LectorDeConfiguracion().leer(escribirConfiguracion(JSON).toString());

        assertEquals(new ParametrosDeCofres(20, 25, 10, 7), configuracion.cofres());
    }

    @Test
    void leeElRadioDelGuardian() throws IOException {
        Configuracion configuracion = new LectorDeConfiguracion().leer(escribirConfiguracion(JSON).toString());

        assertEquals(3, configuracion.monstruos().radioGuardian());
    }

    @Test
    void leeElCansancioDeCadaDificultad() throws IOException {
        Configuracion configuracion = new LectorDeConfiguracion().leer(escribirConfiguracion(JSON).toString());

        assertEquals(Desgaste.NINGUNO, configuracion.cansancioPara(Dificultad.FACIL));
        assertEquals(new Desgaste(10), configuracion.cansancioPara(Dificultad.MEDIO));
        assertEquals(new Desgaste(5), configuracion.cansancioPara(Dificultad.DIFICIL));
    }

    @Test
    void rechazaQueFalteElBloqueDeLosCofres() throws IOException {
        String sinCofres = JSON.replaceAll("\"cofres\": \\{ \"danioTrampa\"[^}]*},", "");
        Path archivo = escribirConfiguracion(sinCofres);

        assertThrows(IllegalArgumentException.class, () -> new LectorDeConfiguracion().leer(archivo.toString()));
    }

    @Test
    void rechazaUnValorDeCofreQueNoSeaPositivo() throws IOException {
        Path archivo = escribirConfiguracion(JSON.replace("\"danioTrampa\": 20", "\"danioTrampa\": 0"));

        assertThrows(IllegalArgumentException.class, () -> new LectorDeConfiguracion().leer(archivo.toString()));
    }

    @Test
    void rechazaQueFalteElCansancioDeUnaDificultad() throws IOException {
        Path archivo = escribirConfiguracion(JSON.replace(", \"DIFICIL\": 5", ""));

        assertThrows(IllegalArgumentException.class, () -> new LectorDeConfiguracion().leer(archivo.toString()));
    }

    @Test
    void rechazaUnCansancioNegativo() throws IOException {
        Path archivo = escribirConfiguracion(JSON.replace("\"MEDIO\": 10", "\"MEDIO\": -1"));

        assertThrows(IllegalArgumentException.class, () -> new LectorDeConfiguracion().leer(archivo.toString()));
    }

    @Test
    void elConfiguracionJsonDelJuegoSeLeeEntero() {
        // El archivo real de la raíz del proyecto (los tests corren desde app/).
        Path real = Path.of("..", "configuracion.json");

        Configuracion configuracion = new LectorDeConfiguracion().leer(real.toString());

        assertEquals(new ParametrosDeCofres(20, 25, 10, 10), configuracion.cofres());
        assertEquals(3, configuracion.monstruos().radioGuardian());
        assertEquals(new Desgaste(10), configuracion.cansancioPara(Dificultad.MEDIO));
    }

    private Path escribirConfiguracion(String contenido) throws IOException {
        Path archivo = directorioTemporal.resolve("configuracion.json");
        return Files.writeString(archivo, contenido);
    }
}
