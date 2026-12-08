
package ar.uba.fi.cb100.runtimeterror.commons.funcional;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleDirectedWeightedGraph;
import org.junit.jupiter.api.Test;

class CaminoMinimoTest {

    @Test
    void eligeElCaminoMasBaratoAunqueTengaMasPasos() {
        Posicion origen = new Posicion(1, 1);
        Posicion caro = new Posicion(1, 2);
        Posicion destino = new Posicion(1, 3);

        Posicion desvio1 = new Posicion(2, 1);
        Posicion desvio2 = new Posicion(2, 2);
        Posicion desvio3 = new Posicion(2, 3);

        Graph<Posicion, DefaultWeightedEdge> grafo = nuevoGrafo();

        grafo.addVertex(origen);
        grafo.addVertex(caro);
        grafo.addVertex(destino);
        grafo.addVertex(desvio1);
        grafo.addVertex(desvio2);
        grafo.addVertex(desvio3);

        // Camino corto: costo total 21.
        conectar(grafo, origen, caro, 20);
        conectar(grafo, caro, destino, 1);

        // Camino largo: costo total 4.
        conectar(grafo, origen, desvio1, 1);
        conectar(grafo, desvio1, desvio2, 1);
        conectar(grafo, desvio2, desvio3, 1);
        conectar(grafo, desvio3, destino, 1);

        assertEquals(desvio1,
                CaminoMinimo.siguientePaso(grafo, origen, destino));
    }

    @Test
    void permaneceQuietoSiNoExisteCamino() {
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(1, 2);

        Graph<Posicion, DefaultWeightedEdge> grafo = nuevoGrafo();
        grafo.addVertex(origen);
        grafo.addVertex(destino);

        assertEquals(origen,
                CaminoMinimo.siguientePaso(grafo, origen, destino));
    }

    @Test
    void permaneceQuietoSiYaEstaEnElDestino() {
        Posicion origen = new Posicion(1, 1);

        Graph<Posicion, DefaultWeightedEdge> grafo = nuevoGrafo();
        grafo.addVertex(origen);

        assertEquals(origen,
                CaminoMinimo.siguientePaso(grafo, origen, origen));
    }

    @Test
    void respetaLaDireccionDeLasAristas() {
        Posicion origen = new Posicion(1, 1);
        Posicion destino = new Posicion(1, 2);

        Graph<Posicion, DefaultWeightedEdge> grafo = nuevoGrafo();
        grafo.addVertex(origen);
        grafo.addVertex(destino);

        // Solo se permite ir del destino hacia el origen.
        conectar(grafo, destino, origen, 1);

        assertEquals(origen,
                CaminoMinimo.siguientePaso(grafo, origen, destino));

        assertEquals(origen,
                CaminoMinimo.siguientePaso(grafo, destino, origen));
    }

    private static Graph<Posicion, DefaultWeightedEdge> nuevoGrafo() {
        return new SimpleDirectedWeightedGraph<>(
                DefaultWeightedEdge.class);
    }

    private static void conectar(
            Graph<Posicion, DefaultWeightedEdge> grafo,
            Posicion origen,
            Posicion destino,
            double costo) {

        DefaultWeightedEdge arista = grafo.addEdge(origen, destino);
        grafo.setEdgeWeight(arista, costo);
    }
}
