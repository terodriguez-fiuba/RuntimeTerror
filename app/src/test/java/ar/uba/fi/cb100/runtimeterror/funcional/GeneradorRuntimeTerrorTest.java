package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeGeneracion;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;
import ar.uba.fi.cb100.runtimeterror.datos.ResultadoDeValidacion;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GeneradorRuntimeTerrorTest {
    private final GeneradorRuntimeTerror generador = new GeneradorRuntimeTerror();

    @Test
    void generaPlanosValidosEnTresDificultadesConVeinteSemillas() {
        ValidadorDePlanos validador = new ValidadorDePlanos();
        ClienteDeGenerador cliente = new ClienteDeGenerador(generador);
        for (Dificultad dificultad : Dificultad.values()) {
            for (long semilla = 1; semilla <= 20; semilla++) {
                ParametrosDeGeneracion parametros = parametros(dificultad, semilla, true);
                String[] plano = cliente.pedirPlano(parametros);
                ResultadoDeValidacion resultado = validador.validar(plano, parametros);
                String contexto = dificultad + " semilla " + semilla;
                assertTrue(resultado.esValido(), contexto + ": " + resultado.errores());
            }
        }
    }

    @Test
    void distintasSemillasProducenDistintosPlanos() {
        String[] primero = planoDe(solicitud(Dificultad.FACIL, 1L, true));
        String[] segundo = planoDe(solicitud(Dificultad.FACIL, 2L, true));
        assertFalse(Arrays.equals(primero, segundo));
    }

    @Test
    void laMismaSemillaProduceExactamenteLaMismaRespuesta() {
        String solicitud = solicitud(Dificultad.MEDIO, 9876L, true);
        assertEquals(generador.generar(solicitud), generador.generar(solicitud));
    }

    @Test
    void dejaCeldasTransitablesParaConectarCadaLado() {
        for (Dificultad dificultad : Dificultad.values()) {
            String[] plano = planoDe(solicitud(dificultad, 1L, true));
            int ultimaFila = plano.length - 2;
            int ultimaColumna = plano[0].length() - 2;
            assertAll(
                    () -> assertTrue(filaTransitable(plano[1])),
                    () -> assertTrue(filaTransitable(plano[ultimaFila])),
                    () -> assertTrue(columnaTransitable(plano, 1)),
                    () -> assertTrue(columnaTransitable(plano, ultimaColumna)));
        }
    }

    @Test
    void construyeLaMazmorraDificilCompletaConNuevePlanos() {
        ConstructorDeMazmorra constructor = new ConstructorDeMazmorra(
                new ClienteDeGenerador(generador),
                new ValidadorDePlanos(),
                new FabricaDeCeldas(new Costos(1, 3, 8)),
                new Catalogo<>(),
                new Catalogo<>(),
                new Random(1234));

        Mazmorra mazmorra = constructor.construir(
                Dificultad.DIFICIL,
                new ParametrosDificultad(3, 3, 15, 20, 0, 0));

        assertEquals(9, mazmorra.todosLosPlanos().size());
        assertEquals(24, mazmorra.getConexiones().size());
    }

    @Test
    void incluyeAguaYLavaSinSuperarElLimite() {
        for (Dificultad dificultad : Dificultad.values()) {
            String[] plano = planoDe(solicitud(dificultad, 1L, true));
            long agua = contar(plano, '~');
            long lava = contar(plano, '^');
            long transitables = Arrays.stream(plano).flatMapToInt(String::chars)
                    .filter(simbolo -> simbolo != '#').count();
            assertAll(
                    () -> assertTrue(agua > 0),
                    () -> assertTrue(lava > 0),
                    () -> assertTrue((agua + lava) * 100 <= transitables * 25));
        }
    }

    @Test
    void respondeConContratoVersionadoYCoordenadasDesdeUno() {
        JsonObject respuesta = respuesta(solicitud(Dificultad.FACIL, 1234L, true));
        assertAll(
                () -> assertEquals(1, respuesta.get("version").getAsInt()),
                () -> assertEquals("RuntimeTerror", respuesta.get("generador").getAsString()),
                () -> assertEquals(1, respuesta.getAsJsonObject("parametros").get("version").getAsInt()),
                () -> assertTrue(respuesta.getAsJsonObject("entrada").get("fila").getAsInt() >= 1),
                () -> assertTrue(respuesta.getAsJsonObject("entrada").get("columna").getAsInt() >= 1),
                () -> assertTrue(respuesta.get("salida").isJsonObject()),
                () -> assertEquals(25, respuesta.getAsJsonArray("plano").size()));
    }

    @Test
    void sinSalidaDevuelveSalidaNulaYSinSimbolo() {
        JsonObject respuesta = respuesta(solicitud(Dificultad.FACIL, 1234L, false));
        assertTrue(respuesta.get("salida").isJsonNull());
        assertTrue(respuesta.getAsJsonArray("plano").asList().stream()
                .noneMatch(fila -> fila.getAsString().contains("S")));
    }

    @Test
    void rechazaSolicitudesInvalidasOImposibles() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> generador.generar(null)),
                () -> assertThrows(IllegalArgumentException.class, () -> generador.generar("{mal json")),
                () -> assertThrows(IllegalArgumentException.class, () -> generador.generar("{}")),
                () -> assertThrows(IllegalArgumentException.class, () -> generador.generar(
                        solicitud(Dificultad.FACIL, 1L, true).replace("\"version\": 1", "\"version\": 2"))),
                () -> assertThrows(IllegalArgumentException.class, () -> generador.generar(
                        solicitud(Dificultad.FACIL, 1L, true).replace("\"filas\": 25", "\"filas\": 4"))),
                () -> assertThrows(IllegalArgumentException.class, () -> generador.generar(
                        solicitud(Dificultad.FACIL, 1L, true).replace("\"cofres\": 12", "\"cofres\": 500"))));
    }

    private ParametrosDeGeneracion parametros(Dificultad dificultad, long semilla, boolean conSalida) {
        return new ParametrosDeGeneracion(dificultad, 25, 40, semilla, 12, 4, conSalida);
    }

    private String solicitud(Dificultad dificultad, Long semilla, boolean conSalida) {
        return """
                {
                  "version": 1,
                  "dificultad": "%s",
                  "filas": 25,
                  "columnas": 40,
                  "semilla": %s,
                  "cofres": 12,
                  "monstruos": 4,
                  "conSalida": %s
                }
                """.formatted(dificultad, semilla, conSalida);
    }

    private JsonObject respuesta(String solicitud) {
        return JsonParser.parseString(generador.generar(solicitud)).getAsJsonObject();
    }

    private String[] planoDe(String solicitud) {
        JsonArray plano = respuesta(solicitud).getAsJsonArray("plano");
        String[] filas = new String[plano.size()];
        for (int indice = 0; indice < plano.size(); indice++) {
            filas[indice] = plano.get(indice).getAsString();
        }
        return filas;
    }

    private boolean filaTransitable(String fila) {
        return fila.substring(1, fila.length() - 1).chars().anyMatch(simbolo -> simbolo != '#');
    }

    private boolean columnaTransitable(String[] plano, int columna) {
        for (int fila = 1; fila < plano.length - 1; fila++) {
            if (plano[fila].charAt(columna) != '#') {
                return true;
            }
        }
        return false;
    }

    private long contar(String[] plano, char simbolo) {
        return Arrays.stream(plano).flatMapToInt(String::chars)
                .filter(actual -> actual == simbolo).count();
    }
}
