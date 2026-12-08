package ar.uba.fi.cb100.runtimeterror.funcional;

/**
 * Define el contrato para generar planos de laberinto a partir de JSON.
 */
public interface GeneradorDeLaberinto {

    /**
     * Genera un plano de laberinto a partir de parámetros serializados.
     *
     * <p>Precondición: {@code parametrosJson} respeta el contrato JSON acordado.</p>
     * <p>Postcondición: devuelve el plano generado serializado como JSON.</p>
     *
     * @param parametrosJson parámetros de generación en formato JSON
     * @return plano generado en formato JSON
     */
    String generar(String parametrosJson);
}
