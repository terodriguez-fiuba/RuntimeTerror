package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.GraphicsEnvironment;

/**
 * El menú de inicio y la vista, que van juntos: los dos por consola o los dos
 * en la ventana.
 *
 * @param menu  lo que se muestra antes de jugar
 * @param vista lo que se muestra mientras se juega
 */
public record Presentacion(MenuDeInicio menu, Vista vista) {

    /**
     * Con pantalla, la ventana (que además sigue escribiendo los BMP). Sin
     * pantalla (por ejemplo, en una terminal remota) no se puede abrir una
     * ventana, así que se juega por consola con los BMP, que es lo obligatorio.
     * En los dos casos la vista va envuelta en VistaConSonido, que agrega los
     * sonidos (si la máquina no tiene audio, no suena nada).
     */
    public static Presentacion elegir() {
        if (GraphicsEnvironment.isHeadless()) {
            return new Presentacion(new MenuPorConsola(System.in, System.out),
                    new VistaConSonido(new VistaBmp(), new SonidosDelJuego()));
        }
        VistaGrafica ventana = new VistaGrafica();
        return new Presentacion(ventana, new VistaConSonido(ventana, new SonidosDelJuego()));
    }
}
