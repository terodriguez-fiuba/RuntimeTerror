package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.Ranking;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

/**
 * Lee y guarda el ranking en un archivo.
 */
public class RepositorioDeRanking {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    private static final Gson GSON = new Gson();

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Carga el ranking guardado en la ruta indicada.
     * @param ruta ruta del archivo de ranking
     * @return ranking leído, o un ranking vacío si el archivo no existe
     * @throws IllegalArgumentException si la ruta es nula o vacía, o si el archivo no tiene un ranking válido
     * @throws UncheckedIOException si el archivo existe pero no se puede leer
     */
    public Ranking cargar(String ruta) {
        validarRuta(ruta);
        Ranking ranking = new Ranking();
        Path archivo = Path.of(ruta);
        if (!Files.isRegularFile(archivo)) {
            return ranking;
        }

        try (Reader lector = Files.newBufferedReader(archivo)) {
            EntradaDeRanking[] entradas = GSON.fromJson(lector, EntradaDeRanking[].class);
            if (entradas != null) {
                for (EntradaDeRanking entrada : entradas) {
                    ranking.agregar(entrada);
                }
            }
            return ranking;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer el ranking de " + ruta, e);
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("El archivo " + ruta + " no tiene un ranking válido.", e);
        }
    }

    /**
     * Guarda el ranking en la ruta indicada.
     * @param ranking ranking que se guarda
     * @param ruta ruta del archivo de destino
     * @throws IllegalArgumentException si el ranking es nulo o la ruta es nula o vacía
     * @throws UncheckedIOException si no se puede escribir el archivo
     */
    public void guardar(Ranking ranking, String ruta) {
        ValidacionesUtiles.validarDistintoDeNull(ranking, "ranking");
        validarRuta(ruta);
        Path archivo = Path.of(ruta);

        try (Writer escritor = Files.newBufferedWriter(archivo)) {
            GSON.toJson(ranking.todas(), escritor);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el ranking en " + ruta, e);
        }
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Valida que la ruta no sea nula ni esté vacía.
     * @param ruta ruta que se valida
     * @throws IllegalArgumentException si la ruta es nula o vacía
     */
    private void validarRuta(String ruta) {
        ValidacionesUtiles.validarDistintoDeNull(ruta, "ruta");
        ValidacionesUtiles.validarFalso(ruta.isBlank(), "La ruta no puede estar vacía");
    }
}
