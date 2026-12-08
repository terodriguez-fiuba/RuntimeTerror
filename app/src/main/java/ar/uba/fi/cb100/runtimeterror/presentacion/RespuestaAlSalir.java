package ar.uba.fi.cb100.runtimeterror.presentacion;

/**
 * Lo que contesta el jugador cuando quiere salir de una partida que no terminó.
 *
 * <p>El orden importa: es el mismo de los botones del diálogo de VistaGrafica.</p>
 */
enum RespuestaAlSalir {
    /** Guarda la partida y después sale. */
    GUARDAR_Y_SALIR,
    /** Sale sin guardar: lo que no se guardó se pierde. */
    SALIR_SIN_GUARDAR,
    /** Se arrepintió: sigue jugando. */
    SEGUIR_JUGANDO
}
