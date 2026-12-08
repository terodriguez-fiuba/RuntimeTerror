
package ar.uba.fi.cb100.runtimeterror.commons.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import org.jgrapht.Graph;
import org.jgrapht.GraphPath;
import org.jgrapht.alg.shortestpath.DijkstraShortestPath;


/**
 * Calcula caminos de costo minimo en un grafo con pesos (Dijkstra, con JGraphT).
 *
 * <p>Es generico: sirve para cualquier grafo. En la mazmorra, los vertices son
 * las posiciones del plano y lo usan el Cazador, el Ladron y el Dormilon.</p>
 */
public final class CaminoMinimo {

    private CaminoMinimo() {
    }

    /**
     * Calcula el siguiente vertice hacia el destino mediante Dijkstra.
     * Si no existe un camino, el origen permanece sin cambios.
     *
     * @param grafo grafo dirigido y ponderado
     * @param desde vertice inicial
     * @param hasta vertice de destino
     * @param <V> tipo de los vertices (en la mazmorra, Posicion)
     * @param <E> tipo de las aristas
     * @return el primer paso del camino minimo, o el vertice inicial si no hay camino
     */
    public static <V, E> V siguientePaso(
            Graph<V, E> grafo,
            V desde,
            V hasta) {

        ValidacionesUtiles.validarDistintoDeNull(grafo, "grafo");
        ValidacionesUtiles.validarDistintoDeNull(desde, "desde");
        ValidacionesUtiles.validarDistintoDeNull(hasta, "hasta");

        if (desde.equals(hasta)) {
            return desde;
        }

        if (!grafo.containsVertex(desde)
                || !grafo.containsVertex(hasta)) {
            return desde;
        }

        GraphPath<V, E> camino =
                DijkstraShortestPath.findPathBetween(
                        grafo, desde, hasta);

        if (camino == null) {
            return desde;
        }

        return camino.getVertexList().get(1);
    }
}
