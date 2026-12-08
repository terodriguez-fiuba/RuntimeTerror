package ar.uba.fi.cb100.runtimeterror.presentacion;

/**
 * Cuándo se ve el tablero con zoom y qué pasa al apretar la Z.
 *
 * <p>Hay uno por tipo de nivel ({@link ZoomAElegir} en Fácil, {@link ZoomObligatorio}
 * en Medio y Difícil): la vista no pregunta en qué dificultad está, le pregunta al modo.
 * Se arma uno nuevo en cada nivel, así que lo que cuenta es por nivel.</p>
 *
 * <p>Es solo de la vista: no cambia la partida y no se guarda.</p>
 */
interface ModoDeZoom {

    /**
     * @param paso el paso actual de la partida
     * @return true si en ese paso el tablero se ve con zoom
     */
    boolean conZoom(int paso);

    /**
     * El jugador apretó la Z.
     *
     * @param paso el paso actual de la partida
     * @return qué pasó, para avisarle al jugador ("" si no hace falta)
     */
    String apretarZ(int paso);

    /**
     * @param paso el paso actual de la partida
     * @return algo para recordarle al jugador en cada paso ("" si no hay nada)
     */
    String recordatorio(int paso);
}
