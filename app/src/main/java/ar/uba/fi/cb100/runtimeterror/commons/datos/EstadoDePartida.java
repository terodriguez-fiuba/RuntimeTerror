package ar.uba.fi.cb100.runtimeterror.commons.datos;

/**
 * Estados posibles de una partida de cualquier juego.
 *
 * El estado no dice quién ganó: eso lo guarda la Partida. Así el enum sirve para cualquier juego
 * y cualquier cantidad de jugadores. PERDIDA es para los juegos de un solo jugador que pueden
 * perder (en la mazmorra, cuando la energía llega a 0); EMPATADA, para los de varios jugadores.
 */
public enum EstadoDePartida {

    EN_CURSO,
    GANADA,
    PERDIDA,
    EMPATADA;

    /**
     * Post: devuelve true si la partida terminó (ganada, perdida o empatada).
     */
    public boolean estaTerminada() {
        return this != EN_CURSO;
    }
}
