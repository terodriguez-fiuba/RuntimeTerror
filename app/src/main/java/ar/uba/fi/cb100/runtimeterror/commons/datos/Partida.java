package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

import java.util.ArrayList;
import java.util.List;

/**
 * Los datos de una partida de cualquier juego: jugadores, de quién es el turno, el historial
 * de jugadas, el estado y el ganador.
 *
 * Es una clase de dato: no conoce ninguna regla del juego (eso lo hace el AdministradorDePartida),
 * pero cuida sus invariantes (no se juega en una partida terminada, cada jugada es del jugador
 * de turno, el ganador juega la partida).
 *
 * Diferencia con la Partida del profe: acepta 1 jugador o más (la mazmorra tiene uno solo, el héroe)
 * y se puede terminar perdida.
 *
 * @param <J> tipo de jugador del juego
 */
public class Partida<J extends Jugador> {
//ATRIBUTOS -----------------------------------------------------------------------------------------------

    private final List<J> jugadores;
    private final List<Jugada<J>> jugadas;
    private int indiceDelTurno;
    private EstadoDePartida estado;
    private J ganador;

//CONSTRUCTORES -------------------------------------------------------------------------------------------

    /**
     * Pre: jugadores no es null, tiene al menos 1 jugador y ninguno es null ni está repetido.
     * Post: la partida queda en curso, sin jugadas, y le toca al primer jugador de la lista.
     */
    public Partida(List<J> jugadores) {
        ValidacionesUtiles.validarDistintoDeNull(jugadores, "jugadores");
        ValidacionesUtiles.validarFalso(jugadores.isEmpty(), "Una partida necesita al menos 1 jugador.");
        validarJugadoresDistintos(jugadores);
        this.jugadores = new ArrayList<>(jugadores);   // copia: que nadie de afuera la modifique
        this.jugadas = new ArrayList<>();
        this.indiceDelTurno = 0;
        this.estado = EstadoDePartida.EN_CURSO;
        this.ganador = null;
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------

    /**
     * Pre: la partida está en curso, jugada no es null y es del jugador de turno.
     * Post: la jugada queda al final del historial.
     */
    public void registrarJugada(Jugada<J> jugada) {
        validarEnCurso();
        ValidacionesUtiles.validarDistintoDeNull(jugada, "jugada");
        ValidacionesUtiles.validarFalso(!jugada.getJugador().equals(getJugadorDeTurno()),
                "La jugada es de " + jugada.getJugador() + " pero le toca a " + getJugadorDeTurno() + ".");
        this.jugadas.add(jugada);
    }

    /**
     * Pre: la partida está en curso.
     * Post: le toca al siguiente jugador (después del último vuelve al primero).
     *       Con un solo jugador, le sigue tocando al mismo.
     */
    public void avanzarTurno() {
        validarEnCurso();
        this.indiceDelTurno = (this.indiceDelTurno + 1) % this.jugadores.size();
    }

    /**
     * Pre: la partida está en curso y ganador juega esta partida.
     * Post: la partida queda GANADA y ganador queda guardado.
     */
    public void finalizarConGanador(J ganador) {
        validarEnCurso();
        ValidacionesUtiles.validarDistintoDeNull(ganador, "ganador");
        ValidacionesUtiles.validarFalso(!this.jugadores.contains(ganador), ganador + " no juega esta partida.");
        this.ganador = ganador;
        this.estado = EstadoDePartida.GANADA;
    }

    /**
     * Pre: la partida está en curso.
     * Post: la partida queda PERDIDA, sin ganador.
     */
    public void finalizarPerdida() {
        validarEnCurso();
        this.estado = EstadoDePartida.PERDIDA;
    }

    /**
     * Pre: la partida está en curso.
     * Post: la partida queda EMPATADA, sin ganador.
     */
    public void finalizarEnEmpate() {
        validarEnCurso();
        this.estado = EstadoDePartida.EMPATADA;
    }

//GETTERS COMPLEJOS ---------------------------------------------------------------------------------------

    /**
     * Post: devuelve el jugador al que le toca jugar.
     */
    public J getJugadorDeTurno() {
        return this.jugadores.get(this.indiceDelTurno);
    }

    /**
     * Post: devuelve la última jugada del historial, o null si todavía no se jugó nada.
     */
    public Jugada<J> getUltimaJugada() {
        if (this.jugadas.isEmpty()) {
            return null;
        }
        return this.jugadas.get(this.jugadas.size() - 1);
    }

    /**
     * Post: devuelve true si la partida no terminó.
     */
    public boolean estaEnCurso() {
        return this.estado == EstadoDePartida.EN_CURSO;
    }

    /**
     * Post: devuelve cuántas jugadas hay en el historial.
     */
    public int getCantidadDeJugadas() {
        return this.jugadas.size();
    }

    /**
     * Post: devuelve una copia de la lista de jugadores (modificarla no cambia la partida).
     */
    public List<J> getJugadores() {
        return new ArrayList<>(jugadores);
    }

    /**
     * Post: devuelve una copia del historial de jugadas, de la primera a la última.
     */
    public List<Jugada<J>> getJugadas() {
        return new ArrayList<>(jugadas);
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------

    /**
     * Post: devuelve el estado de la partida.
     */
    public EstadoDePartida getEstado() {
        return estado;
    }

    /**
     * Post: devuelve el ganador, o null si la partida no está GANADA.
     */
    public J getGanador() {
        return ganador;
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------

    private void validarEnCurso() {
        ValidacionesUtiles.validarEstadoFalso(!estaEnCurso(), "La partida ya terminó: " + estado + ".");
    }

    private static <J extends Jugador> void validarJugadoresDistintos(List<J> jugadores) {
        for (int i = 0; i < jugadores.size(); i++) {
            ValidacionesUtiles.validarDistintoDeNull(jugadores.get(i), "jugador");
            for (int j = i + 1; j < jugadores.size(); j++) {
                ValidacionesUtiles.validarFalso(jugadores.get(i).equals(jugadores.get(j)),
                        "El jugador " + jugadores.get(i) + " está repetido.");
            }
        }
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * No redefine equals ni hashCode: dos partidas con las mismas jugadas siguen
     * siendo partidas distintas.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[estado=" + estado
                + ", jugadores=" + jugadores
                + ", jugadas=" + jugadas.size()
                + ", ganador=" + ganador + "]";
    }
}
