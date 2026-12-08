package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Inventario de objetos usables de una partida. Guarda un ejemplar por
 * identificador y la cantidad disponible de ese tipo de objeto.
 * La mochila administra los objetos; usarlos es responsabilidad del motor.
 */
public class Mochila {
    private final Map<String, Usable> objetos;
    private final Map<String, Integer> cantidades;

    /**
     * Crea una mochila vacía.
     */
    public Mochila() {
        objetos = new HashMap<>();
        cantidades = new HashMap<>();
    }

    /**
     * Agrega una unidad del objeto. Si el identificador ya está presente,
     * conserva el ejemplar guardado y aumenta su cantidad.
     *
     * @param objeto objeto cuyo identificador estable se agrega a la mochila
     * @throws IllegalArgumentException si el objeto es nulo o su identificador
     *         es nulo o está en blanco
     */
    public void agregar(Usable objeto) {
        ValidacionesUtiles.validarDistintoDeNull(objeto, "objeto");
        String id = objeto.id();
        validarId(id);

        int nuevaCantidad = cantidades.getOrDefault(id, 0) + 1;
        objetos.putIfAbsent(id, objeto);
        cantidades.put(id, nuevaCantidad);
    }

    /**
     * Consulta si queda al menos una unidad del tipo indicado.
     * Es el nombre que utiliza el administrador al validar el uso de objetos.
     *
     * @param id identificador exacto del tipo, distingue mayúsculas y minúsculas
     * @return {@code true} si hay unidades disponibles
     * @throws IllegalArgumentException si el identificador es nulo o está en blanco
     */
    public boolean tiene(String id) {
        return cantidad(id) > 0;
    }

    /**
     * Consulta la misma disponibilidad que {@link #tiene(String)}, conservando
     * el nombre previsto en el documento de diseño del grupo.
     *
     * @param id identificador del tipo
     * @return {@code true} si hay unidades disponibles
     * @throws IllegalArgumentException si el identificador es nulo o está en blanco
     */
    public boolean contiene(String id) {
        return tiene(id);
    }

    /**
     * Consulta cuántas unidades quedan de un tipo.
     *
     * @param id identificador del tipo
     * @return cantidad disponible, o cero si el identificador no está presente
     * @throws IllegalArgumentException si el identificador es nulo o está en blanco
     */
    public int cantidad(String id) {
        validarId(id);
        return cantidades.getOrDefault(id, 0);
    }

    /**
     * Retira una unidad del tipo indicado sin ejecutar el objeto. Al retirar
     * la última unidad, elimina el identificador de ambas tablas.
     *
     * @param id identificador del objeto que se retira
     * @return ejemplar guardado, o {@code null} si no hay unidades
     * @throws IllegalArgumentException si el identificador es nulo o está en blanco
     */
    public Usable sacar(String id) {
        int disponibles = cantidad(id);
        if (disponibles == 0) {
            return null;
        }

        Usable objeto = objetos.get(id);
        if (disponibles == 1) {
            objetos.remove(id);
            cantidades.remove(id);
        } else {
            cantidades.put(id, disponibles - 1);
        }
        return objeto;
    }

    /**
     * Devuelve los identificadores presentes, sin repetidos, en una copia
     * ordenada alfabéticamente. Ese orden permite reproducir los sorteos
     * aunque los objetos se hayan agregado en otro orden.
     *
     * @return copia de los identificadores; modificarla no cambia la mochila
     */
    public List<String> ids() {
        List<String> ids = new ArrayList<>(objetos.keySet());
        Collections.sort(ids);
        return ids;
    }

    /**
     * @return {@code true} si no queda ningún objeto
     */
    public boolean estaVacia() {
        return objetos.isEmpty();
    }

    /**
     * Sortea un identificador entre los tipos presentes y retira una unidad.
     * Todos los identificadores tienen la misma probabilidad, sin ponderar
     * sus cantidades. Usa el generador recibido sin reiniciarlo.
     *
     * @param random generador aleatorio de la partida
     * @return objeto retirado, o {@code null} si la mochila está vacía
     * @throws IllegalArgumentException si el generador es nulo
     */
    public Usable sacarAlAzar(Random random) {
        ValidacionesUtiles.validarDistintoDeNull(random, "random");
        if (estaVacia()) {
            return null;
        }

        List<String> disponibles = ids();
        int indice = random.nextInt(disponibles.size());
        return sacar(disponibles.get(indice));
    }

    private static void validarId(String id) {
        ValidacionesUtiles.validarDistintoDeNull(id, "id");
        ValidacionesUtiles.validarFalso(id.isBlank(),
                "El identificador del objeto no puede estar en blanco");
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /** Dos mochilas son iguales si tienen los mismos objetos, en la misma cantidad. */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        Mochila otra = (Mochila) objeto;
        return cantidades.equals(otra.cantidades) && objetos.equals(otra.objetos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cantidades, objetos);
    }

    /** Por ejemplo "Mochila{LLAVE=2, ESCUDO=1}" (ordenada por id). */
    @Override
    public String toString() {
        return "Mochila" + new TreeMap<>(cantidades);
    }
}
