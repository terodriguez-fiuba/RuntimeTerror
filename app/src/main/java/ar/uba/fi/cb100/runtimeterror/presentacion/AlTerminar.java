package ar.uba.fi.cb100.runtimeterror.presentacion;

/**
 * Qué eligió el jugador en la pantalla del final.
 */
public enum AlTerminar {

    /** Vuelve a la pantalla de inicio para elegir otra dificultad, otro nombre o la carrera. */
    VOLVER_AL_INICIO,

    /** Juega otra vez lo mismo (la misma dificultad, o la carrera desde el nivel 1) con una mazmorra nueva. */
    REINTENTAR,

    /** Cierra el juego. */
    CERRAR
}
