package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Una caja que delega en su contenido el comportamiento que corresponde al
 * abrirla. El plano guarda la posición del cofre.
 *
 * <p>No es genérica: el contenido es cualquier {@link Aplicable}, y nadie
 * necesitaba saber su clase concreta (el profe marcó que el {@code <T>} no aportaba).</p>
 */
public class Cofre implements CeldeableDeMazmorra {
    private final Aplicable contenido;

    /**
     * Crea un cofre con un contenido válido.
     *
     * @param contenido contenido que se aplicará al abrirlo
     * @throws IllegalArgumentException si el contenido es {@code null}
     */
    public Cofre(Aplicable contenido) {
        ValidacionesUtiles.validarDistintoDeNull(contenido, "contenido");
        this.contenido = contenido;
    }

    /**
     * Abre el cofre aplicando su contenido en el contexto recibido.
     * El motor es responsable de acreditar el cofre y retirarlo del plano.
     *
     * @param contexto contexto de la partida actual
     */
    public void abrir(ContextoDeJuego contexto) {
        contenido.aplicar(contexto);
    }

    /**
     * @return contenido guardado en el cofre
     */
    public Aplicable getContenido() {
        return contenido;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /**
     * No redefine equals ni hashCode: dos cofres con el mismo contenido son
     * cofres distintos (están en lugares distintos del plano).
     */
    @Override
    public String toString() {
        return "Cofre[" + contenido + "]";
    }
}
