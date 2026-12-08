package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;

/**
 * Una brújula que se guarda en la mochila y se consulta al usarla.
 * Indica hacia dónde está la salida; no busca un camino que evite obstáculos.
 */
public class Brujula implements Aplicable, Usable {
    /**
     * Pre: contexto no es null.
     * Post: agrega una unidad a la mochila, sin anotar todavía la orientación.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.mochila().agregar(this);
    }

    /**
     * Pre: contexto no es null.
     * Post: anota la orientación hacia la salida si está en el mismo plano; si
     *       está en otro, informa su tablero y piso, contados desde 1.
     *       Si el héroe ya está en la salida, lo avisa. No mueve al héroe.
     *
     * ReglaDeUsar ya retiró el objeto de la mochila antes de llamar a este método.
     */
    @Override
    public void usar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        Ubicacion actual = contexto.ubicacionHeroe();
        Ubicacion salida = contexto.mazmorra().getSalida();
        String mensaje;
        if (!actual.mismoPlano(salida)) {
            mensaje = "La salida está en el tablero " + (salida.tablero() + 1)
                    + ", piso " + (salida.piso() + 1) + ".";
        } else if (actual.posicion().equals(salida.posicion())) {
            mensaje = "Brújula: ya estás en la salida.";
        } else {
            mensaje = "La salida está al " + orientacion(actual.posicion(), salida.posicion()) + ".";
        }
        contexto.bitacora().anotar(mensaje);
    }

    /**
     * Pre: las posiciones son distintas y pertenecen al mismo plano.
     * Post: devuelve la orientación cardinal, combinando ambas direcciones si hace falta.
     */
    private String orientacion(Posicion actual, Posicion salida) {
        String vertical = salida.fila() < actual.fila() ? "norte"
                : salida.fila() > actual.fila() ? "sur" : "";
        String horizontal = salida.columna() < actual.columna() ? "oeste"
                : salida.columna() > actual.columna() ? "este" : "";
        if (vertical.isEmpty()) return horizontal;
        if (horizontal.isEmpty()) return vertical;
        return vertical + " y al " + horizontal;
    }
    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override public String tipo() { return "BRUJULA"; }
    /** Post: devuelve el mismo nombre que tipo(), usado como id de la mochila. */
    @Override public String id() { return tipo(); }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /** No tiene estado: dos son iguales si son de la misma clase. */
    @Override
    public boolean equals(Object objeto) {
        return objeto != null && getClass() == objeto.getClass();
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return tipo();
    }
}
