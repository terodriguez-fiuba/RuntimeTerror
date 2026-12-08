package ar.uba.fi.cb100.runtimeterror.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeGeneracion;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Pasillo;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.ResultadoDeValidacion;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ConstructorDeMazmorraTest {
    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    @Test
    void informaLosErroresDelUltimoIntentoCuandoNoObtieneUnPlanoValido() {
        AtomicInteger intentos = new AtomicInteger();
        GeneradorDeLaberinto generador = parametrosJson -> {
            int intento = intentos.incrementAndGet();
            String[] filas = intento == 10
                    ? new String[]{"#.###", "#E..#", "#...#", "#..S#", "#####"}
                    : new String[]{"#####", "#####", "#####", "#####", "#####"};
            return respuesta(parametrosJson, filas);
        };
        ConstructorDeMazmorra constructor = new ConstructorDeMazmorra(
                new ClienteDeGenerador(generador),
                new ValidadorDePlanos(),
                new FabricaDeCeldas(new Costos(1, 3, 8)),
                new Catalogo<>(),
                new Catalogo<>(),
                new Random(1234));

        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> constructor.construir(
                        Dificultad.FACIL,
                        new ParametrosDificultad(1, 1, 5, 5, 0, 0)));

        assertEquals(10, intentos.get());
        assertTrue(excepcion.getMessage().contains("R3:"));
        assertFalse(excepcion.getMessage().contains("R4:"));
    }

    @Test
    void construyeMedioConTresPlanosYEscalerasEnAmbosSentidos() {
        AtomicInteger llamados = new AtomicInteger();
        ConstructorDeMazmorra constructor = constructor(
                generadorDePlanos(llamados), new ValidadorDePlanos());

        Mazmorra mazmorra = constructor.construir(
                Dificultad.MEDIO,
                new ParametrosDificultad(1, 3, 15, 20, 0, 0));

        assertEquals(3, llamados.get());
        assertEquals(3, mazmorra.todosLosPlanos().size());
        assertEquals(4, mazmorra.getConexiones().size());
        assertEquals(4, contarSimbolo(mazmorra, 'H'));
        assertEquals(0, contarSimbolo(mazmorra, 'P'));
        assertEquals(new Ubicacion(0, 2, new Posicion(6, 19)),
                mazmorra.getSalida());
        assertEscalerasAlineadas(mazmorra, 1);
        assertConexionesBidireccionales(mazmorra);
    }

    @Test
    void construyeDificilConRedDeNuevePlanosYDosPasillosCerrados() {
        AtomicInteger llamados = new AtomicInteger();
        ConstructorDeMazmorra constructor = constructor(
                generadorDePlanos(llamados), new ValidadorDePlanos());

        Mazmorra mazmorra = constructor.construir(
                Dificultad.DIFICIL,
                new ParametrosDificultad(3, 3, 15, 20, 0, 0));

        assertEquals(9, llamados.get());
        assertEquals(9, mazmorra.todosLosPlanos().size());
        assertEquals(24, mazmorra.getConexiones().size());
        assertEquals(12, contarSimbolo(mazmorra, 'H'));
        assertEquals(8, contarSimbolo(mazmorra, 'P'));
        assertEquals(4, contarSimbolo(mazmorra, 'X'));
        assertEquals(new Ubicacion(2, 2, new Posicion(6, 19)),
                mazmorra.getSalida());
        assertEscalerasAlineadas(mazmorra, 3);
        assertPasillosEnBordes(mazmorra);
        assertPasillosAlineados(mazmorra);
        assertConexionesBidireccionales(mazmorra);
    }

    @Test
    void construyePasillosEnFilasDistintasCuandoNoHayUnaFilaCompartidaDisponible() {
        AtomicInteger llamados = new AtomicInteger();
        ConstructorDeMazmorra constructor = constructor(
                generadorDePlanosConAccesosDesalineados(llamados),
                new ValidadorDePlanos());

        Mazmorra mazmorra = constructor.construir(
                Dificultad.DIFICIL,
                new ParametrosDificultad(3, 3, 15, 20, 0, 0));

        assertEquals(9, llamados.get());
        assertEquals(9, mazmorra.todosLosPlanos().size());
        assertEquals(24, mazmorra.getConexiones().size());
        assertPasillosEnBordes(mazmorra);
        assertConexionesBidireccionales(mazmorra);
        for (int tablero = 0; tablero < 2; tablero++) {
            for (int piso = 0; piso < 3; piso++) {
                Posicion origen = pasilloEnColumna(
                        mazmorra.plano(tablero, piso),
                        mazmorra.plano(tablero, piso).getColumnas());
                Posicion destino = pasilloEnColumna(
                        mazmorra.plano(tablero + 1, piso), 1);
                assertEquals(7, origen.fila());
                assertEquals(6, destino.fila());
            }
        }
        assertTrue(mazmorra.esAlcanzable(
                mazmorra.plano(0, 0).ubicacionDe(new Posicion(3, 4)),
                mazmorra.getSalida()));
    }

    @Test
    void abreAccesoDerechoEnUnPlanoValidoSinPedirOtraSemilla() {
        AtomicInteger llamados = new AtomicInteger();
        GeneradorDeLaberinto generador = solicitudJson -> {
            JsonObject solicitud = JsonParser.parseString(solicitudJson).getAsJsonObject();
            String[] filas = llamados.getAndIncrement() == 0
                    ? planoSinAccesoDerecho()
                    : plano(solicitud.get("conSalida").getAsBoolean());
            return respuesta(solicitudJson, filas);
        };
        ConstructorDeMazmorra constructor = constructor(
                generador, new ValidadorDePlanos());

        Mazmorra mazmorra = constructor.construir(
                Dificultad.DIFICIL,
                new ParametrosDificultad(3, 3, 15, 20, 0, 0));

        assertEquals(9, llamados.get());
        assertEquals(9, mazmorra.todosLosPlanos().size());
        Plano primero = mazmorra.plano(0, 0);
        Posicion pasillo = pasilloEnColumna(primero, 20);
        assertEquals(new Posicion(6, 20), pasillo);
        assertEquals('.', primero.celdaEn(new Posicion(6, 19)).simbolo());
        assertEquals('#', primero.celdaEn(new Posicion(5, 19)).simbolo());
        assertPasillosEnBordes(mazmorra);
    }

    @Test
    void conectaTablerosCuandoTodosLosPlanosTienenLosDosLateralesCerrados() {
        AtomicInteger llamados = new AtomicInteger();
        GeneradorDeLaberinto generador = solicitudJson -> {
            llamados.incrementAndGet();
            JsonObject solicitud = JsonParser.parseString(solicitudJson).getAsJsonObject();
            return respuesta(solicitudJson, planoSinAccesosLaterales(
                    solicitud.get("conSalida").getAsBoolean()));
        };
        ConstructorDeMazmorra constructor = constructor(
                generador, new ValidadorDePlanos());

        Mazmorra mazmorra = constructor.construir(
                Dificultad.DIFICIL, new ParametrosDificultad(3, 3, 15, 20, 0, 0));

        assertEquals(9, llamados.get());
        assertEquals(9, mazmorra.todosLosPlanos().size());
        assertEquals(24, mazmorra.getConexiones().size());
        Plano primero = mazmorra.plano(0, 0);
        assertTrue(mazmorra.esAlcanzable(
                primero.ubicacionDe(primero.getEntrada()), mazmorra.getSalida()));
        assertPasillosEnBordes(mazmorra);
        assertConexionesBidireccionales(mazmorra);
    }

    @Test
    void reparteLosTotalesEntreLosNuevePlanosDeDificil() {
        List<JsonObject> solicitudes = new ArrayList<>();
        GeneradorDeLaberinto generador = solicitudJson -> {
            JsonObject solicitud = JsonParser.parseString(solicitudJson).getAsJsonObject();
            solicitudes.add(solicitud);
            return respuesta(solicitudJson, plano(solicitud.get("conSalida").getAsBoolean()));
        };
        ValidadorDePlanos validadorQueAceptaFilas = new ValidadorDePlanos() {
            @Override
            public ResultadoDeValidacion validar(
                    String[] filas,
                    ParametrosDeGeneracion parametros) {
                return ResultadoDeValidacion.valido();
            }
        };
        ConstructorDeMazmorra constructor = constructor(generador, validadorQueAceptaFilas);

        constructor.construir(
                Dificultad.DIFICIL,
                new ParametrosDificultad(3, 3, 15, 20, 3, 10));

        assertEquals(9, solicitudes.size());
        assertEquals(List.of(1, 1, 1, 0, 0, 0, 0, 0, 0),
                solicitudes.stream().map(solicitud -> solicitud.get("cofres").getAsInt()).toList());
        assertEquals(List.of(2, 1, 1, 1, 1, 1, 1, 1, 1),
                solicitudes.stream().map(solicitud -> solicitud.get("monstruos").getAsInt()).toList());
        assertEquals(List.of(false, false, false, false, false, false, false, false, true),
                solicitudes.stream()
                        .map(solicitud -> solicitud.get("conSalida").getAsBoolean()).toList());
    }

    private ConstructorDeMazmorra constructor(
            GeneradorDeLaberinto generador,
            ValidadorDePlanos validador) {
        return new ConstructorDeMazmorra(
                new ClienteDeGenerador(generador),
                validador,
                new FabricaDeCeldas(new Costos(1, 3, 8)),
                new Catalogo<>(),
                new Catalogo<>(),
                new Random(1234));
    }

    private GeneradorDeLaberinto generadorDePlanos(AtomicInteger llamados) {
        return solicitudJson -> {
            llamados.incrementAndGet();
            JsonObject solicitud = JsonParser.parseString(solicitudJson).getAsJsonObject();
            return respuesta(solicitudJson, plano(solicitud.get("conSalida").getAsBoolean()));
        };
    }

    private GeneradorDeLaberinto generadorDePlanosConAccesosDesalineados(
            AtomicInteger llamados) {
        return solicitudJson -> {
            llamados.incrementAndGet();
            JsonObject solicitud = JsonParser.parseString(solicitudJson).getAsJsonObject();
            return respuesta(
                    solicitudJson,
                    planoConAccesosDesalineados(
                            solicitud.get("conSalida").getAsBoolean()));
        };
    }

    private String respuesta(String solicitudJson, String[] filas) {
        JsonObject solicitud = JsonParser.parseString(solicitudJson).getAsJsonObject();
        JsonObject parametros = new JsonObject();
        parametros.addProperty("version", solicitud.get("version").getAsInt());
        for (String campo : List.of(
                "dificultad", "filas", "columnas", "semilla",
                "cofres", "monstruos", "conSalida")) {
            parametros.add(campo, solicitud.get(campo).deepCopy());
        }

        JsonObject respuesta = new JsonObject();
        respuesta.addProperty("version", 1);
        respuesta.addProperty("generador", "prueba");
        respuesta.add("parametros", parametros);
        JsonObject entrada = coordenada(filas, 'E');
        respuesta.add("entrada", entrada == null ? new JsonObject() : entrada);
        JsonObject salida = coordenada(filas, 'S');
        respuesta.add("salida", salida == null
                ? JsonNull.INSTANCE
                : salida);
        respuesta.add("plano", GSON.toJsonTree(filas));
        return GSON.toJson(respuesta);
    }

    private JsonObject coordenada(String[] filas, char simbolo) {
        for (int fila = 0; fila < filas.length; fila++) {
            int columna = filas[fila].indexOf(simbolo);
            if (columna >= 0) {
                JsonObject coordenada = new JsonObject();
                coordenada.addProperty("fila", fila + 1);
                coordenada.addProperty("columna", columna + 1);
                return coordenada;
            }
        }
        return null;
    }

    private String[] plano(boolean conSalida) {
        char[][] celdas = new char[15][20];
        for (char[] fila : celdas) {
            Arrays.fill(fila, '#');
        }
        for (int fila = 1; fila <= 10; fila++) {
            for (int columna = 1; columna <= 10; columna++) {
                celdas[fila][columna] = '.';
            }
        }
        for (int columna = 1; columna <= 18; columna++) {
            celdas[5][columna] = '.';
        }
        celdas[1][1] = 'E';
        if (conSalida) {
            celdas[5][18] = 'S';
        }
        return Arrays.stream(celdas).map(String::new).toArray(String[]::new);
    }

    private String[] planoSinAccesoDerecho() {
        char[][] celdas = Arrays.stream(plano(false))
                .map(String::toCharArray)
                .toArray(char[][]::new);
        for (int fila = 1; fila < celdas.length - 1; fila++) {
            celdas[fila][18] = '#';
        }
        return Arrays.stream(celdas).map(String::new).toArray(String[]::new);
    }

    private String[] planoSinAccesosLaterales(boolean conSalida) {
        char[][] celdas = new char[15][20];
        for (char[] fila : celdas) {
            Arrays.fill(fila, '#');
        }
        for (int fila = 1; fila <= 10; fila++) {
            Arrays.fill(celdas[fila], 3, 18, '.');
        }
        celdas[1][3] = 'E';
        if (conSalida) {
            celdas[10][17] = 'S';
        }
        return Arrays.stream(celdas).map(String::new).toArray(String[]::new);
    }

    private String[] planoConAccesosDesalineados(boolean conSalida) {
        char[][] celdas = new char[15][20];
        for (char[] fila : celdas) {
            Arrays.fill(fila, '#');
        }
        for (int fila = 2; fila <= 11; fila++) {
            for (int columna = 3; columna <= 17; columna++) {
                celdas[fila][columna] = '.';
            }
        }
        celdas[5][1] = '.';
        celdas[5][2] = '.';
        celdas[6][18] = '.';
        celdas[2][3] = 'E';
        if (conSalida) {
            celdas[11][17] = 'S';
        }
        return Arrays.stream(celdas).map(String::new).toArray(String[]::new);
    }

    private void assertEscalerasAlineadas(Mazmorra mazmorra, int cantidadTableros) {
        for (int tablero = 0; tablero < cantidadTableros; tablero++) {
            for (int piso = 0; piso < 2; piso++) {
                List<Posicion> posicionesInferiores = posicionesConSimbolo(
                        mazmorra.plano(tablero, piso), 'H');
                List<Posicion> posicionesSuperiores = posicionesConSimbolo(
                        mazmorra.plano(tablero, piso + 1), 'H');
                long coincidencias = posicionesInferiores.stream()
                        .filter(posicionesSuperiores::contains)
                        .count();
                assertEquals(1, coincidencias);
            }
        }
    }

    private void assertPasillosEnBordes(Mazmorra mazmorra) {
        int pasillosCerrados = 0;
        for (int tablero = 0; tablero < 2; tablero++) {
            int pasillosAbiertosEnEstaFrontera = 0;
            for (int piso = 0; piso < 3; piso++) {
                Plano origen = mazmorra.plano(tablero, piso);
                Plano destino = mazmorra.plano(tablero + 1, piso);
                List<Posicion> pasillosDerechos = posicionesDePasillo(origen).stream()
                        .filter(posicion -> posicion.columna() == origen.getColumnas())
                        .toList();
                List<Posicion> pasillosIzquierdos = posicionesDePasillo(destino).stream()
                        .filter(posicion -> posicion.columna() == 1)
                        .toList();

                assertEquals(1, pasillosDerechos.size());
                assertEquals(1, pasillosIzquierdos.size());
                Posicion posicionOrigen = pasillosDerechos.get(0);
                Posicion posicionDestino = pasillosIzquierdos.get(0);
                assertNotEquals(posicionOrigen, posicionDestino);
                assertTrue(origen.celdaEn(new Posicion(
                        posicionOrigen.fila(), origen.getColumnas() - 1))
                        .simbolo() != '#');
                assertTrue(destino.celdaEn(new Posicion(
                        posicionDestino.fila(), 2)).simbolo() != '#');
                Pasillo pasilloOrigen = assertInstanceOf(
                        Pasillo.class, origen.celdaEn(posicionOrigen));
                Pasillo pasilloDestino = assertInstanceOf(
                        Pasillo.class, destino.celdaEn(posicionDestino));
                assertEquals(origen.ubicacionDe(posicionOrigen),
                        pasilloOrigen.getConexion().origen());
                assertEquals(destino.ubicacionDe(posicionDestino),
                        pasilloOrigen.getConexion().destino());
                assertEquals(destino.ubicacionDe(posicionDestino),
                        pasilloDestino.getConexion().origen());
                assertEquals(origen.ubicacionDe(posicionOrigen),
                        pasilloDestino.getConexion().destino());
                assertEquals(pasilloOrigen.estaAbierto(), pasilloDestino.estaAbierto());
                if (pasilloOrigen.estaAbierto()) {
                    pasillosAbiertosEnEstaFrontera++;
                } else {
                    pasillosCerrados++;
                }
            }
            assertTrue(pasillosAbiertosEnEstaFrontera > 0);
        }
        assertEquals(2, pasillosCerrados);
    }

    private Posicion pasilloEnColumna(Plano plano, int columna) {
        return posicionesDePasillo(plano).stream()
                .filter(posicion -> posicion.columna() == columna)
                .findFirst()
                .orElseThrow();
    }

    private void assertPasillosAlineados(Mazmorra mazmorra) {
        for (int tablero = 0; tablero < 2; tablero++) {
            for (int piso = 0; piso < 3; piso++) {
                Posicion origen = pasilloEnColumna(
                        mazmorra.plano(tablero, piso),
                        mazmorra.plano(tablero, piso).getColumnas());
                Posicion destino = pasilloEnColumna(
                        mazmorra.plano(tablero + 1, piso), 1);
                assertEquals(origen.fila(), destino.fila());
            }
        }
    }

    private List<Posicion> posicionesDePasillo(Plano plano) {
        List<Posicion> resultado = new ArrayList<>();
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                char simbolo = plano.celdaEn(posicion).simbolo();
                if (simbolo == 'P' || simbolo == 'X') {
                    resultado.add(posicion);
                }
            }
        }
        return resultado;
    }

    private List<Posicion> posicionesConSimbolo(Plano plano, char simbolo) {
        List<Posicion> posiciones = new ArrayList<>();
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                if (plano.celdaEn(posicion).simbolo() == simbolo) {
                    posiciones.add(posicion);
                }
            }
        }
        return posiciones;
    }

    private long contarSimbolo(Mazmorra mazmorra, char simbolo) {
        long cantidad = 0;
        for (var plano : mazmorra.todosLosPlanos()) {
            for (int fila = 1; fila <= plano.getFilas(); fila++) {
                for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                    if (plano.celdaEn(new Posicion(fila, columna)).simbolo() == simbolo) {
                        cantidad++;
                    }
                }
            }
        }
        return cantidad;
    }

    private void assertConexionesBidireccionales(Mazmorra mazmorra) {
        for (Conexion conexion : mazmorra.getConexiones()) {
            assertTrue(mazmorra.getConexiones().contains(
                    new Conexion(conexion.destino(), conexion.origen())));
        }
    }
}
