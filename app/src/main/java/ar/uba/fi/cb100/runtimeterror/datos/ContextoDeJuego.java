package ar.uba.fi.cb100.runtimeterror.datos;


import java.util.Random;

/**
 * Lo que una celda, un contenido, un monstruo o una acción de la agenda
 * pueden ver y tocar de la partida en curso.
 *
 * <p>Reemplaza la firma del enunciado {@code (Heroe, Agenda)}: con esa firma
 * el Ladrón no llega a la mochila y el Somnífero no llega a los monstruos.
 * La implementa {@code PartidaDeMazmorra}.</p>
 */
public interface ContextoDeJuego {

    /**
     * @return el héroe de la partida
     */
    Heroe heroe();

    /**
     * @return la mochila del héroe, donde se guardan los objetos usables
     */
    Mochila mochila();

    /**
     * @return la agenda de eventos programados para pasos futuros
     */
    AgendaDeMazmorra agenda();

    /**
     * @return la mazmorra completa, con todos sus planos
     */
    Mazmorra mazmorra();

    /**
     * @return el plano donde está el héroe ahora
     */
    Plano planoActual();

    /**
     * La sabe la partida, no el héroe: es el único que cambia de plano.
     *
     * @return dónde está el héroe ahora (tablero, piso y posición)
     */
    Ubicacion ubicacionHeroe();

    /**
     * @return el número del paso en curso (el primero es 1)
     */
    int pasoActual();

    /**
     * @return la bitácora donde se anotan los mensajes para el jugador
     */
    Bitacora bitacora();

    /**
     * @return el generador de números al azar de la partida, creado con la semilla
     */
    Random random();

    /**
     * Lleva al héroe a otra ubicación, aunque sea de otro plano.
     * Lo usan las escaleras y los pasillos.
     *
     * @param destino a dónde va el héroe
     */
    void moverHeroeA(Ubicacion destino);

    /**
     * Termina la partida como ganada. Lo usa la salida.
     */
    void ganar();
}
