package ar.uba.fi.cb100.runtimeterror.datos;

import java.util.List;
import java.util.Optional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Retira una activación del héroe cuando vence su evento en la agenda.
 *
 * @param efecto instancia que se agregó al héroe al usar el contenido temporal
 */
public record QuitarEfecto(Efecto efecto) implements ProgramableEnLaMazmorra {

    /** El nombre con que se guarda. */
    public static final String TIPO = "QUITAR_EFECTO";

    /** @throws IllegalArgumentException si el efecto es null */
    public QuitarEfecto {
        ValidacionesUtiles.validarDistintoDeNull(efecto, "efecto");
    }

    /**
     * Si el efecto ya no está activo, no hace nada.
     * @throws IllegalArgumentException si el contexto es null
     */
    @Override
    public void ejecutar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.heroe().quitarEfecto(this.efecto);
    }

    /** Permite consultar el vencimiento de esta activación sin preguntar su clase. */
    @Override
    public boolean quitaElEfecto(Efecto efecto) {
        return this.efecto == efecto;
    }

    /**
     * El número del efecto en la lista del héroe (buscando ese mismo objeto, con ==).
     * Si ya no lo tiene, no hace falta guardar esta acción.
     */
    @Override
    public Optional<Referencia> referencia(Heroe heroe, Mazmorra mazmorra) {
        List<Efecto> efectos = heroe.getEfectos();
        for (int i = 0; i < efectos.size(); i++) {
            if (efectos.get(i) == this.efecto) {
                return Optional.of(Referencia.aEfecto(i));
            }
        }
        return Optional.empty();
    }

    /**
     * Al cargar: la acción vuelve a apuntar al efecto que está en ese lugar del héroe cargado.
     */
    public static QuitarEfecto desde(Referencia referencia, Heroe heroe, Mazmorra mazmorra) {
        return new QuitarEfecto(heroe.getEfectos().get(referencia.indice()));
    }

    @Override
    public String tipo() {
        return TIPO;
    }
}
