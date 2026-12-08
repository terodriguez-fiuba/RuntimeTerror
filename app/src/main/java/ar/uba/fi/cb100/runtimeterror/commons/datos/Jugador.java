package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

import java.util.Objects;

/**
 * Quien juega una partida. Sirve para cualquier juego: guarda el nombre y cuántas partidas ganó.
 * Dos jugadores son iguales si tienen el mismo nombre.
 *
 * Es una clase (como en commons del profe) y no una interfaz: el Heroe la extiende.
 */
public class Jugador {
//ATRIBUTOS -----------------------------------------------------------------------------------------------

    private final String nombre;
    private int partidasGanadas;

//CONSTRUCTORES -------------------------------------------------------------------------------------------

    /**
     * Pre: nombre no es null ni está en blanco.
     * Post: el jugador queda con ese nombre y sin partidas ganadas.
     */
    public Jugador(String nombre) {
        ValidacionesUtiles.validarDistintoDeNull(nombre, "nombre");
        ValidacionesUtiles.validarFalso(nombre.isBlank(), "El nombre del jugador no puede estar vacío.");
        this.nombre = nombre;
        this.partidasGanadas = 0;
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------

    /**
     * Post: suma una partida ganada. Lo llama el AdministradorDePartida cuando la partida termina ganada.
     */
    public void sumarPartidaGanada() {
        this.partidasGanadas++;
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------

    /**
     * Post: devuelve el nombre del jugador.
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Post: devuelve cuántas partidas ganó.
     */
    public int getPartidasGanadas() {
        return partidasGanadas;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Jugador otro = (Jugador) o;
        return this.nombre.equals(otro.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
