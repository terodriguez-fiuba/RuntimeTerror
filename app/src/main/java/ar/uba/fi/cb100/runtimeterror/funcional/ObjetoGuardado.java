package ar.uba.fi.cb100.runtimeterror.funcional;

import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;

/**
 * Un objeto de la mochila, como datos simples: su id y cuántos hay.
 *
 * @param id       identificador del objeto en la mochila
 * @param cantidad cuántos objetos con ese id hay
 */
record ObjetoGuardado(String id, int cantidad) {

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Copia todos los objetos de la mochila, en el orden de ids() (alfabético).
     * @param mochila la mochila a guardar
     * @return un ObjetoGuardado por cada id
     */
    static List<ObjetoGuardado> deMochila(Mochila mochila) {
        List<ObjetoGuardado> objetos = new ArrayList<>();
        for (String id : mochila.ids()) {
            objetos.add(new ObjetoGuardado(id, mochila.cantidad(id)));
        }
        return objetos;
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Hace el camino inverso de deMochila: mete en la mochila tantos objetos como había.
     * Cada uno se crea nuevo con el Catalogo y se agrega de a una unidad, como cuando se
     * abre un cofre. No se llama a aplicar: cargar la partida no vuelve a abrir el cofre.
     * @param mochila  la mochila de la partida cargada
     * @param usables  el Catalogo de los objetos que van a la mochila
     */
    void agregarA(Mochila mochila, Catalogo<Usable> usables) {
        for (int i = 0; i < cantidad; i++) {
            mochila.agregar(usables.crear(id));
        }
    }
}
