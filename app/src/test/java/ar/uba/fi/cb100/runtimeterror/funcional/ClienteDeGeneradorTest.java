package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeGeneracion;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class ClienteDeGeneradorTest {

    @Test
    void enviaElContratoVersionadoYDevuelveElPlano() {
        GeneradorCapturador generador = new GeneradorCapturador(respuestaValida());
        ClienteDeGenerador cliente = new ClienteDeGenerador(generador);
        ParametrosDeGeneracion parametros = new ParametrosDeGeneracion(
                Dificultad.FACIL, 5, 5, 1234L, 0, 0, true);

        String[] plano = cliente.pedirPlano(parametros);

        JsonObject solicitud = JsonParser.parseString(
                generador.solicitud()).getAsJsonObject();
        assertEquals(1, solicitud.get("version").getAsInt());
        assertEquals("FACIL", solicitud.get("dificultad").getAsString());
        assertEquals(5, solicitud.get("filas").getAsInt());
        assertEquals(5, solicitud.get("columnas").getAsInt());
        assertEquals(1234L, solicitud.get("semilla").getAsLong());
        assertEquals(0, solicitud.get("cofres").getAsInt());
        assertEquals(0, solicitud.get("monstruos").getAsInt());
        assertEquals(true, solicitud.get("conSalida").getAsBoolean());
        assertArrayEquals(new String[]{
                "#####", "#E..#", "#.#S#", "#...#", "#####"
        }, plano);
    }

    @Test
    void conservaUnaSemillaNulaEnLaSolicitud() {
        GeneradorCapturador generador = new GeneradorCapturador(respuestaValida());
        ClienteDeGenerador cliente = new ClienteDeGenerador(generador);

        cliente.pedirPlano(new ParametrosDeGeneracion(
                Dificultad.FACIL, 5, 5, null, 0, 0, true));

        JsonObject solicitud = JsonParser.parseString(
                generador.solicitud()).getAsJsonObject();
        assertEquals(true, solicitud.get("semilla").isJsonNull());
    }

    @Test
    void rechazaRespuestasInvalidas() {
        ParametrosDeGeneracion parametros = new ParametrosDeGeneracion(
                Dificultad.FACIL, 5, 5, 1L, 0, 0, true);

        assertThrows(IllegalArgumentException.class,
                () -> new ClienteDeGenerador(json -> "").pedirPlano(parametros));
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteDeGenerador(json -> "{mal json")
                        .pedirPlano(parametros));
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteDeGenerador(json -> respuestaValida()
                        .replace("\"version\": 1", "\"version\": 2"))
                        .pedirPlano(parametros));
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteDeGenerador(json -> respuestaValida()
                        .replace("\"plano\"", "\"otro\""))
                        .pedirPlano(parametros));
    }

    @Test
    void rechazaColaboradoresYParametrosNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> new ClienteDeGenerador(null));
        ClienteDeGenerador cliente = new ClienteDeGenerador(
                json -> respuestaValida());
        assertThrows(IllegalArgumentException.class,
                () -> cliente.pedirPlano(null));
    }

    private static String respuestaValida() {
        return """
                {
                  "version": 1,
                  "generador": "RuntimeTerror",
                  "parametros": {
                    "version": 1,
                    "dificultad": "FACIL",
                    "filas": 5,
                    "columnas": 5,
                    "semilla": 1234,
                    "cofres": 0,
                    "monstruos": 0,
                    "conSalida": true
                  },
                  "entrada": {"fila": 2, "columna": 2},
                  "salida": {"fila": 3, "columna": 4},
                  "plano": ["#####", "#E..#", "#.#S#", "#...#", "#####"]
                }
                """;
    }

    private static final class GeneradorCapturador
            implements GeneradorDeLaberinto {
        private final String respuesta;
        private String solicitud;

        private GeneradorCapturador(String respuesta) {
            this.respuesta = respuesta;
        }

        @Override
        public String generar(String parametrosJson) {
            solicitud = parametrosJson;
            return respuesta;
        }

        private String solicitud() {
            return solicitud;
        }
    }
}
