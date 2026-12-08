package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.function.Predicate;

/**
 * Los eventos que tienen que pasar en pasos futuros, para cualquier juego por pasos.
 *
 * <p>Es una cola de prioridad ({@link PriorityQueue}, un heap): el próximo
 * evento siempre está adelante, sin recorrer toda la agenda. Insertar y sacar
 * cuestan O(log n) y mirar el próximo, O(1) (pregunta 1 del informe).</p>
 *
 * @param <C> lo que reciben las acciones al ejecutarse (en la mazmorra, la partida)
 * @param <A> el tipo de acción que se anota
 */
public class Agenda<C, A extends Programable<C>> {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final PriorityQueue<EventoProgramado<A>> eventos;
    private int siguienteOrden;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Crea una agenda vacía.
     */
    public Agenda() {
        this.eventos = new PriorityQueue<>();
        this.siguienteOrden = 0;
    }

    /**
     * Reconstruye una agenda guardada, respetando el orden de cada evento. Los
     * eventos que se programen después siguen la numeración.
     *
     * @param guardados eventos que tenía la agenda al guardar la partida
     * @throws IllegalArgumentException si la lista o alguno de sus eventos es null
     */
    public Agenda(List<EventoProgramado<A>> guardados) {
        this();
        ValidacionesUtiles.validarDistintoDeNull(guardados, "guardados");
        for (EventoProgramado<A> evento : guardados) {
            ValidacionesUtiles.validarDistintoDeNull(evento, "evento");
            this.eventos.add(evento);
            this.siguienteOrden = Math.max(this.siguienteOrden, evento.orden() + 1);
        }
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Anota una acción para que se ejecute al empezar un paso.
     *
     * @param paso   paso en el que se ejecuta
     * @param accion qué se ejecuta
     * @return el evento anotado
     * @throws IllegalArgumentException si el paso no es positivo o la acción es null
     */
    public EventoProgramado<A> programar(int paso, A accion) {
        EventoProgramado<A> evento = new EventoProgramado<>(paso, this.siguienteOrden, accion);
        this.eventos.add(evento);
        this.siguienteOrden++;
        return evento;
    }

    /**
     * Ejecuta, en orden, todos los eventos cuyo paso ya llegó, y los saca de la agenda.
     *
     * <p>Cada evento se saca <b>antes</b> de ejecutarlo: si su acción programa
     * otra para un paso que ya llegó, esa también se ejecuta ahora, y la misma
     * no se agarra dos veces.</p>
     *
     * @param pasoActual paso que está empezando
     * @param contexto   el juego en curso, que reciben las acciones
     * @return cuántos eventos se ejecutaron
     * @throws IllegalArgumentException si el contexto es null
     */
    public int ejecutarVencidos(int pasoActual, C contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        int ejecutados = 0;
        while (!this.eventos.isEmpty() && this.eventos.peek().vencioEn(pasoActual)) {
            EventoProgramado<A> evento = this.eventos.poll();   // se saca antes de ejecutar
            evento.accion().ejecutar(contexto);
            ejecutados++;
        }
        return ejecutados;
    }

//GETTERS COMPLEJOS ---------------------------------------------------------------------------------------
    /**
     * En qué paso pasa el primer evento cuya acción cumple una condición. La
     * condición la pone cada juego (la mazmorra pregunta "¿quita este efecto?").
     *
     * @param condicion qué tiene que cumplir la acción
     * @return el paso más chico de los que cumplen, o null si ninguno cumple
     * @throws IllegalArgumentException si la condición es null
     */
    public Integer pasoDelPrimero(Predicate<? super A> condicion) {
        ValidacionesUtiles.validarDistintoDeNull(condicion, "condicion");
        Integer paso = null;
        for (EventoProgramado<A> evento : this.eventos) {   // la cola no se recorre en orden: se busca el menor
            if (condicion.test(evento.accion()) && (paso == null || evento.paso() < paso)) {
                paso = evento.paso();
            }
        }
        return paso;
    }

    /**
     * @return una copia de los eventos pendientes, del primero al último (para guardar la partida)
     */
    public List<EventoProgramado<A>> getEventos() {
        List<EventoProgramado<A>> copia = new ArrayList<>(this.eventos);
        Collections.sort(copia);
        return copia;
    }

    /**
     * @return cuántos eventos quedan pendientes
     */
    public int cantidad() {
        return this.eventos.size();
    }

    /**
     * @return true si no queda ningún evento pendiente
     */
    public boolean estaVacia() {
        return this.eventos.isEmpty();
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * No redefine equals ni hashCode: cada agenda es una sola (la de una partida),
     * así que dos agendas son iguales solo si son la misma.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + getEventos();
    }
}
