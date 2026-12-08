package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;

/**
 * Lo que hace un tipo de comando durante un paso (mover, usar, esperar).
 *
 * <p>El administrador tiene una regla por cada tipo de comando que es jugada
 * y le pide a esa regla que se valide y se aplique: así no pregunta con un
 * {@code switch} qué comando es. Para agregar un comando nuevo alcanza con
 * escribir otra regla y registrarla.</p>
 *
 * <p>La regla solo hace lo propio del comando. Lo que es igual para todos
 * (avanzar el paso, la agenda, los monstruos, ver si terminó) lo hace el
 * administrador.</p>
 */
public interface ReglaDeComando {

    /**
     * @param comando el comando que pidió el jugador
     * @param partida la partida en curso
     * @return true si el comando se puede jugar ahora
     */
    boolean esValida(Comando comando, PartidaDeMazmorra partida);

    /**
     * @param comando el comando que no se puede jugar
     * @param partida la partida en curso
     * @return el motivo, para mostrárselo al jugador
     */
    String explicarPorQueNo(Comando comando, PartidaDeMazmorra partida);

    /**
     * Pre: el comando es válido y el paso ya empezó (la agenda ya corrió).
     *
     * @param comando el comando que pidió el jugador
     * @param partida la partida en curso
     */
    void aplicar(Comando comando, PartidaDeMazmorra partida);
}
