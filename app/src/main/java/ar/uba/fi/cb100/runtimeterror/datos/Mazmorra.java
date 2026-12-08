package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultEdge;
import org.jgrapht.graph.DirectedPseudograph;
import org.jgrapht.traverse.BreadthFirstIterator;

/**
 * Representa los planos de una mazmorra organizados por tablero y piso.
 */
public class Mazmorra {
    private final Plano[][] planos;
    private final List<Conexion> conexiones = new ArrayList<>();
    private final Graph<Plano, Conexion> grafoDelMundo =
            new DirectedPseudograph<Plano, Conexion>(null, null, false);
    private final Ubicacion salida;

    /**
     * Crea una mazmorra con todos sus planos y la ubicación de su salida.
     *
     * @param planos planos organizados como {@code planos[tablero][piso]}
     * @param salida ubicación de la salida
     * @throws IllegalArgumentException si la matriz está vacía o
     *         algún plano no coincide con los índices donde aparece
     * @throws IllegalArgumentException si la matriz, una fila, un plano o la salida
     *         es {@code null}
     * @throws IndexOutOfBoundsException si la salida queda fuera de su plano
     */
    public Mazmorra(Plano[][] planos, Ubicacion salida) {
        ValidacionesUtiles.validarDistintoDeNull(planos, "planos");
        ValidacionesUtiles.validarFalso(planos.length == 0, "La mazmorra debe contener al menos un plano");
        this.planos = new Plano[planos.length][];
        for (int tablero = 0; tablero < planos.length; tablero++) {
            Plano[] pisos = planos[tablero];
            ValidacionesUtiles.validarDistintoDeNull(pisos, "planos[" + tablero + "]");
            ValidacionesUtiles.validarFalso(pisos.length == 0,
                    "El tablero " + tablero + " debe contener al menos un piso");

            this.planos[tablero] = pisos.clone();
            for (int piso = 0; piso < pisos.length; piso++) {
                Plano plano = pisos[piso];
                ValidacionesUtiles.validarDistintoDeNull(plano, "planos[" + tablero + "][" + piso + "]");
                ValidacionesUtiles.validarFalso(plano.getTablero() != tablero || plano.getPiso() != piso,
                        "El plano en [" + tablero + "][" + piso + "] debe tener esos mismos índices");
                grafoDelMundo.addVertex(plano);
            }
        }

        ValidacionesUtiles.validarDistintoDeNull(salida, "salida");

        this.salida = salida;
        planoDe(salida);
    }

    /**
     * Devuelve el plano de los índices indicados.
     *
     * @param tablero índice del tablero
     * @param piso índice del piso
     * @return plano correspondiente
     * @throws IndexOutOfBoundsException si alguno de los índices no existe
     */
    public Plano plano(int tablero, int piso) {
        if (tablero < 0 || tablero >= planos.length) {
            throw new IndexOutOfBoundsException("No existe el tablero " + tablero);
        }
        if (piso < 0 || piso >= planos[tablero].length) {
            throw new IndexOutOfBoundsException(
                    "No existe el piso " + piso + " en el tablero " + tablero);
        }
        return planos[tablero][piso];
    }

    /**
     * Devuelve el plano indicado por una ubicación y valida que su posición
     * pertenezca a ese plano.
     *
     * @param ubicacion ubicación que se consulta
     * @return plano que contiene la ubicación
     * @throws IllegalArgumentException si {@code ubicacion} es {@code null}
     * @throws IndexOutOfBoundsException si el tablero, piso o posición no existe
     */
    public Plano planoDe(Ubicacion ubicacion) {
        ValidacionesUtiles.validarDistintoDeNull(ubicacion, "ubicacion");
        Plano plano = plano(ubicacion.tablero(), ubicacion.piso());
        if (!plano.estaDentro(ubicacion.posicion())) {
            throw new IndexOutOfBoundsException(
                    "La posición " + ubicacion.posicion() + " está fuera del plano");
        }
        return plano;
    }

    /**
     * Devuelve todos los planos en orden de tablero y luego de piso.
     *
     * @return lista no modificable de todos los planos
     */
    public List<Plano> todosLosPlanos() {
        List<Plano> resultado = new ArrayList<>();
        for (Plano[] pisos : planos) {
            Collections.addAll(resultado, pisos);
        }
        return Collections.unmodifiableList(resultado);
    }

    /**
     * Devuelve la ubicación de la salida de la mazmorra.
     *
     * @return ubicación de la salida
     */
    public Ubicacion getSalida() {
        return salida;
    }

    /**
     * Devuelve la cantidad de tableros de la mazmorra.
     *
     * @return cantidad de tableros
     */
    public int getCantidadDeTableros() {
        return planos.length;
    }

    /**
     * Devuelve la cantidad de pisos de un tablero.
     *
     * @param tablero índice del tablero
     * @return cantidad de pisos que tiene ese tablero
     * @throws IndexOutOfBoundsException si el tablero no existe
     */
    public int getCantidadDePisos(int tablero) {
        if (tablero < 0 || tablero >= planos.length) {
            throw new IndexOutOfBoundsException("No existe el tablero " + tablero);
        }
        return planos[tablero].length;
    }

    /**
     * Agrega una conexión dirigida a la lista y al grafo del mundo.
     * Para que el recorrido sea posible en ambos sentidos, se deben agregar
     * las dos conexiones.
     *
     * @param conexion conexión que se agrega
     * @throws IllegalArgumentException si {@code conexion} es {@code null}
     * @throws IndexOutOfBoundsException si el origen o destino no pertenece
     *         a un plano de esta mazmorra
     */
    public void agregarConexion(Conexion conexion) {
        ValidacionesUtiles.validarDistintoDeNull(conexion, "conexion");
        Plano origen = planoDe(conexion.origen());
        Plano destino = planoDe(conexion.destino());
        if (!grafoDelMundo.containsEdge(conexion)) {
            grafoDelMundo.addEdge(origen, destino, conexion);
        }
        conexiones.add(conexion);
    }

    /**
     * Devuelve las conexiones agregadas, en orden de inserción.
     *
     * @return copia no modificable de las conexiones
     */
    public List<Conexion> getConexiones() {
        return List.copyOf(conexiones);
    }

    /**
     * Indica si se puede alcanzar una ubicación desde otra, atravesando las
     * conexiones entre los planos de la mazmorra.
     *
     * @param desde ubicación inicial
     * @param hasta ubicación de destino
     * @return {@code true} si existe un camino entre ambas ubicaciones
     * @throws IllegalArgumentException si alguna ubicación es {@code null}
     * @throws IndexOutOfBoundsException si alguna ubicación queda fuera de
     *         esta mazmorra
     */
    public boolean esAlcanzable(Ubicacion desde, Ubicacion hasta) {
        ValidacionesUtiles.validarDistintoDeNull(desde, "desde");
        ValidacionesUtiles.validarDistintoDeNull(hasta, "hasta");
        planoDe(desde);
        planoDe(hasta);
        if (!esTransitable(desde) || !esTransitable(hasta)) {
            return false;
        }

        Graph<Ubicacion, DefaultEdge> grafo = construirGrafoDeUbicaciones();
        BreadthFirstIterator<Ubicacion, DefaultEdge> recorrido =
                new BreadthFirstIterator<>(grafo, desde);
        while (recorrido.hasNext()) {
            if (hasta.equals(recorrido.next())) {
                return true;
            }
        }
        return false;
    }

    private Graph<Ubicacion, DefaultEdge> construirGrafoDeUbicaciones() {
        Graph<Ubicacion, DefaultEdge> grafo =
                new DirectedPseudograph<>(DefaultEdge.class);
        for (Plano plano : todosLosPlanos()) {
            agregarUbicacionesTransitables(plano, grafo);
        }
        for (Ubicacion origen : grafo.vertexSet()) {
            agregarVecinosLocales(origen, grafo);
        }
        for (Conexion conexion : grafoDelMundo.edgeSet()) {
            if (grafo.containsVertex(conexion.origen())
                    && grafo.containsVertex(conexion.destino())) {
                grafo.addEdge(conexion.origen(), conexion.destino());
            }
        }
        return grafo;
    }

    private void agregarUbicacionesTransitables(
            Plano plano, Graph<Ubicacion, DefaultEdge> grafo) {
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                Ubicacion ubicacion = plano.ubicacionDe(posicion);
                if (esTransitable(ubicacion)) {
                    grafo.addVertex(ubicacion);
                }
            }
        }
    }

    private void agregarVecinosLocales(
            Ubicacion origen, Graph<Ubicacion, DefaultEdge> grafo) {
        Plano plano = planoDe(origen);
        for (Posicion posicionVecina : plano.grafo().vecinosTransitables(origen.posicion())) {
            grafo.addEdge(origen, plano.ubicacionDe(posicionVecina));
        }
    }

    private boolean esTransitable(Ubicacion ubicacion) {
        CeldaDeMazmorra celda = planoDe(ubicacion).celdaEn(ubicacion.posicion());
        return celda != null && celda.admite(CeldeableDeMazmorra.COMUN);
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /** No redefine equals ni hashCode: cada partida tiene su única mazmorra. */
    @Override
    public String toString() {
        return "Mazmorra[tableros=" + getCantidadDeTableros()
                + ", planos=" + todosLosPlanos().size()
                + ", salida=" + salida
                + ", conexiones=" + conexiones.size() + "]";
    }
}
