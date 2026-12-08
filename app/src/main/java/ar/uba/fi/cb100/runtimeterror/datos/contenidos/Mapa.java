package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;

/**
 * Un contenido que muestra información del plano al abrir el cofre. Lo marca
 * como visitado y anota cuántos cofres quedan y dónde está la salida.
 * La información en la bitácora sirve también cuando la vista ya muestra todo.
 */
public class Mapa implements Aplicable {
    /**
     * Pre: contexto no es null.
     * Post: marca todo el plano actual como visitado y deja en la bitácora sus
     *       cofres pendientes y la ubicación completa de la salida. No va a la mochila.
     *
     * El motor aplica el contenido antes de retirar el cofre. Si este mapa es el
     * que se está abriendo, no se cuenta a sí mismo como un cofre pendiente.
     * Tablero y piso se muestran desde 1, como fila y columna.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        Plano plano = contexto.planoActual();
        int restantes = plano.cofres().todos().size();
        Cofre actual = plano.cofres().en(contexto.ubicacionHeroe().posicion());
        if (actual != null && actual.getContenido() == this) {
            restantes--;
        }
        Ubicacion salida = contexto.mazmorra().getSalida();
        String cantidad = restantes == 1 ? "queda 1 cofre" : "quedan " + restantes + " cofres";
        plano.marcarTodoVisitado();
        contexto.bitacora().anotar("Mapa: " + cantidad + " en este plano. Salida: tablero "
                + (salida.tablero() + 1) + ", piso " + (salida.piso() + 1)
                + ", fila " + salida.posicion().fila()
                + ", columna " + salida.posicion().columna() + ".");
    }

    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override
    public String tipo() {
        return "MAPA";
    }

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
