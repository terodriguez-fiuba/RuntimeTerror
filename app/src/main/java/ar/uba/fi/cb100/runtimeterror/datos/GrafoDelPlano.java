package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.jgrapht.Graph;
import org.jgrapht.graph.AsUnmodifiableGraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.graph.SimpleDirectedWeightedGraph;

/**
 * El plano visto como grafo, para los caminos de los monstruos: cada celda que
 * puede pisar un monstruo es un vértice, y cada paso a una vecina es una
 * arista que cuesta lo que cuesta el terreno de destino.
 *
 * <p>El grafo se arma la primera vez que se pide y se guarda hasta que cambia
 * una celda del plano (el plano avisa con {@link #invalidar()}).</p>
 */
public class GrafoDelPlano {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Plano plano;
    /** Null hasta que se pide, o después de que cambió una celda. */
    private Graph<Posicion, DefaultWeightedEdge> grafo;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @param plano el plano que representa (lo crea el propio plano)
     */
    GrafoDelPlano(Plano plano) {
        ValidacionesUtiles.validarDistintoDeNull(plano, "plano");
        this.plano = plano;
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Las vecinas que puede pisar un monstruo cualquiera, en el orden de
     * {@link Direccion} (arriba, abajo, izquierda, derecha).
     *
     * @throws IndexOutOfBoundsException si la posición queda fuera del plano
     */
    public List<Posicion> vecinosTransitables(Posicion posicion) {
        plano.validarPosicion(posicion);
        List<Posicion> vecinos = new ArrayList<>(4);
        for (Direccion direccion : Direccion.values()) {
            int fila = posicion.fila() + direccion.getDeltaFila();
            int columna = posicion.columna() + direccion.getDeltaColumna();
            // Posicion no acepta filas ni columnas menores a 1: el borde se mira antes de crearla
            if (fila < 1 || columna < 1 || fila > plano.getFilas() || columna > plano.getColumnas()) {
                continue;
            }
            Posicion vecina = new Posicion(fila, columna);
            if (laPisaUnMonstruo(vecina)) {
                vecinos.add(vecina);
            }
        }
        return Collections.unmodifiableList(vecinos);
    }

    /**
     * @return el grafo dirigido y con pesos del plano, para Dijkstra (no modificable)
     */
    public Graph<Posicion, DefaultWeightedEdge> comoGrafo() {
        if (grafo == null) {
            grafo = construir();
        }
        return grafo;
    }

    /**
     * Cambió una celda: el grafo se vuelve a armar la próxima vez que se pida.
     */
    void invalidar() {
        grafo = null;
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    private Graph<Posicion, DefaultWeightedEdge> construir() {
        Graph<Posicion, DefaultWeightedEdge> nuevo = new SimpleDirectedWeightedGraph<>(DefaultWeightedEdge.class);
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                if (laPisaUnMonstruo(posicion)) {
                    nuevo.addVertex(posicion);
                }
            }
        }
        for (Posicion origen : nuevo.vertexSet()) {
            for (Posicion destino : vecinosTransitables(origen)) {
                DefaultWeightedEdge arista = nuevo.addEdge(origen, destino);
                nuevo.setEdgeWeight(arista, plano.celdaEn(destino).costoBase());
            }
        }
        return new AsUnmodifiableGraph<>(nuevo);
    }

    private boolean laPisaUnMonstruo(Posicion posicion) {
        CeldaDeMazmorra celda = plano.celdaEn(posicion);
        return celda != null && celda.admite(CeldeableDeMazmorra.COMUN);
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    @Override
    public String toString() {
        return "GrafoDelPlano[tablero=" + plano.getTablero() + ", piso=" + plano.getPiso() + "]";
    }
}
