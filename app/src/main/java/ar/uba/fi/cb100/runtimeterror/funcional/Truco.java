package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;

/**
 * Un truco (Ctrl + una letra): cambia la partida al instante.
 *
 * <ul>
 *   <li>No es un paso: no avanza el contador, no corre la agenda y no se mueven los monstruos.</li>
 *   <li>No se deshace: lo que cambió queda así, y se guarda así.</li>
 *   <li>Lo común a todos (marcar la carrera como jugada con trucos y avisar en
 *       la bitácora) lo hace {@link Juego}; cada truco hace solo lo suyo.</li>
 * </ul>
 */
public interface Truco {

    /**
     * Pre: la partida está en curso.
     *
     * @param partida la partida que se está jugando
     */
    void activar(PartidaDeMazmorra partida);

    /**
     * @return qué hizo, para la bitácora (por ejemplo "energía al máximo")
     */
    String descripcion();
}
