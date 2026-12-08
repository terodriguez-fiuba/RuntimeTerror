package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.util.List;

import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;

/**
 * Presenta la partida mediante consola, imágenes BMP u otra interfaz.
 */
public interface Vista {

    /**
     * Muestra un estado válido de la partida después de un paso.
     * @param partida partida a mostrar
     */
    void mostrar(PartidaDeMazmorra partida);

    /**
     * Lee una acción para la partida activa y devuelve el comando correspondiente.
     * @param partida partida cuyo contexto se usa para leer la acción
     * @return comando ingresado por el jugador
     */
    Comando leerComando(PartidaDeMazmorra partida);

    /**
     * Muestra el puntaje final y las entradas del ranking de la partida terminada.
     * @param puntaje puntaje final
     * @param top10 entradas del ranking a mostrar
     */
    void mostrarFin(Puntaje puntaje, List<EntradaDeRanking> top10);

    /**
     * Antes de cada nivel del modo carrera (no se llama en una partida suelta).
     * Por defecto no hace nada; la ventana lo usa para mostrar en qué nivel se va.
     *
     * @param carrera la carrera, parada en el nivel que empieza
     */
    default void empezarNivel(Carrera carrera) {
    }

    /**
     * Al ganar un nivel del modo carrera cuando todavía quedan más. Por defecto lo
     * escribe en la consola; la ventana muestra su propia pantalla y espera un clic.
     *
     * @param carrera  la carrera, parada en el nivel que se acaba de ganar
     * @param delNivel el puntaje de ese nivel
     */
    default void mostrarNivelSuperado(Carrera carrera, Puntaje delNivel) {
        System.out.println("¡Nivel " + carrera.numeroDeNivel() + " de " + carrera.cantidadDeNiveles()
                + " superado! Puntaje del nivel: " + delNivel.total()
                + ". Acumulado: " + carrera.totalCon(delNivel).total() + ".");
    }
}
