package ar.uba.fi.cb100.runtimeterror.funcional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/** Generador autocontenido de planos compatibles con el Anexo B. */
public class GeneradorRuntimeTerror implements GeneradorDeLaberinto {
    private static final int VERSION = 1;
    private static final String NOMBRE = "RuntimeTerror";
    private static final int[][] DIRECCIONES = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };
    private static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .create();

    private enum Nivel {
        FACIL(35, 4), MEDIO(39, 10), DIFICIL(43, 16);

        private final int porcentajePiso;
        private final int porcentajePeligros;

        Nivel(int porcentajePiso, int porcentajePeligros) {
            this.porcentajePiso = porcentajePiso;
            this.porcentajePeligros = porcentajePeligros;
        }
    }

    private record Posicion(int fila, int columna) { }

    private record SalaInterna(
            int fila, int columna, int alto, int ancho) {

        Posicion centro() {
            return new Posicion(fila + alto / 2, columna + ancho / 2);
        }
    }

    /** Pila usada por el DFS que conecta salas con backtracking. */
    private static final class Pila<T> {
        private final Deque<T> elementos = new ArrayDeque<>();

        void apilar(T elemento) {
            elementos.push(elemento);
        }

        T desapilar() {
            return elementos.pop();
        }

        T tope() {
            return elementos.peek();
        }

        boolean estaVacia() {
            return elementos.isEmpty();
        }
    }

    /**
     * Genera un plano y su metadata desde parámetros JSON versión 1.
     *
     * @param parametrosJson parámetros definidos por el Anexo B
     * @return respuesta JSON versionada con metadata y filas del plano
     */
    @Override
    public String generar(String parametrosJson) {
        JsonObject solicitud = leerSolicitud(parametrosJson);
        Nivel nivel = leerNivel(solicitud);
        int filas = leerEntero(solicitud, "filas");
        int columnas = leerEntero(solicitud, "columnas");
        Long semilla = leerSemilla(solicitud);
        int cofres = leerEntero(solicitud, "cofres");
        int monstruos = leerEntero(solicitud, "monstruos");
        boolean conSalida = leerBooleano(solicitud, "conSalida");

        validarParametros(filas, columnas, cofres, monstruos);
        Random random = semilla == null ? new Random() : new Random(semilla);
        char[][] mapa = generarMapa(
                filas, columnas, nivel, cofres, monstruos, conSalida, random);
        Posicion entrada = buscar(mapa, 'E');
        Posicion salida = buscar(mapa, 'S');

        JsonObject respuesta = new JsonObject();
        respuesta.addProperty("version", VERSION);
        respuesta.addProperty("generador", NOMBRE);
        respuesta.add("parametros", solicitud.deepCopy());
        respuesta.add("entrada", posicionJson(entrada));
        respuesta.add("salida", salida == null ? null : posicionJson(salida));
        respuesta.add("plano", filasJson(mapa));
        return GSON.toJson(respuesta);
    }

    private char[][] generarMapa(
            int filas,
            int columnas,
            Nivel nivel,
            int cofres,
            int monstruos,
            boolean conSalida,
            Random random) {
        char[][] mapa = mapaDeParedes(filas, columnas);
        List<SalaInterna> salas = crearSalas(filas, columnas, random);
        for (SalaInterna sala : salas) {
            abrirSala(mapa, sala);
        }
        conectarSalasConPila(mapa, salas, random);
        completarHastaPorcentaje(mapa, nivel.porcentajePiso, random);
        decorarPeligros(mapa, nivel.porcentajePeligros, random);
        colocarEntradaSalidaYEntidades(
                mapa, cofres, monstruos, conSalida, random);
        return mapa;
    }

    private char[][] mapaDeParedes(int filas, int columnas) {
        char[][] mapa = new char[filas][columnas];
        for (char[] fila : mapa) {
            java.util.Arrays.fill(fila, '#');
        }
        return mapa;
    }

    private List<SalaInterna> crearSalas(
            int filas, int columnas, Random random) {
        int altoInterior = filas - 2;
        int anchoInterior = columnas - 2;
        int altoCentro = Math.max(3, altoInterior / 2);
        int anchoCentro = Math.max(3, anchoInterior / 2);
        int filaCentro = posicionCentral(altoInterior, altoCentro, random);
        int columnaCentro = posicionCentral(
                anchoInterior, anchoCentro, random);
        int altoBrazo = dimensionBrazo(altoInterior, random);
        int anchoBrazo = dimensionBrazo(anchoInterior, random);
        int filaBrazoHorizontal = 1 + (altoInterior - altoBrazo) / 2;

        List<SalaInterna> salas = new ArrayList<>();
        salas.add(new SalaInterna(
                filaCentro, columnaCentro, altoCentro, anchoCentro));
        salas.add(new SalaInterna(1,
                posicionAleatoria(anchoInterior, anchoBrazo, random),
                altoBrazo, anchoBrazo));
        salas.add(new SalaInterna(filas - altoBrazo - 1,
                posicionAleatoria(anchoInterior, anchoBrazo, random),
                altoBrazo, anchoBrazo));
        salas.add(new SalaInterna(
                filaBrazoHorizontal,
                1, altoBrazo, anchoBrazo));
        salas.add(new SalaInterna(
                filaBrazoHorizontal,
                columnas - anchoBrazo - 1, altoBrazo, anchoBrazo));
        return salas;
    }

    private int dimensionBrazo(int longitudInterior, Random random) {
        int variacion = Math.max(1, Math.min(3, longitudInterior - 2));
        return Math.min(longitudInterior, 3 + random.nextInt(variacion));
    }

    private int posicionCentral(
            int longitudInterior, int longitud, Random random) {
        int margen = longitudInterior - longitud;
        int centro = 1 + margen / 2;
        return margen < 2 ? centro : centro + random.nextInt(3) - 1;
    }

    private int posicionAleatoria(
            int longitudInterior, int longitud, Random random) {
        return 1 + random.nextInt(longitudInterior - longitud + 1);
    }

    private void abrirSala(char[][] mapa, SalaInterna sala) {
        for (int fila = sala.fila(); fila < sala.fila() + sala.alto(); fila++) {
            for (int columna = sala.columna();
                    columna < sala.columna() + sala.ancho(); columna++) {
                mapa[fila][columna] = '.';
            }
        }
    }

    private void conectarSalasConPila(
            char[][] mapa, List<SalaInterna> salas, Random random) {
        boolean[] visitada = new boolean[salas.size()];
        Pila<Integer> pendientes = new Pila<>();
        int primera = random.nextInt(salas.size());
        visitada[primera] = true;
        pendientes.apilar(primera);

        while (!pendientes.estaVacia()) {
            int actual = pendientes.tope();
            List<Integer> vecinas = indicesNoVisitados(visitada);
            if (vecinas.isEmpty()) {
                pendientes.desapilar();
                continue;
            }
            int siguiente = vecinas.get(random.nextInt(vecinas.size()));
            abrirPasillo(mapa, salas.get(actual).centro(),
                    salas.get(siguiente).centro(), random);
            visitada[siguiente] = true;
            pendientes.apilar(siguiente);
        }
    }

    private List<Integer> indicesNoVisitados(boolean[] visitada) {
        List<Integer> indices = new ArrayList<>();
        for (int indice = 0; indice < visitada.length; indice++) {
            if (!visitada[indice]) {
                indices.add(indice);
            }
        }
        return indices;
    }

    private void abrirPasillo(
            char[][] mapa, Posicion origen, Posicion destino, Random random) {
        if (random.nextBoolean()) {
            abrirHorizontal(mapa, origen.fila(),
                    origen.columna(), destino.columna());
            abrirVertical(mapa, destino.columna(),
                    origen.fila(), destino.fila());
        } else {
            abrirVertical(mapa, origen.columna(),
                    origen.fila(), destino.fila());
            abrirHorizontal(mapa, destino.fila(),
                    origen.columna(), destino.columna());
        }
    }

    private void abrirHorizontal(
            char[][] mapa, int fila, int desde, int hasta) {
        for (int columna = Math.min(desde, hasta);
                columna <= Math.max(desde, hasta); columna++) {
            mapa[fila][columna] = '.';
        }
    }

    private void abrirVertical(
            char[][] mapa, int columna, int desde, int hasta) {
        for (int fila = Math.min(desde, hasta);
                fila <= Math.max(desde, hasta); fila++) {
            mapa[fila][columna] = '.';
        }
    }

    private void completarHastaPorcentaje(
            char[][] mapa, int porcentaje, Random random) {
        int objetivo = (mapa.length * mapa[0].length * porcentaje + 99) / 100;
        while (contarTransitables(mapa) < objetivo) {
            List<Posicion> frontera = paredesVecinasAlPiso(mapa);
            if (frontera.isEmpty()) {
                throw new IllegalStateException(
                        "No se pudo alcanzar la proporción transitable");
            }
            Posicion elegida = frontera.get(random.nextInt(frontera.size()));
            mapa[elegida.fila()][elegida.columna()] = '.';
        }
        if (contarTransitables(mapa) * 100
                > mapa.length * mapa[0].length * 60) {
            throw new IllegalStateException(
                    "La topología supera el máximo de celdas transitables");
        }
    }

    private List<Posicion> paredesVecinasAlPiso(char[][] mapa) {
        List<Posicion> posiciones = new ArrayList<>();
        for (int fila = 1; fila < mapa.length - 1; fila++) {
            for (int columna = 1; columna < mapa[fila].length - 1; columna++) {
                if (mapa[fila][columna] == '#'
                        && tieneVecinoTransitable(mapa, fila, columna)) {
                    posiciones.add(new Posicion(fila, columna));
                }
            }
        }
        return posiciones;
    }

    private boolean tieneVecinoTransitable(
            char[][] mapa, int fila, int columna) {
        for (int[] direccion : DIRECCIONES) {
            if (mapa[fila + direccion[0]][columna + direccion[1]] != '#') {
                return true;
            }
        }
        return false;
    }

    private void decorarPeligros(
            char[][] mapa, int porcentaje, Random random) {
        List<Posicion> transitables = posicionesTransitables(mapa);
        int cantidad = transitables.size() * porcentaje / 100;
        Collections.shuffle(transitables, random);
        for (int indice = 0; indice < cantidad; indice++) {
            Posicion posicion = transitables.get(indice);
            mapa[posicion.fila()][posicion.columna()] =
                    indice % 2 == 0 ? '~' : '^';
        }
    }

    private void colocarEntradaSalidaYEntidades(
            char[][] mapa,
            int cofres,
            int monstruos,
            boolean conSalida,
            Random random) {
        List<Posicion> candidatas = posicionesTransitables(mapa);
        Collections.shuffle(candidatas, random);
        Posicion entrada = elegirEntrada(candidatas, monstruos, conSalida);
        mapa[entrada.fila()][entrada.columna()] = 'E';

        Posicion salida = null;
        if (conSalida) {
            salida = elegirMasLejana(mapa, entrada, random);
            mapa[salida.fila()][salida.columna()] = 'S';
        }

        List<Posicion> lejanas = new ArrayList<>();
        for (Posicion posicion : posicionesTransitables(mapa)) {
            if (!posicion.equals(salida)
                    && distanciaManhattan(entrada, posicion) >= 3) {
                lejanas.add(posicion);
            }
        }
        Collections.shuffle(lejanas, random);
        if (lejanas.size() < monstruos) {
            throw new IllegalArgumentException(
                    "No hay espacio para alejar los monstruos de la entrada");
        }
        for (int indice = 0; indice < monstruos; indice++) {
            Posicion posicion = lejanas.get(indice);
            mapa[posicion.fila()][posicion.columna()] = 'M';
        }

        List<Posicion> libres = new ArrayList<>();
        for (Posicion posicion : posicionesTransitables(mapa)) {
            char simbolo = mapa[posicion.fila()][posicion.columna()];
            if (simbolo != 'E' && simbolo != 'S' && simbolo != 'M') {
                libres.add(posicion);
            }
        }
        Collections.shuffle(libres, random);
        if (libres.size() < cofres) {
            throw new IllegalArgumentException(
                    "No hay espacio para ubicar todos los cofres");
        }
        for (int indice = 0; indice < cofres; indice++) {
            Posicion posicion = libres.get(indice);
            mapa[posicion.fila()][posicion.columna()] = 'C';
        }
    }

    private Posicion elegirEntrada(
            List<Posicion> candidatas, int monstruos, boolean conSalida) {
        for (Posicion entrada : candidatas) {
            long lejanas = candidatas.stream()
                    .filter(posicion -> distanciaManhattan(entrada, posicion) >= 3)
                    .count();
            if (lejanas >= monstruos + (conSalida ? 1 : 0)) {
                return entrada;
            }
        }
        throw new IllegalArgumentException(
                "No hay una entrada compatible con los monstruos solicitados");
    }

    private Posicion elegirMasLejana(
            char[][] mapa, Posicion origen, Random random) {
        Integer[][] distancias = distanciasDesde(mapa, origen);
        Integer maxima = null;
        List<Posicion> lejanas = new ArrayList<>();
        for (int fila = 0; fila < mapa.length; fila++) {
            for (int columna = 0; columna < mapa[fila].length; columna++) {
                Integer distancia = distancias[fila][columna];
                if (distancia == null) {
                    continue;   // no se llega desde el origen
                }
                if (maxima == null || distancia > maxima) {
                    maxima = distancia;
                    lejanas.clear();
                    lejanas.add(new Posicion(fila, columna));
                } else if (distancia.equals(maxima)) {
                    lejanas.add(new Posicion(fila, columna));
                }
            }
        }
        return lejanas.get(random.nextInt(lejanas.size()));
    }

    /** Distancia BFS a cada celda; null en las que no se llega. */
    private Integer[][] distanciasDesde(char[][] mapa, Posicion origen) {
        Integer[][] distancias = new Integer[mapa.length][mapa[0].length];
        Queue<Posicion> pendientes = new ArrayDeque<>();
        pendientes.offer(origen);
        distancias[origen.fila()][origen.columna()] = 0;
        while (!pendientes.isEmpty()) {
            Posicion actual = pendientes.poll();
            for (int[] direccion : DIRECCIONES) {
                int fila = actual.fila() + direccion[0];
                int columna = actual.columna() + direccion[1];
                if (estaDentro(mapa, fila, columna)
                        && distancias[fila][columna] == null
                        && mapa[fila][columna] != '#') {
                    distancias[fila][columna] =
                            distancias[actual.fila()][actual.columna()] + 1;
                    pendientes.offer(new Posicion(fila, columna));
                }
            }
        }
        return distancias;
    }

    private boolean estaDentro(char[][] mapa, int fila, int columna) {
        return fila >= 0 && fila < mapa.length
                && columna >= 0 && columna < mapa[fila].length;
    }

    private int contarTransitables(char[][] mapa) {
        return posicionesTransitables(mapa).size();
    }

    private List<Posicion> posicionesTransitables(char[][] mapa) {
        List<Posicion> posiciones = new ArrayList<>();
        for (int fila = 0; fila < mapa.length; fila++) {
            for (int columna = 0; columna < mapa[fila].length; columna++) {
                if (mapa[fila][columna] != '#') {
                    posiciones.add(new Posicion(fila, columna));
                }
            }
        }
        return posiciones;
    }

    private int distanciaManhattan(Posicion origen, Posicion destino) {
        return Math.abs(origen.fila() - destino.fila())
                + Math.abs(origen.columna() - destino.columna());
    }

    private Posicion buscar(char[][] mapa, char simbolo) {
        for (int fila = 0; fila < mapa.length; fila++) {
            for (int columna = 0; columna < mapa[fila].length; columna++) {
                if (mapa[fila][columna] == simbolo) {
                    return new Posicion(fila, columna);
                }
            }
        }
        return null;
    }

    private JsonObject leerSolicitud(String parametrosJson) {
        if (parametrosJson == null || parametrosJson.isBlank()) {
            throw new IllegalArgumentException(
                    "Los parámetros deben ser un objeto JSON");
        }
        try {
            JsonElement elemento = JsonParser.parseString(parametrosJson);
            if (!elemento.isJsonObject()) {
                throw new IllegalArgumentException(
                        "Los parámetros deben ser un objeto JSON");
            }
            JsonObject solicitud = elemento.getAsJsonObject();
            if (leerEntero(solicitud, "version") != VERSION) {
                throw new IllegalArgumentException(
                        "La versión del contrato debe ser 1");
            }
            return solicitud;
        } catch (JsonParseException | ClassCastException excepcion) {
            throw new IllegalArgumentException(
                    "Los parámetros no contienen un JSON válido", excepcion);
        }
    }

    private Nivel leerNivel(JsonObject solicitud) {
        String valor = leerTexto(solicitud, "dificultad");
        try {
            return Nivel.valueOf(valor);
        } catch (IllegalArgumentException excepcion) {
            throw new IllegalArgumentException(
                    "La dificultad no es válida: " + valor, excepcion);
        }
    }

    private String leerTexto(JsonObject solicitud, String campo) {
        JsonElement elemento = campoRequerido(solicitud, campo);
        if (!elemento.isJsonPrimitive()
                || !elemento.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe ser texto");
        }
        return elemento.getAsString();
    }

    private int leerEntero(JsonObject solicitud, String campo) {
        JsonElement elemento = campoRequerido(solicitud, campo);
        try {
            int valor = elemento.getAsInt();
            if (!elemento.isJsonPrimitive()
                    || !elemento.getAsJsonPrimitive().isNumber()
                    || elemento.getAsDouble() != valor) {
                throw new IllegalArgumentException();
            }
            return valor;
        } catch (RuntimeException excepcion) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe ser un entero", excepcion);
        }
    }

    private boolean leerBooleano(JsonObject solicitud, String campo) {
        JsonElement elemento = campoRequerido(solicitud, campo);
        if (!elemento.isJsonPrimitive()
                || !elemento.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe ser booleano");
        }
        return elemento.getAsBoolean();
    }

    private Long leerSemilla(JsonObject solicitud) {
        JsonElement elemento = campoRequerido(solicitud, "semilla");
        if (elemento.isJsonNull()) {
            return null;
        }
        try {
            long valor = elemento.getAsLong();
            if (!elemento.isJsonPrimitive()
                    || !elemento.getAsJsonPrimitive().isNumber()
                    || elemento.getAsDouble() != valor) {
                throw new IllegalArgumentException();
            }
            return valor;
        } catch (RuntimeException excepcion) {
            throw new IllegalArgumentException(
                    "El campo semilla debe ser un entero o null", excepcion);
        }
    }

    private JsonElement campoRequerido(JsonObject solicitud, String campo) {
        if (!solicitud.has(campo)) {
            throw new IllegalArgumentException(
                    "Falta el campo requerido: " + campo);
        }
        return solicitud.get(campo);
    }

    private void validarParametros(
            int filas, int columnas, int cofres, int monstruos) {
        if (filas < 5 || columnas < 5) {
            throw new IllegalArgumentException(
                    "Las filas y columnas deben ser al menos 5");
        }
        if (cofres < 0 || monstruos < 0) {
            throw new IllegalArgumentException(
                    "Las cantidades no pueden ser negativas");
        }
    }

    private JsonObject posicionJson(Posicion posicion) {
        JsonObject json = new JsonObject();
        json.addProperty("fila", posicion.fila() + 1);
        json.addProperty("columna", posicion.columna() + 1);
        return json;
    }

    private JsonArray filasJson(char[][] mapa) {
        JsonArray filas = new JsonArray();
        for (char[] fila : mapa) {
            filas.add(new String(fila));
        }
        return filas;
    }
}
