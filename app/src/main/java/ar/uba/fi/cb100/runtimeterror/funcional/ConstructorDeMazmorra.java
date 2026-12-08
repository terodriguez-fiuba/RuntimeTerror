package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Escalera;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeGeneracion;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Pasillo;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.ResultadoDeValidacion;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * Construye una mazmorra nueva coordinando la generación y validación de sus
 * planos, la creación de celdas y la colocación de entidades.
 */
public class ConstructorDeMazmorra {
    private static final int CANTIDAD_PASILLOS_CERRADOS = 2;

    private record ExtremosDePasillo(Posicion origen, Posicion destino) {
    }

    private static final int MAX_INTENTOS_PLANO = 10;

    private final ClienteDeGenerador cliente;
    private final ValidadorDePlanos validador;
    private final FabricaDeCeldas fabrica;
    private final Catalogo<Monstruo> catalogoMonstruos;
    private final Catalogo<Aplicable> catalogoContenidos;
    private final Random random;

    /**
     * Crea el constructor con sus colaboradores.
     *
     * @param cliente cliente que solicita planos al generador
     * @param validador validador de los planos generados
     * @param fabrica fábrica de celdas
     * @param catalogoMonstruos catálogo de tipos de monstruo
     * @param catalogoContenidos catálogo de contenidos para los cofres
     * @param random fuente de aleatoriedad para sortear entidades
     * @throws IllegalArgumentException si algún colaborador es {@code null}
     */
    public ConstructorDeMazmorra(
            ClienteDeGenerador cliente,
            ValidadorDePlanos validador,
            FabricaDeCeldas fabrica,
            Catalogo<Monstruo> catalogoMonstruos,
            Catalogo<Aplicable> catalogoContenidos,
            Random random) {
        ValidacionesUtiles.validarDistintoDeNull(cliente, "cliente");
        this.cliente = cliente;
        ValidacionesUtiles.validarDistintoDeNull(validador, "validador");
        this.validador = validador;
        ValidacionesUtiles.validarDistintoDeNull(fabrica, "fabrica");
        this.fabrica = fabrica;
        ValidacionesUtiles.validarDistintoDeNull(catalogoMonstruos, "catalogoMonstruos");
        this.catalogoMonstruos = catalogoMonstruos;
        ValidacionesUtiles.validarDistintoDeNull(catalogoContenidos, "catalogoContenidos");
        this.catalogoContenidos = catalogoContenidos;
        ValidacionesUtiles.validarDistintoDeNull(random, "random");
        this.random = random;
    }

    /**
     * Construye una mazmorra con todos sus planos, conexiones y entidades.
     *
     * @param dificultad nivel de dificultad solicitado
     * @param parametros dimensiones y cantidades de entidades para esa dificultad
     * @return mazmorra con sus planos, conexiones y salida
     * @throws IllegalArgumentException si {@code dificultad} o {@code parametros}
     *         es {@code null}
     * @throws IllegalArgumentException si la cantidad de tableros o pisos no
     *         coincide con la dificultad
     * @throws IllegalStateException si no se obtiene un plano válido luego
     *         del máximo de intentos o no se puede conectar la mazmorra
     */
    public Mazmorra construir(Dificultad dificultad, ParametrosDificultad parametros) {
        ValidacionesUtiles.validarDistintoDeNull(dificultad, "dificultad");
        ValidacionesUtiles.validarDistintoDeNull(parametros, "parametros");
        validarCantidadDePlanos(dificultad, parametros);
        return construirMazmorra(dificultad, parametros);
    }

    private void validarCantidadDePlanos(
            Dificultad dificultad,
            ParametrosDificultad parametros) {
        int tablerosEsperados = dificultad == Dificultad.DIFICIL ? 3 : 1;
        int pisosEsperados = dificultad == Dificultad.FACIL ? 1 : 3;
        ValidacionesUtiles.validarFalso(
                parametros.tableros() != tablerosEsperados || parametros.pisos() != pisosEsperados,
                "La dificultad " + dificultad + " requiere "
                        + tablerosEsperados + " tablero(s) y "
                        + pisosEsperados + " piso(s) por tablero");
    }

    private Mazmorra construirMazmorra(
            Dificultad dificultad,
            ParametrosDificultad parametros) {
        Plano[][] planos = construirPlanos(dificultad, parametros);
        Ubicacion salida = buscarSalida(planos);
        Mazmorra mazmorra = new Mazmorra(planos, salida);
        agregarConexiones(mazmorra, planos, dificultad);
        Ubicacion entrada = planos[0][0].ubicacionDe(planos[0][0].getEntrada());
        verificarAlcanzabilidad(mazmorra, entrada, salida);
        return mazmorra;
    }

    private void verificarAlcanzabilidad(
            Mazmorra mazmorra,
            Ubicacion entrada,
            Ubicacion salida) {
        ValidacionesUtiles.validarEstadoFalso(!mazmorra.esAlcanzable(entrada, salida),
                "La salida de la mazmorra no es alcanzable desde la entrada");
    }

    private Plano[][] construirPlanos(
            Dificultad dificultad,
            ParametrosDificultad parametros) {
        Plano[][] planos = new Plano[parametros.tableros()][parametros.pisos()];
        int cantidadPlanos = parametros.tableros() * parametros.pisos();
        int indicePlano = 0;
        for (int tablero = 0; tablero < parametros.tableros(); tablero++) {
            for (int piso = 0; piso < parametros.pisos(); piso++) {
                planos[tablero][piso] = construirPlano(
                        dificultad,
                        parametros,
                        tablero,
                        piso,
                        indicePlano,
                        cantidadPlanos);
                indicePlano++;
            }
        }
        return planos;
    }

    private Plano construirPlano(
            Dificultad dificultad,
            ParametrosDificultad totales,
            int tablero,
            int piso,
            int indicePlano,
            int cantidadPlanos) {
        boolean conSalida = esUltimoPlano(totales, tablero, piso);
        ParametrosDificultad parametros = parametrosDelPlano(
                totales, indicePlano, cantidadPlanos);
        String[] filas = pedirPlanoValido(dificultad, parametros, conSalida);
        return armarPlano(filas, tablero, piso);
    }

    private boolean esUltimoPlano(
            ParametrosDificultad parametros,
            int tablero,
            int piso) {
        return tablero == parametros.tableros() - 1
                && piso == parametros.pisos() - 1;
    }

    private ParametrosDificultad parametrosDelPlano(
            ParametrosDificultad totales,
            int indicePlano,
            int cantidadPlanos) {
        return new ParametrosDificultad(
                1,
                1,
                totales.filas(),
                totales.columnas(),
                cantidadPorPlano(totales.cofres(), cantidadPlanos, indicePlano),
                cantidadPorPlano(totales.monstruos(), cantidadPlanos, indicePlano));
    }

    private int cantidadPorPlano(int total, int cantidadPlanos, int indicePlano) {
        int base = total / cantidadPlanos;
        int extra = indicePlano < total % cantidadPlanos ? 1 : 0;
        return base + extra;
    }

    private void agregarConexiones(
            Mazmorra mazmorra,
            Plano[][] planos,
            Dificultad dificultad) {
        Map<Plano, Set<Posicion>> posicionesUsadas = new HashMap<>();
        colocarEscaleras(mazmorra, planos, posicionesUsadas);
        if (dificultad == Dificultad.DIFICIL) {
            colocarPasillos(mazmorra, planos, posicionesUsadas);
        }
    }

    private void colocarEscaleras(
            Mazmorra mazmorra,
            Plano[][] planos,
            Map<Plano, Set<Posicion>> posicionesUsadas) {
        for (int tablero = 0; tablero < planos.length; tablero++) {
            for (int piso = 0; piso < planos[tablero].length - 1; piso++) {
                agregarEscaleraBidireccional(
                        mazmorra,
                        planos[tablero][piso],
                        planos[tablero][piso + 1],
                        posicionesUsadas);
            }
        }
    }

    private void agregarEscaleraBidireccional(
            Mazmorra mazmorra,
            Plano origen,
            Plano destino,
            Map<Plano, Set<Posicion>> posicionesUsadas) {
        Posicion posicion = elegirPosicionCompartida(origen, destino, posicionesUsadas);
        agregarConexionBidireccional(
                mazmorra, origen, posicion, destino, posicion, false, true);
    }

    private void colocarPasillos(
            Mazmorra mazmorra,
            Plano[][] planos,
            Map<Plano, Set<Posicion>> posicionesUsadas) {
        int cantidadPasillos = (planos.length - 1) * planos[0].length;
        List<Integer> indices = new ArrayList<>();
        for (int indice = 0; indice < cantidadPasillos; indice++) {
            indices.add(indice);
        }
        Collections.shuffle(indices, random);
        Set<Integer> pasillosCerrados = new HashSet<>(
                indices.subList(0, CANTIDAD_PASILLOS_CERRADOS));

        int indicePasillo = 0;
        for (int tablero = 0; tablero < planos.length - 1; tablero++) {
            for (int piso = 0; piso < planos[tablero].length; piso++) {
                agregarPasilloBidireccional(
                        mazmorra,
                        planos[tablero][piso],
                        planos[tablero + 1][piso],
                        posicionesUsadas,
                        !pasillosCerrados.contains(indicePasillo));
                indicePasillo++;
            }
        }
    }

    private void agregarPasilloBidireccional(
            Mazmorra mazmorra,
            Plano origen,
            Plano destino,
            Map<Plano, Set<Posicion>> posicionesUsadas,
            boolean abierto) {
        ExtremosDePasillo extremos =
                elegirExtremosDePasillo(origen, destino, posicionesUsadas);
        agregarConexionBidireccional(
                mazmorra, origen, extremos.origen(), destino, extremos.destino(), true, abierto);
    }

    private void agregarConexionBidireccional(
            Mazmorra mazmorra,
            Plano origen,
            Posicion posicionOrigen,
            Plano destino,
            Posicion posicionDestino,
            boolean esPasillo,
            boolean pasilloAbierto) {
        Ubicacion ubicacionOrigen = origen.ubicacionDe(posicionOrigen);
        Ubicacion ubicacionDestino = destino.ubicacionDe(posicionDestino);
        Conexion ida = new Conexion(ubicacionOrigen, ubicacionDestino);
        Conexion vuelta = new Conexion(ubicacionDestino, ubicacionOrigen);

        colocarCeldaDeConexion(origen, posicionOrigen, ida, esPasillo, pasilloAbierto);
        colocarCeldaDeConexion(destino, posicionDestino, vuelta, esPasillo, pasilloAbierto);
        mazmorra.agregarConexion(ida);
        mazmorra.agregarConexion(vuelta);
    }

    private Posicion elegirPosicionCompartida(
            Plano origen,
            Plano destino,
            Map<Plano, Set<Posicion>> posicionesUsadas) {
        Set<Posicion> usadasOrigen = posicionesUsadasEn(posicionesUsadas, origen);
        Set<Posicion> usadasDestino = posicionesUsadasEn(posicionesUsadas, destino);
        List<Posicion> candidatas = new ArrayList<>();
        int filas = Math.min(origen.getFilas(), destino.getFilas());
        int columnas = Math.min(origen.getColumnas(), destino.getColumnas());
        for (int fila = 1; fila <= filas; fila++) {
            for (int columna = 1; columna <= columnas; columna++) {
                Posicion posicion = new Posicion(fila, columna);
                if (esPisoDisponible(origen, posicion, usadasOrigen)
                        && esPisoDisponible(destino, posicion, usadasDestino)) {
                    candidatas.add(posicion);
                }
            }
        }
        ValidacionesUtiles.validarEstadoFalso(candidatas.isEmpty(),
                "No hay una posición compartida disponible para conectar los planos "
                        + origen.getTablero() + "/" + origen.getPiso() + " y "
                        + destino.getTablero() + "/" + destino.getPiso());
        Posicion elegida = candidatas.get(random.nextInt(candidatas.size()));
        usadasOrigen.add(elegida);
        usadasDestino.add(elegida);
        return elegida;
    }

    private ExtremosDePasillo elegirExtremosDePasillo(
            Plano origen,
            Plano destino,
            Map<Plano, Set<Posicion>> posicionesUsadas) {
        Set<Posicion> usadasOrigen = posicionesUsadasEn(posicionesUsadas, origen);
        Set<Posicion> usadasDestino = posicionesUsadasEn(posicionesUsadas, destino);
        List<Posicion> candidatasOrigen = prepararAccesosDeBorde(
                origen, origen.getColumnas(), usadasOrigen);
        List<Posicion> candidatasDestino = prepararAccesosDeBorde(
                destino, 1, usadasDestino);

        List<ExtremosDePasillo> parejasEnMismaFila = new ArrayList<>();
        for (Posicion posicionOrigen : candidatasOrigen) {
            for (Posicion posicionDestino : candidatasDestino) {
                if (posicionOrigen.fila() == posicionDestino.fila()) {
                    parejasEnMismaFila.add(
                            new ExtremosDePasillo(posicionOrigen, posicionDestino));
                }
            }
        }

        List<ExtremosDePasillo> parejasCandidatas = parejasEnMismaFila;
        if (parejasCandidatas.isEmpty()) {
            parejasCandidatas = new ArrayList<>();
            for (Posicion posicionOrigen : candidatasOrigen) {
                for (Posicion posicionDestino : candidatasDestino) {
                    parejasCandidatas.add(
                            new ExtremosDePasillo(posicionOrigen, posicionDestino));
                }
            }
        }

        ExtremosDePasillo elegidos =
                parejasCandidatas.get(random.nextInt(parejasCandidatas.size()));
        usadasOrigen.add(elegidos.origen());
        usadasDestino.add(elegidos.destino());
        return elegidos;
    }

    private List<Posicion> prepararAccesosDeBorde(
            Plano plano,
            int columnaBorde,
            Set<Posicion> posicionesUsadas) {
        List<Posicion> candidatas = new ArrayList<>();
        for (int fila = 2; fila < plano.getFilas(); fila++) {
            Posicion posicion = new Posicion(fila, columnaBorde);
            if (esBordeDisponible(plano, posicion, posicionesUsadas)) {
                candidatas.add(posicion);
            }
        }
        return candidatas.isEmpty()
                ? List.of(abrirAccesoLateral(plano, columnaBorde, posicionesUsadas))
                : candidatas;
    }

    /** Abre el tramo horizontal más corto entre un borde libre y el terreno transitable. */
    private Posicion abrirAccesoLateral(
            Plano plano, int columnaBorde, Set<Posicion> posicionesUsadas) {
        int sentido = columnaBorde == 1 ? 1 : -1;
        Posicion extremo = null;
        int distanciaMinima = plano.getColumnas();
        for (int fila = 2; fila < plano.getFilas(); fila++) {
            Posicion borde = new Posicion(fila, columnaBorde);
            if (!esParedDeBordeDisponible(plano, borde, posicionesUsadas)) {
                continue;
            }
            for (int paso = 1; paso < distanciaMinima; paso++) {
                int columna = columnaBorde + sentido * paso;
                if (columna <= 1 || columna >= plano.getColumnas()) {
                    break;
                }
                if (plano.celdaEn(new Posicion(fila, columna)).simbolo() != '#') {
                    extremo = borde;
                    distanciaMinima = paso;
                    break;
                }
            }
        }
        ValidacionesUtiles.validarEstadoFalso(extremo == null,
                "No se pudo abrir un acceso lateral en el tablero " + plano.getTablero() + ", piso " + plano.getPiso());
        for (int paso = 1; paso < distanciaMinima; paso++) {
            Posicion pared = new Posicion(extremo.fila(), columnaBorde + sentido * paso);
            plano.poner(pared, fabrica.crear('.'));
        }
        return extremo;
    }

    private Set<Posicion> posicionesUsadasEn(
            Map<Plano, Set<Posicion>> posicionesUsadas,
            Plano plano) {
        return posicionesUsadas.computeIfAbsent(plano, clave -> new HashSet<>());
    }

    private boolean esBordeDisponible(
            Plano plano,
            Posicion posicion,
            Set<Posicion> usadas) {
        return esParedDeBordeDisponible(plano, posicion, usadas)
                && estaConectadoAlInterior(plano, posicion);
    }

    private boolean esParedDeBordeDisponible(
            Plano plano, Posicion posicion, Set<Posicion> usadas) {
        return !usadas.contains(posicion)
                && !posicion.equals(plano.getEntrada())
                && plano.cofres().en(posicion) == null
                && plano.monstruos().en(posicion) == null
                && plano.celdaEn(posicion).simbolo() == '#';
    }

    private boolean estaConectadoAlInterior(Plano plano, Posicion posicion) {
        int columnaInterior = posicion.columna() == 1
                ? 2
                : plano.getColumnas() - 1;
        Posicion interior = new Posicion(posicion.fila(), columnaInterior);
        return plano.celdaEn(interior).simbolo() != '#';
    }

    private boolean esPisoDisponible(
            Plano plano,
            Posicion posicion,
            Set<Posicion> usadas) {
        return !usadas.contains(posicion)
                && !posicion.equals(plano.getEntrada())
                && plano.cofres().en(posicion) == null
                && plano.monstruos().en(posicion) == null
                && plano.celdaEn(posicion).simbolo() == '.';
    }

    private void colocarCeldaDeConexion(
            Plano plano,
            Posicion posicion,
            Conexion conexion,
            boolean esPasillo,
            boolean pasilloAbierto) {
        int costo = plano.celdaEn(posicion).costoBase();
        if (esPasillo) {
            plano.poner(posicion, new Pasillo(costo, conexion, pasilloAbierto));
        } else {
            plano.poner(posicion, new Escalera(costo, conexion));
        }
    }

    /**
     * Solicita un plano y lo valida, reintentando con otra semilla si no
     * cumple las reglas. Los accesos se preparan al colocar los pasillos.
     *
     * @param dificultad dificultad para la que se genera el plano
     * @param parametros dimensiones y cantidades de entidades del plano
     * @param conSalida indica si el plano debe incluir la salida
     * @return filas de un plano válido
     * @throws IllegalArgumentException si la dificultad o los parámetros son
     *         {@code null}, o si un colaborador devuelve {@code null}
     * @throws IllegalStateException si no se obtiene un plano válido luego
     *         del máximo de intentos
     */
    private String[] pedirPlanoValido(
            Dificultad dificultad,
            ParametrosDificultad parametros,
            boolean conSalida) {
        ValidacionesUtiles.validarDistintoDeNull(dificultad, "dificultad");
        ValidacionesUtiles.validarDistintoDeNull(parametros, "parametros");

        Long semilla = random.nextLong();
        String motivoUltimoIntento = "el generador no produjo un plano aceptable";
        for (int intento = 0; intento < MAX_INTENTOS_PLANO; intento++) {
            ParametrosDeGeneracion solicitud = new ParametrosDeGeneracion(
                    dificultad,
                    parametros.filas(),
                    parametros.columnas(),
                    semilla,
                    parametros.cofres(),
                    parametros.monstruos(),
                    conSalida);
            String[] filas = cliente.pedirPlano(solicitud);
            ValidacionesUtiles.validarDistintoDeNull(filas, "filas del cliente");
            ResultadoDeValidacion resultado = validador.validar(filas, solicitud);
            ValidacionesUtiles.validarDistintoDeNull(resultado, "resultado del validador");
            if (resultado.esValido()) {
                return filas;
            }
            motivoUltimoIntento =
                    "errores de validación: " + String.join("; ", resultado.errores());
            if (intento + 1 < MAX_INTENTOS_PLANO) {
                semilla = random.nextLong();
            }
        }

        throw new IllegalStateException(
                "No se pudo obtener un plano válido luego de "
                        + MAX_INTENTOS_PLANO + " intentos: "
                        + motivoUltimoIntento);
    }

    /**
     * Convierte las filas ya validadas por el validador en un plano con sus celdas.
     *
     * @param filas filas del plano generado
     * @param tablero índice del tablero al que pertenece
     * @param piso índice del piso dentro del tablero
     * @return plano con todas sus celdas cargadas
     * @throws IllegalStateException si el validador aceptó filas sin entrada o salida
     * @throws IllegalArgumentException si {@code filas} o alguna fila es {@code null}
     */
    private Plano armarPlano(String[] filas, int tablero, int piso) {
        ValidacionesUtiles.validarDistintoDeNull(filas, "filas");
        Posicion entrada = buscarPosicion(filas, 'E');
        ValidacionesUtiles.validarDistintoDeNull(filas[0], "fila validada");
        int columnas = filas[0].length();
        Plano plano = new Plano(filas.length, columnas, tablero, piso, entrada);
        cargarCeldas(plano, filas, columnas);
        return plano;
    }

    private Ubicacion buscarSalida(Plano[][] planos) {
        Plano ultimoPlano = planos[planos.length - 1][planos[0].length - 1];
        Posicion posicion = buscarPosicion(ultimoPlano, 'S');
        return ultimoPlano.ubicacionDe(posicion);
    }

    private Posicion buscarPosicion(Plano plano, char simbolo) {
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                if (plano.celdaEn(posicion).simbolo() == simbolo) {
                    return posicion;
                }
            }
        }
        throw new IllegalStateException(
                "El validador aceptó un plano sin el símbolo '" + simbolo + "'");
    }

    private Posicion buscarPosicion(String[] filas, char simbolo) {
        for (int indiceFila = 0; indiceFila < filas.length; indiceFila++) {
            ValidacionesUtiles.validarDistintoDeNull(filas[indiceFila], "fila validada");
            int indiceColumna = filas[indiceFila].indexOf(simbolo);
            if (indiceColumna >= 0) {
                return new Posicion(indiceFila + 1, indiceColumna + 1);
            }
        }
        throw new IllegalStateException(
                "El validador aceptó un plano sin el símbolo '" + simbolo + "'");
    }

    private void cargarCeldas(Plano plano, String[] filas, int columnas) {
        for (int indiceFila = 0; indiceFila < filas.length; indiceFila++) {
            String fila = filas[indiceFila];
            for (int indiceColumna = 0; indiceColumna < columnas; indiceColumna++) {
                Posicion posicion = new Posicion(indiceFila + 1, indiceColumna + 1);
                char simbolo = fila.charAt(indiceColumna);
                plano.poner(posicion, fabrica.crear(simbolo));
                agregarEntidad(plano, simbolo, posicion);
            }
        }
    }

    private void agregarEntidad(Plano plano, char simbolo, Posicion posicion) {
        if (simbolo == 'C') {
            Aplicable contenido = catalogoContenidos.sortear(random);
            plano.cofres().poner(posicion, new Cofre(contenido));
        } else if (simbolo == 'M') {
            Monstruo monstruo = catalogoMonstruos.sortear(random);
            plano.monstruos().agregar(monstruo, posicion);
        }
    }
}
