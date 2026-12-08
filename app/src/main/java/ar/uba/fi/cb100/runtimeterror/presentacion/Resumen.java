package ar.uba.fi.cb100.runtimeterror.presentacion;

import ar.uba.fi.cb100.runtimeterror.commons.datos.EventoProgramado;
import ar.uba.fi.cb100.runtimeterror.datos.ProgramableEnLaMazmorra;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import ar.uba.fi.cb100.runtimeterror.datos.DespertarTodos;
import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;
import ar.uba.fi.cb100.runtimeterror.funcional.NombresLegibles;

/**
 * Todo lo que muestra el panel lateral, ya convertido en textos y números.
 *
 * <p>Se arma en el hilo del juego, en el mismo momento en que se dibuja el paso,
 * y después Swing lo pinta cuando puede: así Swing nunca lee la partida mientras
 * el juego la está cambiando.</p>
 *
 * @param avisos     los últimos mensajes de la bitácora, el más nuevo primero
 * @param avisosNuevos cuántos de los primeros avisos son de este paso (se resaltan)
 * @param carrera    en qué nivel de la carrera se va (vacío en una partida suelta)
 */
record Resumen(String nombre, String dificultad, String ubicacion, int energia, int energiaMaxima,
               int paso, int cofres, int puntaje, List<Objeto> mochila, List<String> efectos,
               List<String> avisos, int avisosNuevos, String carrera) {

    /** Cuántos avisos de la bitácora entran en el panel. */
    static final int AVISOS_A_MOSTRAR = 8;

    /**
     * El texto de cada acción de la agenda que ve el jugador, según su tipo(). Las que no
     * están no se muestran: los efectos del héroe ya se muestran solos, y despertar a un
     * Dormilón es una sorpresa.
     */
    private static final Map<String, String> TEXTOS_DE_LA_AGENDA = Map.of(
            DespertarTodos.TIPO, "somnífero (monstruos dormidos)");

    /**
     * Un objeto de la mochila.
     * @param tecla   el número con que se usa (1, 2, ...)
     * @param archivo el sprite, por su id: LLAVE → llave.png
     */
    record Objeto(int tecla, String id, String nombre, int cantidad, String archivo) { }

    /**
     * @param mensajesYaMostrados cuántos mensajes de la bitácora había en el paso anterior
     */
    static Resumen de(PartidaDeMazmorra partida, int mensajesYaMostrados) {
        return de(partida, mensajesYaMostrados, "");
    }

    /**
     * @param carrera por ejemplo "Carrera: nivel 4 de 10 · acumulado 850", o "" en una partida suelta
     */
    static Resumen de(PartidaDeMazmorra partida, int mensajesYaMostrados, String carrera) {
        Ubicacion ubicacion = partida.ubicacionHeroe();
        List<String> avisos = new ArrayList<>(partida.bitacora().ultimos(AVISOS_A_MOSTRAR));
        Collections.reverse(avisos);
        int nuevos = Math.min(avisos.size(), Math.max(0, partida.bitacora().cantidad() - mensajesYaMostrados));
        return new Resumen(partida.heroe().getNombre(), partida.getDificultad().name(),
                "Tablero " + (ubicacion.tablero() + 1) + " · Piso " + (ubicacion.piso() + 1),
                partida.heroe().getEnergia(), partida.heroe().getEnergiaMaxima(),
                partida.pasoActual(), partida.getCofresAbiertos(), partida.puntaje().total(),
                objetos(partida.mochila()), efectos(partida), avisos, nuevos, carrera);
    }

    /** En el orden de {@code Mochila.ids()}, que es el mismo que usan las teclas 1 a 9. */
    private static List<Objeto> objetos(Mochila mochila) {
        List<Objeto> objetos = new ArrayList<>();
        List<String> ids = mochila.ids();
        for (int i = 0; i < ids.size(); i++) {
            String id = ids.get(i);
            objetos.add(new Objeto(i + 1, id, NombresLegibles.de(id), mochila.cantidad(id),
                    id.toLowerCase() + ".png"));
        }
        return objetos;
    }

    /**
     * Los efectos del héroe y las acciones de la agenda que ve el jugador (el Somnífero),
     * cada uno con lo que le falta. Por ejemplo "escalador: 7 pasos",
     * "escudo: hasta que se use" o "somnífero (monstruos dormidos): 4 pasos".
     */
    private static List<String> efectos(PartidaDeMazmorra partida) {
        List<String> efectos = new ArrayList<>();
        for (Efecto efecto : partida.heroe().getEfectos()) {
            Integer pasos = partida.pasosRestantes(efecto);
            String duracion = pasos == null ? "hasta que se use"
                    : pasos + (pasos == 1 ? " paso" : " pasos");
            efectos.add(NombresLegibles.de(efecto.tipo()) + ": " + duracion);
        }
        for (EventoProgramado<ProgramableEnLaMazmorra> evento : partida.agenda().getEventos()) {
            String texto = TEXTOS_DE_LA_AGENDA.get(evento.accion().tipo());
            if (texto != null) {
                int pasos = evento.paso() - partida.pasoActual();
                efectos.add(texto + ": " + pasos + (pasos == 1 ? " paso" : " pasos"));
            }
        }
        return efectos;
    }
}
