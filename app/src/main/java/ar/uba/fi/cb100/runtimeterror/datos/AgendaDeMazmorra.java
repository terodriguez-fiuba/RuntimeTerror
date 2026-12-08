package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Agenda;
import ar.uba.fi.cb100.runtimeterror.commons.datos.EventoProgramado;

import java.util.List;

/**
 * La agenda de la mazmorra: la {@link Agenda} genérica de commons, con
 * acciones que reciben la partida, y la pregunta propia de este juego
 * (cuándo se termina un efecto).
 */
public class AgendaDeMazmorra extends Agenda<ContextoDeJuego, ProgramableEnLaMazmorra> {

    /** Crea una agenda vacía. */
    public AgendaDeMazmorra() {
        super();
    }

    /**
     * Reconstruye una agenda guardada, respetando el orden de cada evento.
     *
     * @param guardados eventos que tenía la agenda al guardar la partida
     */
    public AgendaDeMazmorra(List<EventoProgramado<ProgramableEnLaMazmorra>> guardados) {
        super(guardados);
    }

    /**
     * En qué paso se le va a quitar un efecto al héroe.
     *
     * @param efecto el efecto por el que se pregunta
     * @return el paso del primer evento que quita ese efecto, o null si no hay
     *         ninguno (por ejemplo, el Escudo, que dura hasta que se usa)
     */
    public Integer pasoEnQueSeQuita(Efecto efecto) {
        ValidacionesUtiles.validarDistintoDeNull(efecto, "efecto");
        return pasoDelPrimero(accion -> accion.quitaElEfecto(efecto));
    }
}
