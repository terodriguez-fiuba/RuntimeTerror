package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeGeneracion;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

/**
 * Adapta los parámetros del juego al contrato JSON del generador y convierte
 * su respuesta en filas de un plano.
 */
public class ClienteDeGenerador {
    private static final int VERSION = 1;
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private final GeneradorDeLaberinto generador;

    /**
     * Crea un cliente para el generador indicado.
     *
     * @param generador generador propio o recibido de otro grupo
     * @throws IllegalArgumentException si {@code generador} es {@code null}
     */
    public ClienteDeGenerador(GeneradorDeLaberinto generador) {
        ValidacionesUtiles.validarDistintoDeNull(generador, "generador");
        this.generador = generador;
    }

    /**
     * Solicita un plano usando la versión 1 del contrato de intercambio.
     *
     * <p>Precondición: {@code parametros} no es {@code null}.</p>
     * <p>Postcondición: devuelve las filas informadas por el generador sin
     * modificarlas.</p>
     *
     * @param parametros parámetros de generación del plano
     * @return filas del plano generado
     * @throws IllegalArgumentException si {@code parametros} es {@code null}
     * @throws IllegalArgumentException si la respuesta no respeta el contrato
     *         JSON versión 1
     */
    public String[] pedirPlano(ParametrosDeGeneracion parametros) {
        ValidacionesUtiles.validarDistintoDeNull(parametros, "parametros");

        String respuesta = generador.generar(serializar(parametros));
        return leerPlano(respuesta);
    }

    private String serializar(ParametrosDeGeneracion parametros) {
        JsonObject json = new JsonObject();
        json.addProperty("version", VERSION);
        json.addProperty("dificultad", parametros.dificultad().name());
        json.addProperty("filas", parametros.filas());
        json.addProperty("columnas", parametros.columnas());
        if (parametros.semilla() == null) {
            json.add("semilla", null);
        } else {
            json.addProperty("semilla", parametros.semilla());
        }
        json.addProperty("cofres", parametros.cofres());
        json.addProperty("monstruos", parametros.monstruos());
        json.addProperty("conSalida", parametros.conSalida());
        return GSON.toJson(json);
    }

    private String[] leerPlano(String respuesta) {
        ValidacionesUtiles.validarFalso(respuesta == null || respuesta.isBlank(),
                "El generador devolvió una respuesta vacía");

        try {
            JsonObject json = GSON.fromJson(respuesta, JsonObject.class);
            validarCabecera(json);
            JsonArray plano = obtenerArreglo(json, "plano");
            String[] filas = new String[plano.size()];
            for (int i = 0; i < plano.size(); i++) {
                JsonElement fila = plano.get(i);
                ValidacionesUtiles.validarFalso(!fila.isJsonPrimitive() || !fila.getAsJsonPrimitive().isString(),
                        "Cada fila del plano debe ser una cadena");
                filas[i] = fila.getAsString();
            }
            return filas;
        } catch (JsonParseException | IllegalStateException excepcion) {
            throw new IllegalArgumentException(
                    "La respuesta del generador no es un JSON válido", excepcion);
        }
    }

    private void validarCabecera(JsonObject json) {
        ValidacionesUtiles.validarFalso(json == null, "La respuesta del generador debe ser un objeto JSON");
        ValidacionesUtiles.validarFalso(!json.has("version") || json.get("version").getAsInt() != VERSION,
                "La versión de la respuesta debe ser 1");
        ValidacionesUtiles.validarFalso(!json.has("generador") || json.get("generador").getAsString().isBlank(),
                "La respuesta debe identificar al generador");
        ValidacionesUtiles.validarFalso(!json.has("parametros") || !json.get("parametros").isJsonObject(),
                "La respuesta debe incluir los parámetros utilizados");
        ValidacionesUtiles.validarFalso(!json.has("entrada") || !json.get("entrada").isJsonObject(),
                "La respuesta debe incluir la entrada");
        ValidacionesUtiles.validarFalso(!json.has("salida"), "La respuesta debe incluir la salida o null");
    }

    private JsonArray obtenerArreglo(JsonObject json, String campo) {
        ValidacionesUtiles.validarFalso(!json.has(campo) || !json.get(campo).isJsonArray(),
                "La respuesta debe incluir el arreglo " + campo);
        return json.getAsJsonArray(campo);
    }
}
