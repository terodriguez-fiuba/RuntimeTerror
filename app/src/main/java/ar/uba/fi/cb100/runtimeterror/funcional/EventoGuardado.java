package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.EventoProgramado;
import ar.uba.fi.cb100.runtimeterror.datos.ProgramableEnLaMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.AgendaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Referencia;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Un evento de la agenda, como datos simples: en qué paso, en qué orden, qué
 * tipo de acción y a qué apunta (con números, ver {@link Referencia}).
 *
 * @param paso       en qué paso se ejecuta
 * @param orden      el orden de llegada (desempata eventos del mismo paso)
 * @param tipo       el tipo() de la acción
 * @param referencia a qué apunta
 */
record EventoGuardado(int paso, int orden, String tipo, Referencia referencia) {

    /**
     * Copia los eventos pendientes de la agenda, en orden. Los que ya no apuntan
     * a nada (un efecto que ya se quitó) no se guardan: no harían nada.
     */
    static List<EventoGuardado> deAgenda(AgendaDeMazmorra agenda, Heroe heroe, Mazmorra mazmorra) {
        ValidacionesUtiles.validarDistintoDeNull(agenda, "agenda");
        List<EventoGuardado> guardados = new ArrayList<>();
        for (EventoProgramado<ProgramableEnLaMazmorra> evento : agenda.getEventos()) {
            Optional<Referencia> referencia = evento.accion().referencia(heroe, mazmorra);
            referencia.ifPresent(apunta -> guardados.add(
                    new EventoGuardado(evento.paso(), evento.orden(), evento.accion().tipo(), apunta)));
        }
        return guardados;
    }

    /**
     * Vuelve a armar la agenda. Se llama <b>después</b> de cargar el héroe y la
     * mazmorra: las acciones apuntan a sus efectos, planos y monstruos.
     *
     * @param guardados lo leído del archivo; null en una partida guardada antes de que
     *                  se guardara la agenda (entonces queda vacía)
     */
    static AgendaDeMazmorra crearAgenda(List<EventoGuardado> guardados, Heroe heroe, Mazmorra mazmorra) {
        List<EventoProgramado<ProgramableEnLaMazmorra>> eventos = new ArrayList<>();
        if (guardados != null) {
            for (EventoGuardado guardado : guardados) {
                ProgramableEnLaMazmorra accion = CatalogoDeAcciones.armar(guardado.tipo(), guardado.referencia(), heroe, mazmorra);
                eventos.add(new EventoProgramado<>(guardado.paso(), guardado.orden(), accion));
            }
        }
        return new AgendaDeMazmorra(eventos);
    }
}
