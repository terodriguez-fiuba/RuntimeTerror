package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Abrible;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeConexion;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;

/**
 * Una llave que queda en la mochila hasta que el jugador la usa. Abre las
 * celdas vecinas que cumplen Abrible. Si una conecta con otro plano, también
 * abre el extremo opuesto de esa conexión.
 */
public class Llave implements Aplicable, Usable {
    /**
     * Pre: contexto no es null.
     * Post: agrega una unidad a la mochila. Todavía no abre ninguna celda.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.mochila().agregar(this);
    }

    /**
     * Pre: contexto no es null.
     * Post: abre los vecinos de arriba, abajo, izquierda y derecha que cumplen
     *       Abrible y están dentro del plano actual. Si un vecino es una conexión,
     *       también abre su extremo de destino. No mueve al héroe ni cobra energía.
     *
     * Se consulta una capacidad, no una clase concreta. Una celda que no puede
     * abrirse queda igual. ReglaDeUsar ya retiró la unidad de la mochila.
     */
    @Override
    public void usar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        Plano plano = contexto.planoActual();
        Posicion posicion = contexto.ubicacionHeroe().posicion();
        for (Direccion direccion : Direccion.values()) {
            int fila = posicion.fila() + direccion.getDeltaFila();
            int columna = posicion.columna() + direccion.getDeltaColumna();
            if (fila < 1 || columna < 1 || fila > plano.getFilas() || columna > plano.getColumnas()) {
                continue;
            }
            CeldaDeMazmorra celda = plano.celdaEn(new Posicion(fila, columna));
            if (celda instanceof Abrible abrible) {
                abrible.abrir();
                if (celda instanceof CeldaDeConexion conexion) {
                    var destino = conexion.getConexion().destino();
                    CeldaDeMazmorra extremoOpuesto = contexto.mazmorra()
                            .planoDe(destino)
                            .celdaEn(destino.posicion());
                    if (extremoOpuesto instanceof Abrible abribleOpuesto) {
                        abribleOpuesto.abrir();
                    }
                }
            }
        }
    }

    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override
    public String tipo() {
        return "LLAVE";
    }

    /** Post: devuelve el mismo nombre que tipo(), usado como id de la mochila. */
    @Override
    public String id() {
        return tipo();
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
