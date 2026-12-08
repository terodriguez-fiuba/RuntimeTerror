
package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import java.util.Optional;



/**
 * Accion programada que finaliza una suspension temporal
 * de los monstruos de un plano.
 *
 * No modifica el estado de sueno natural.
 *
 * @param plano plano cuyos monstruos recuperan una suspension
 */
public record DespertarTodos(Plano plano) implements ProgramableEnLaMazmorra {

    /** El nombre con que se guarda. */
    public static final String TIPO = "DESPERTAR_TODOS";

    /**
     * Valida el plano asociado a la accion.
     */
    public DespertarTodos {
        ValidacionesUtiles.validarDistintoDeNull(plano, "plano");
    }

    /**
     * Finaliza una suspension temporal de cada monstruo.
     *
     * @param contexto contexto de la partida
     */
    @Override
    public void ejecutar(ContextoDeJuego contexto) {
        for (Monstruo monstruo : plano.monstruos().todos()) {
            monstruo.finalizarSuenoTemporal();
        }
    }

    /**
     * Identifica esta accion para su persistencia.
     *
     * @return identificador de la accion
     */
    @Override
    public String tipo() {
        return TIPO;
    }

    /** El tablero y el piso del plano. */
    @Override
    public Optional<Referencia> referencia(Heroe heroe, Mazmorra mazmorra) {
        return Optional.of(Referencia.aPlano(plano));
    }

    /**
     * Al cargar: la acción vuelve a apuntar al plano cargado de ese tablero y piso.
     */
    public static DespertarTodos desde(Referencia referencia, Heroe heroe, Mazmorra mazmorra) {
        return new DespertarTodos(mazmorra.plano(referencia.tablero(), referencia.piso()));
    }
}
