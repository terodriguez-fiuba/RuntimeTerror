package ar.uba.fi.cb100.runtimeterror.presentacion;

import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;

import java.io.IOException;
import java.util.List;

/**
 * Lo que pasa antes de empezar: se muestra el ranking y se elige si se retoma
 * la partida guardada o se arranca una nueva (con qué dificultad y qué nombre).
 *
 * <p>Hay dos: {@link MenuPorConsola} (pregunta de a una) y {@link VistaGrafica}
 * (la pantalla de inicio de la ventana). {@link Presentacion#elegir()} decide
 * una sola vez cuál se usa; después Main solo conoce esta interfaz.</p>
 */
public interface MenuDeInicio {

    Dificultad DIFICULTAD_POR_DEFECTO = Dificultad.FACIL;
    String NOMBRE_POR_DEFECTO = "Héroe";

    /**
     * @param configuracion      de donde salen los tamaños de cada dificultad
     * @param hayPartidaGuardada si se ofrece retomar
     * @param ranking            el top 10, para mostrarlo
     * @return lo que se eligió
     */
    Eleccion elegir(Configuracion configuracion, boolean hayPartidaGuardada,
                    List<EntradaDeRanking> ranking) throws IOException;

    /**
     * Qué eligió el jugador en la pantalla del final (volver al inicio, reintentar o cerrar).
     * En la consola no hay pantalla del final: se cierra, como siempre.
     *
     * @return la elección de la última pantalla del final
     */
    default AlTerminar alTerminar() {
        return AlTerminar.CERRAR;
    }

    /**
     * El texto de una dificultad, el mismo en la consola y en la ventana.
     * Por ejemplo: "MEDIO: 3 planos de 15 × 20, 6 cofres y 6 monstruos".
     */
    static String descripcion(Dificultad dificultad, Configuracion configuracion) {
        ParametrosDificultad parametros = configuracion.para(dificultad);
        int planos = parametros.tableros() * parametros.pisos();
        return dificultad.name() + ": " + planos + (planos == 1 ? " plano" : " planos")
                + " de " + parametros.filas() + " × " + parametros.columnas()
                + ", " + parametros.cofres() + " cofres y " + parametros.monstruos() + " monstruos";
    }
}
