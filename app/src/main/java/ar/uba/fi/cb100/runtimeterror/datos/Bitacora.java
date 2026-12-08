package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

import java.util.ArrayList;
import java.util.List;

/**
 * Los mensajes de la partida para el jugador, del más viejo al más nuevo
 * (por ejemplo, lo que dice la Brújula o qué había en un cofre).
 */
public class Bitacora {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final List<String> mensajes;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Crea una bitácora vacía.
     */
    public Bitacora() {
        this.mensajes = new ArrayList<>();
    }

    /**
     * Reconstruye una bitácora guardada.
     *
     * @param guardados mensajes que tenía al guardar la partida, del más viejo al más nuevo
     * @throws IllegalArgumentException si la lista o alguno de sus mensajes no es válido
     */
    public Bitacora(List<String> guardados) {
        this();
        ValidacionesUtiles.validarDistintoDeNull(guardados, "guardados");
        for (String mensaje : guardados) {
            anotar(mensaje);
        }
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Agrega un mensaje al final.
     *
     * @param mensaje texto para el jugador
     * @throws IllegalArgumentException si el mensaje es null o está vacío
     */
    public void anotar(String mensaje) {
        ValidacionesUtiles.validarDistintoDeNull(mensaje, "mensaje");
        ValidacionesUtiles.validarFalso(mensaje.isBlank(), "El mensaje no puede estar vacío.");
        this.mensajes.add(mensaje);
    }

//GETTERS COMPLEJOS ---------------------------------------------------------------------------------------
    /**
     * @return una copia de todos los mensajes, del más viejo al más nuevo
     */
    public List<String> getMensajes() {
        return new ArrayList<>(this.mensajes);
    }

    /**
     * Los últimos mensajes, para mostrar en pantalla sin llenarla.
     *
     * @param cantidad cuántos mensajes como máximo
     * @return una copia de los últimos mensajes, del más viejo al más nuevo
     * @throws IllegalArgumentException si la cantidad es negativa
     */
    public List<String> ultimos(int cantidad) {
        ValidacionesUtiles.validarFalso(cantidad < 0, "La cantidad no puede ser negativa.");
        int desde = Math.max(0, this.mensajes.size() - cantidad);
        return new ArrayList<>(this.mensajes.subList(desde, this.mensajes.size()));
    }

    /**
     * @return cuántos mensajes hay
     */
    public int cantidad() {
        return this.mensajes.size();
    }

    /**
     * @return true si todavía no se anotó nada
     */
    public boolean estaVacia() {
        return this.mensajes.isEmpty();
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /** Dos bitácoras son iguales si tienen los mismos mensajes, en el mismo orden. */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        return mensajes.equals(((Bitacora) objeto).mensajes);
    }

    @Override
    public int hashCode() {
        return mensajes.hashCode();
    }

    @Override
    public String toString() {
        return "Bitacora" + mensajes;
    }
}
