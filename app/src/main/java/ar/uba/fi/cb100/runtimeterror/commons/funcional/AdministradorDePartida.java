package ar.uba.fi.cb100.runtimeterror.commons.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.EstadoDePartida;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Jugada;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Jugador;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Partida;

import java.util.ArrayList;
import java.util.List;

/**
 * Aplica las reglas de un juego sobre su Partida. Es una clase funcional: no guarda la información
 * de la partida, la lee y la modifica a través de la Partida.
 *
 * jugar(movimiento) es el método plantilla, igual para todos los juegos (como en commons del profe):
 *
 *   en curso? → validarMovimiento → esJugadaValida? → crearJugada → aplicarJugada → registrar
 *             → buscarGanador / estaPerdida / esEmpate → pasarAlSiguienteTurno
 *
 * Cada juego redefine solo los pasos que le cambian. Si la jugada no es válida, se lanza una
 * excepción con el motivo y la partida no cambia (no se cuenta la jugada).
 *
 * Diferencia con el del profe: se agrega el paso estaPerdida() (por defecto, false), para los juegos
 * en los que se puede perder sin que gane otro jugador (en la mazmorra, energía 0).
 *
 * @param <J> tipo de jugador
 * @param <M> tipo de movimiento: lo que se juega en un turno (en la mazmorra, un Comando)
 * @param <P> tipo de partida
 */
public abstract class AdministradorDePartida<J extends Jugador, M, P extends Partida<J>> {
//ATRIBUTOS -----------------------------------------------------------------------------------------------

    private final List<J> jugadores;
    private P partida;

//CONSTRUCTORES -------------------------------------------------------------------------------------------

    /**
     * Pre: jugadores no es null y tiene al menos 1 jugador.
     * Post: el administrador queda sin partida; la subclase tiene que llamar a iniciarNuevaPartida().
     */
    protected AdministradorDePartida(List<J> jugadores) {
        ValidacionesUtiles.validarDistintoDeNull(jugadores, "jugadores");
        ValidacionesUtiles.validarFalso(jugadores.isEmpty(), "Se necesita al menos 1 jugador.");
        this.jugadores = new ArrayList<>(jugadores);
        this.partida = null;
    }

//METODOS ABSTRACTOS --------------------------------------------------------------------------------------

    /**
     * Post: devuelve el nombre del juego (para mostrarlo).
     */
    public abstract String getNombreDelJuego();

    /**
     * Post: crea una partida nueva, en curso, con esos jugadores.
     */
    protected abstract P crearPartida(List<J> jugadores);

    /**
     * Post: devuelve true si el movimiento se puede jugar en el estado actual de la partida.
     */
    public abstract boolean esJugadaValida(M movimiento);

    /**
     * Post: devuelve la jugada que describe lo que va a pasar. Se llama antes de aplicarla.
     */
    protected abstract Jugada<J> crearJugada(J jugador, M movimiento, int numero);

    /**
     * Pre: el movimiento es válido.
     * Post: la partida queda con el movimiento aplicado.
     */
    protected abstract void aplicarJugada(M movimiento, J jugador);

    /**
     * Post: devuelve el ganador, o null si todavía no ganó nadie.
     */
    protected abstract J buscarGanador();

    /**
     * Post: devuelve true si la partida terminó empatada.
     */
    protected abstract boolean esEmpate();

//METODOS QUE SE PUEDEN REDEFINIR -------------------------------------------------------------------------

    /**
     * Post: devuelve true si la partida terminó perdida. Por defecto, nunca se pierde.
     */
    protected boolean estaPerdida() {
        return false;
    }

    /**
     * Post: deja la partida recién creada lista para jugar. Por defecto, no hace nada.
     */
    protected void prepararPartida(P partida) {
    }

    /**
     * Post: lanza una excepción si el movimiento está mal formado. Por defecto, no valida nada.
     */
    protected void validarMovimiento(M movimiento) {
    }

    /**
     * Post: pasa el turno al siguiente jugador. Por defecto, avanza el turno de la partida.
     */
    protected void pasarAlSiguienteTurno() {
        getPartida().avanzarTurno();
    }

    /**
     * Post: devuelve el motivo por el que el movimiento no se puede jugar.
     */
    protected String explicarJugadaInvalida(M movimiento) {
        return "No se puede jugar " + movimiento + ".";
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------

    /**
     * Post: empieza una partida nueva con los mismos jugadores (conservan sus partidas ganadas).
     */
    public final void iniciarNuevaPartida() {
        P nueva = crearPartida(new ArrayList<>(this.jugadores));
        ValidacionesUtiles.validarDistintoDeNull(nueva, "partida creada");
        prepararPartida(nueva);
        this.partida = nueva;
    }

    /**
     * Pre: hay partida, está en curso y movimiento no es null.
     * Post: si el movimiento es válido, se aplica, se registra en el historial, se actualiza el estado
     *       y, si la partida sigue en curso, pasa el turno. Devuelve el estado de la partida.
     *       Si no es válido, lanza IllegalArgumentException con el motivo y la partida no cambia.
     */
    public final EstadoDePartida jugar(M movimiento) {
        P partidaActual = getPartida();
        ValidacionesUtiles.validarEstadoFalso(!partidaActual.estaEnCurso(), "La partida ya terminó.");
        ValidacionesUtiles.validarDistintoDeNull(movimiento, "movimiento");
        validarMovimiento(movimiento);
        if (!esJugadaValida(movimiento)) {   // un if y no validarFalso: el mensaje se arma solo si hace falta
            throw new IllegalArgumentException(explicarJugadaInvalida(movimiento));
        }
        J jugador = partidaActual.getJugadorDeTurno();
        Jugada<J> jugada = crearJugada(jugador, movimiento, partidaActual.getCantidadDeJugadas() + 1);
        aplicarJugada(movimiento, jugador);
        partidaActual.registrarJugada(jugada);
        actualizarEstado();
        if (partidaActual.estaEnCurso()) {
            pasarAlSiguienteTurno();
        }
        return partidaActual.getEstado();
    }

//GETTERS -------------------------------------------------------------------------------------------------

    /**
     * Pre: ya se llamó a iniciarNuevaPartida().
     * Post: devuelve la partida actual.
     */
    public P getPartida() {
        ValidacionesUtiles.validarEstadoFalso(this.partida == null,
                "No hay partida: la subclase tiene que llamar a iniciarNuevaPartida().");
        return this.partida;
    }

    /**
     * Post: devuelve una copia de la lista de jugadores.
     */
    public List<J> getJugadores() {
        return new ArrayList<>(this.jugadores);
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------

    private void actualizarEstado() {
        J ganador = buscarGanador();
        if (ganador != null) {
            getPartida().finalizarConGanador(ganador);
            ganador.sumarPartidaGanada();
        } else if (estaPerdida()) {
            getPartida().finalizarPerdida();
        } else if (esEmpate()) {
            getPartida().finalizarEnEmpate();
        }
    }
}
