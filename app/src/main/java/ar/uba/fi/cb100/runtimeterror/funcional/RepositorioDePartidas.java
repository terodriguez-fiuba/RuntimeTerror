package ar.uba.fi.cb100.runtimeterror.funcional;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Random;
import java.util.function.Function;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;

/**
 * Guarda y reconstruye partidas completas.
 */
public class RepositorioDePartidas {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    /** Escribe el JSON con sangría para que se lea a ojo, y deja el = de Base64 tal cual (sin escaparlo). */
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping() // Elimina el escape de "=" en Base64, que es innecesario y queda feo.
            .create();

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Costos costos;
    private final Function<Random, Catalogo<Monstruo>> catalogoDeMonstruos;
    private final Function<Random, Catalogo<Aplicable>> catalogoDeContenidos;
    private final Catalogo<Usable> catalogoDeUsables;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Recibe lo necesario para rearmar una partida al cargarla.
     * Los catálogos de monstruos y de contenidos no llegan armados sino como "recetas" (reciben un
     * Random y devuelven el catálogo), porque al cargar hay que armarlos con el Random restaurado,
     * no con el de la partida nueva. El de los objetos de la mochila llega armado: no usa el Random.
     * @param costos               costos del terreno, para volver a crear las celdas
     * @param catalogoDeMonstruos  arma el catálogo de monstruos con un Random dado
     * @param catalogoDeContenidos arma el catálogo de contenidos de los cofres con un Random dado
     * @param catalogoDeUsables    crea los objetos de la mochila por su id
     */
    public RepositorioDePartidas(Costos costos,
                                 Function<Random, Catalogo<Monstruo>> catalogoDeMonstruos,
                                 Function<Random, Catalogo<Aplicable>> catalogoDeContenidos,
                                 Catalogo<Usable> catalogoDeUsables) {
        ValidacionesUtiles.validarDistintoDeNull(costos, "costos");
        ValidacionesUtiles.validarDistintoDeNull(catalogoDeMonstruos, "catalogoDeMonstruos");
        ValidacionesUtiles.validarDistintoDeNull(catalogoDeContenidos, "catalogoDeContenidos");
        ValidacionesUtiles.validarDistintoDeNull(catalogoDeUsables, "catalogoDeUsables");
        this.costos = costos;
        this.catalogoDeMonstruos = catalogoDeMonstruos;
        this.catalogoDeContenidos = catalogoDeContenidos;
        this.catalogoDeUsables = catalogoDeUsables;
    }

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Pasa el Random entero (con todo lo que ya sorteó) a un texto que se puede escribir en el JSON.
     * Guardarlo no lo avanza: sigue sorteando igual que antes.
     * @param random el Random de la partida
     * @return el Random convertido a texto
     */
    static String randomATexto(Random random) {
        ValidacionesUtiles.validarDistintoDeNull(random, "random");

        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream escritor = new ObjectOutputStream(bytes)) {
            escritor.writeObject(random);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar el Random.", e);
        }

        return Base64.getEncoder().encodeToString(bytes.toByteArray());
    }

    /**
     * Hace el camino inverso de randomATexto: devuelve el Random tal como estaba al guardarlo.
     * El Random devuelto sigue sorteando desde donde había quedado el original.
     * @param texto el Random guardado como texto
     * @return el Random restaurado
     * @throws IllegalArgumentException si el texto no contiene un Random
     */
    static Random textoARandom(String texto) {
        ValidacionesUtiles.validarDistintoDeNull(texto, "texto");

        try {
            byte[] bytes = Base64.getDecoder().decode(texto);
            try (ObjectInputStream lector = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
                return (Random) lector.readObject();
            }
        } catch (IOException | ClassNotFoundException | ClassCastException | IllegalArgumentException e) {
            throw new IllegalArgumentException("El texto guardado no contiene un Random válido.", e);
        }
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Guarda una partida completa en la ruta indicada.
     * @param partida estado de la partida a guardar
     * @param ruta ruta del archivo de destino
     */
    public void guardar(PartidaDeMazmorra partida, String ruta) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        guardar(partida, Carrera.deUnaPartida(partida.getDificultad()), ruta);
    }

    /**
     * Guarda la partida junto con la carrera a la que pertenece (en qué nivel va y
     * cuánto lleva acumulado), para retomarla a mitad.
     */
    public void guardar(PartidaDeMazmorra partida, Carrera carrera, String ruta) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        ValidacionesUtiles.validarDistintoDeNull(carrera, "carrera");
        validarRuta(ruta);

        PartidaGuardada guardada = PartidaGuardada.de(partida, carrera);

        try (Writer escritor = Files.newBufferedWriter(Path.of(ruta))) {
            GSON.toJson(guardada, escritor);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la partida en " + ruta, e);
        }
    }

    /**
     * Carga una partida y reconstruye sus componentes con los catálogos.
     * El orden importa: primero el Random, después los catálogos con ese mismo Random,
     * después la mazmorra y al final la partida. Nunca se crea un Random nuevo.
     * @param ruta ruta del archivo guardado
     * @return partida reconstruida
     * @throws UncheckedIOException si el archivo no se puede leer
     * @throws IllegalArgumentException si el archivo no tiene una partida guardada válida
     */
    public PartidaDeMazmorra cargar(String ruta) {
        validarRuta(ruta);
        PartidaGuardada guardada = leer(Path.of(ruta));

        Random random = textoARandom(guardada.random());
        Catalogo<Monstruo> monstruos = catalogoDeMonstruos.apply(random);
        Catalogo<Aplicable> contenidos = catalogoDeContenidos.apply(random);

        Mazmorra mazmorra = guardada.mazmorra().crearMazmorra(new FabricaDeCeldas(costos), monstruos, contenidos);
        // Los efectos usan el costo del piso (el Zapato hace que el agua cueste lo mismo que el piso).
        return guardada.crearPartida(mazmorra, random, catalogoDeUsables, CatalogoDeEfectos.crear(costos.piso()));
    }

    /**
     * La carrera de la partida guardada. Si el archivo es de antes del modo carrera,
     * una partida suelta de su dificultad.
     */
    public Carrera cargarCarrera(String ruta) {
        validarRuta(ruta);
        return leer(Path.of(ruta)).carreraOSuelta();
    }

    /**
     * Borra la partida guardada, para que una partida que ya terminó no se pueda retomar.
     * Si el archivo no existe no hace nada.
     * @param ruta ruta del archivo guardado
     * @throws UncheckedIOException si el archivo existe pero no se puede borrar
     */
    public void borrar(String ruta) {
        validarRuta(ruta);
        try {
            Files.deleteIfExists(Path.of(ruta));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo borrar la partida de " + ruta, e);
        }
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Lee el archivo con Gson y lo pasa a PartidaGuardada.
     * @param archivo el archivo guardado
     * @return los datos de la partida
     */
    private PartidaGuardada leer(Path archivo) {
        try (Reader lector = Files.newBufferedReader(archivo)) {
            PartidaGuardada guardada = GSON.fromJson(lector, PartidaGuardada.class);
            ValidacionesUtiles.validarDistintoDeNull(guardada, "partida guardada");
            return guardada;
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer la partida de " + archivo, e);
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("El archivo " + archivo + " no tiene una partida guardada válida.", e);
        }
    }

    /**
     * Lanza una excepción si la ruta es null o está en blanco.
     * @param ruta ruta del archivo
     */
    private void validarRuta(String ruta) {
        ValidacionesUtiles.validarDistintoDeNull(ruta, "ruta");
        ValidacionesUtiles.validarFalso(ruta.isBlank(), "La ruta no puede estar vacía");
    }
}
