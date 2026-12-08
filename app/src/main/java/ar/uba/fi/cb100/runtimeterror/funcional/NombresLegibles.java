package ar.uba.fi.cb100.runtimeterror.funcional;

/**
 * Pasa el tipo() de un contenido u objeto (ZAPATOS_DE_AGUA) a un nombre para
 * mostrarle al jugador (zapatos de agua).
 *
 * <p>No pregunta de qué clase es nada: trabaja solo con el texto del tipo, así
 * que un contenido nuevo se muestra bien sin tocar esta clase.</p>
 */
public final class NombresLegibles {

    private NombresLegibles() {
        // Solo métodos de clase.
    }

    /**
     * Pre: tipo no es null.
     * Post: devuelve el tipo en minúsculas y con espacios en vez de guiones bajos.
     * @param tipo el tipo() de un contenido o el id() de un objeto de la mochila
     * @return el nombre para mostrar
     */
    public static String de(String tipo) {
        return tipo.toLowerCase().replace('_', ' ');
    }
}
