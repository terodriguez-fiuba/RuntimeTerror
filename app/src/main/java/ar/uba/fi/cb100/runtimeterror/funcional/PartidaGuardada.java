package ar.uba.fi.cb100.runtimeterror.funcional;

import java.util.List;
import java.util.Random;

import ar.uba.fi.cb100.runtimeterror.datos.AgendaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Bitacora;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;

/**
 * La raíz del archivo de una partida guardada: es lo que Gson escribe y lee entero.
 * Cada campo es un dato simple o un record (Ubicacion, HeroeGuardado), que Gson también sabe escribir.
 *
 * @param dificultad     dificultad de la partida
 * @param pasoActual     número de paso
 * @param cofresAbiertos cuántos cofres abrió el héroe
 * @param random         el Random entero, pasado a texto con randomATexto
 * @param heroe          datos del héroe
 * @param ubicacionHeroe plano y posición del héroe
 * @param mazmorra       planos, escaleras, pasillos y salida
 * @param mochila        los objetos de la mochila, con su cantidad
 * @param bitacora       mensajes de la bitácora, en orden
 * @param agenda         los eventos pendientes (null en partidas guardadas antes de guardarla)
 * @param movimientos    cuántas veces se movió el héroe, para el cansancio
 * @param carrera        los niveles y el puntaje acumulado (null en partidas guardadas antes del modo carrera)
 */
record PartidaGuardada(Dificultad dificultad, int pasoActual, int cofresAbiertos, String random,
                       HeroeGuardado heroe, Ubicacion ubicacionHeroe, MazmorraGuardada mazmorra,
                       List<ObjetoGuardado> mochila, List<String> bitacora,
                       List<EventoGuardado> agenda, int movimientos, Carrera carrera) {

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Copia la partida como datos simples, lista para escribir en el JSON. La partida no cambia.
     * @param partida la partida a guardar
     * @param carrera la carrera a la que pertenece la partida
     * @return la partida como datos simples
     */
    static PartidaGuardada de(PartidaDeMazmorra partida, Carrera carrera) {
        return new PartidaGuardada(
                partida.getDificultad(),
                partida.pasoActual(),
                partida.getCofresAbiertos(),
                RepositorioDePartidas.randomATexto(partida.random()),
                HeroeGuardado.de(partida.heroe()),
                partida.ubicacionHeroe(),
                MazmorraGuardada.de(partida.mazmorra()),
                ObjetoGuardado.deMochila(partida.mochila()),
                partida.bitacora().getMensajes(),
                EventoGuardado.deAgenda(partida.agenda(), partida.heroe(), partida.mazmorra()),
                partida.getMovimientos(),
                carrera);
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Hace el camino inverso de de: crea la partida con la mazmorra y el Random ya rearmados,
     * vuelve a llenar la mochila, le devuelve al héroe sus efectos activos y rearma la agenda
     * con sus eventos pendientes.
     * @param mazmorra la mazmorra rearmada con crearMazmorra
     * @param random   el Random restaurado, el mismo que usaron los catálogos
     * @param usables  el Catalogo de los objetos que van a la mochila
     * @param efectos  el Catalogo de los efectos del héroe
     * @return la partida lista para seguir jugando
     */
    PartidaDeMazmorra crearPartida(Mazmorra mazmorra, Random random, Catalogo<Usable> usables,
                                   Catalogo<Efecto> efectos) {
        Mochila mochilaCargada = new Mochila();
        for (ObjetoGuardado objeto : mochila) {
            objeto.agregarA(mochilaCargada, usables);
        }

        // El orden importa: la agenda apunta a los efectos del héroe y a los monstruos de la
        // mazmorra, así que se arma después de ellos.
        Heroe heroeCargado = heroe.crearHeroe(efectos);
        AgendaDeMazmorra agendaCargada = EventoGuardado.crearAgenda(agenda, heroeCargado, mazmorra);

        PartidaDeMazmorra partida = new PartidaDeMazmorra(heroeCargado, dificultad, mazmorra, ubicacionHeroe,
                mochilaCargada, agendaCargada, new Bitacora(bitacora), random, pasoActual, cofresAbiertos);
        partida.restaurarMovimientos(movimientos);   // 0 en partidas guardadas antes del cansancio
        return partida;
    }

//GETTERS -------------------------------------------------------------------------------------------------
    /**
     * @return la carrera guardada, o una partida suelta si el archivo es de antes del modo carrera
     */
    Carrera carreraOSuelta() {
        return carrera != null ? carrera : Carrera.deUnaPartida(dificultad);
    }
}
