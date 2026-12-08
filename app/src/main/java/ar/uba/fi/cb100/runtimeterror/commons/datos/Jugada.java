package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import java.util.Objects;

/**
 * Una jugada ya hecha (dato inmutable): quién jugó y en qué número de jugada.
 * La partida guarda la lista de jugadas: es el historial.
 *
 * Qué se jugó depende del juego, y lo agrega cada subclase (en la mazmorra sería el Comando).
 *
 * @param <J> tipo de jugador del juego
 */
public class Jugada<J extends Jugador> {
//ATRIBUTOS -----------------------------------------------------------------------------------------------

    private final J jugador;
    private final int numero;

//CONSTRUCTORES -------------------------------------------------------------------------------------------

    /**
     * Pre: jugador no es null y numero es mayor que 0.
     * Post: la jugada queda creada con esos datos.
     */
    public Jugada(J jugador, int numero) {
        ValidacionesUtiles.validarDistintoDeNull(jugador, "jugador");
        ValidacionesUtiles.esMayorQueCero(numero, "numero");
        this.jugador = jugador;
        this.numero = numero;
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------

    /**
     * Post: devuelve quién jugó.
     */
    public J getJugador() {
        return jugador;
    }

    /**
     * Post: devuelve el número de jugada dentro de la partida (la primera es 1).
     */
    public int getNumero() {
        return numero;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        Jugada<?> otra = (Jugada<?>) objeto;
        return numero == otra.numero && jugador.equals(otra.jugador);
    }

    @Override
    public int hashCode() {
        return Objects.hash(jugador, numero);
    }


    @Override
    public String toString() {
        return numero + ". " + jugador;
    }
}
