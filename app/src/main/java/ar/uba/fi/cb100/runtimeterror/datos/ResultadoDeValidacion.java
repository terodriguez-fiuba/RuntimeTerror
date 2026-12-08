package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import java.util.List;

/**
 * Resultado de validar un plano de mazmorra.
 *
 * @param esValido indica si el plano cumple todas las reglas
 * @param errores reglas incumplidas por el plano
 */
public record ResultadoDeValidacion(
        boolean esValido,
        List<String> errores) {

    /**
     * Construye un resultado consistente y protege su lista de errores.
     *
     * <p>Precondición: {@code errores} no es {@code null} ni contiene
     * elementos nulos.</p>
     * <p>Postcondición: un resultado válido no contiene errores y uno inválido
     * contiene al menos uno.</p>
     *
     * @throws IllegalArgumentException si la lista es {@code null}
     * @throws NullPointerException si alguno de sus elementos es {@code null}
     * @throws IllegalArgumentException si el indicador no coincide con la
     *         presencia de errores
     */
    public ResultadoDeValidacion {
        ValidacionesUtiles.validarDistintoDeNull(errores, "errores");
        errores = List.copyOf(errores);

        ValidacionesUtiles.validarFalso(esValido != errores.isEmpty(),
                "Un resultado válido no tiene errores y uno inválido debe tenerlos");
    }

    /**
     * Crea un resultado válido sin errores.
     *
     * @return resultado válido
     */
    public static ResultadoDeValidacion valido() {
        return new ResultadoDeValidacion(true, List.of());
    }

    /**
     * Crea un resultado inválido con los errores indicados.
     *
     * @param errores reglas incumplidas por el plano
     * @return resultado inválido
     */
    public static ResultadoDeValidacion invalido(List<String> errores) {
        return new ResultadoDeValidacion(false, errores);
    }
}
