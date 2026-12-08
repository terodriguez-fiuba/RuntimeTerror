package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Desgaste;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeCofres;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeMonstruos;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Lee la configuración del juego desde un archivo JSON.
 */
public class LectorDeConfiguracion {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    private static final Gson GSON = new Gson();

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Lee y convierte el archivo de configuración indicado. Si la ruta es nula, vacía o no apunta a un archivo legible, lanza una excepción.
     * @param ruta ruta del archivo JSON
     * @return configuración leída
     * @throws UncheckedIOException si el archivo no se puede leer
     * @throws IllegalArgumentException si la ruta o el contenido del archivo no son válidos
     */
    public Configuracion leer(String ruta) {
        ValidacionesUtiles.validarFalso(ruta == null || ruta.isBlank(), "La ruta no puede ser nula o vacía");
        Path archivo = Path.of(ruta);
        ValidacionesUtiles.validarFalso(!Files.isRegularFile(archivo) || !Files.isReadable(archivo),
                "La ruta no apunta a un archivo legible: " + ruta);

        try (Reader lector = Files.newBufferedReader(archivo)) {
            JsonObject json = JsonParser.parseReader(lector).getAsJsonObject();
            return convertirConfiguracion(json);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer la configuración de " + ruta, e);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("El archivo " + ruta + " no tiene una configuración válida.", e);
        }
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Convierte el objeto JSON completo en una configuración.
     * @param json objeto con los datos de configuración
     * @return configuración construida
     */
    private Configuracion convertirConfiguracion(JsonObject json) {
        JsonObject dificultades = json.getAsJsonObject("dificultades");
        return new Configuracion(
                json.get("energiaInicial").getAsInt(),
                leerCostos(json.getAsJsonObject("costos")),
                leerSemilla(json),
                leerDificultad(dificultades, "FACIL"),
                leerDificultad(dificultades, "MEDIO"),
                leerDificultad(dificultades, "DIFICIL"),
                GSON.fromJson(json.getAsJsonObject("cofres"), ParametrosDeCofres.class),
                GSON.fromJson(json.getAsJsonObject("monstruos"), ParametrosDeMonstruos.class),
                leerCansancio(json.getAsJsonObject("cansancio")));
    }

    /**
     * Lee cada cuántos movimientos se cansa el héroe en cada dificultad (0 = nunca).
     * Recorre las dificultades del enum, así una nueva no necesita otra línea acá.
     * @param json objeto con una clave por dificultad ("FACIL", "MEDIO", "DIFICIL")
     * @return el cansancio de cada dificultad
     */
    private Map<Dificultad, Desgaste> leerCansancio(JsonObject json) {
        Map<Dificultad, Desgaste> cansancio = new EnumMap<>(Dificultad.class);
        for (Dificultad dificultad : Dificultad.values()) {
            cansancio.put(dificultad, new Desgaste(json.get(dificultad.name()).getAsInt()));
        }
        return cansancio;
    }

    /**
     * Lee los costos de terreno del objeto JSON.
     * @param json objeto con los costos
     * @return costos configurados
     */
    private Costos leerCostos(JsonObject json) {
        return new Costos(
                json.get("piso").getAsInt(),
                json.get("agua").getAsInt(),
                json.get("lava").getAsInt());
    }

    /**
     * Lee la semilla o devuelve {@code null} si el JSON no la define.
     * @param json objeto raíz de configuración
     * @return semilla configurada o {@code null}
     */
    private Long leerSemilla(JsonObject json) {
        return json.get("semilla").isJsonNull()
                ? null
                : json.get("semilla").getAsLong();
    }

    /**
     * Lee los parámetros de una dificultad.
     * @param dificultades objeto JSON con las dificultades
     * @param nombre nombre de la dificultad
     * @return parámetros de la dificultad solicitada
     */
    private ParametrosDificultad leerDificultad(JsonObject dificultades, String nombre) {
        return GSON.fromJson(
                dificultades.getAsJsonObject(nombre),
                ParametrosDificultad.class);
    }
}
