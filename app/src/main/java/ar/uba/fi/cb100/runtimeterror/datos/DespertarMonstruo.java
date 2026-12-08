
package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import java.util.List;
import java.util.Optional;



/**
 * Accion programada que despierta a un monstruo.
 *
 * La agenda determina en que paso debe ejecutarse.
 *
 * @param monstruo monstruo que debe despertarse
 */
public record DespertarMonstruo(Monstruo monstruo) implements ProgramableEnLaMazmorra {

    /** El nombre con que se guarda. */
    public static final String TIPO = "DESPERTAR_MONSTRUO";

    /**
     * Valida el monstruo que se desea despertar.
     *
     * @throws IllegalArgumentException si el monstruo es null
     */
    public DespertarMonstruo {
        ValidacionesUtiles.validarDistintoDeNull(monstruo, "monstruo");
    }

    /**
     * Despierta al monstruo asociado a esta accion.
     *
     * @param contexto contexto actual de la partida
     */
    @Override
    public void ejecutar(ContextoDeJuego contexto) {
        monstruo.despertar();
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

    /**
     * El plano donde está el monstruo y su número en la lista de ese plano
     * (buscando ese mismo objeto, con ==). El monstruo no sabe en qué plano está:
     * se lo busca en la mazmorra.
     */
    @Override
    public Optional<Referencia> referencia(Heroe heroe, Mazmorra mazmorra) {
        for (Plano plano : mazmorra.todosLosPlanos()) {
            List<Monstruo> monstruos = plano.monstruos().todos();
            for (int i = 0; i < monstruos.size(); i++) {
                if (monstruos.get(i) == this.monstruo) {
                    return Optional.of(Referencia.aMonstruo(plano, i));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Al cargar: la acción vuelve a apuntar al monstruo que está en ese lugar del plano cargado.
     */
    public static DespertarMonstruo desde(Referencia referencia, Heroe heroe, Mazmorra mazmorra) {
        Plano plano = mazmorra.plano(referencia.tablero(), referencia.piso());
        return new DespertarMonstruo(plano.monstruos().todos().get(referencia.indice()));
    }
}
