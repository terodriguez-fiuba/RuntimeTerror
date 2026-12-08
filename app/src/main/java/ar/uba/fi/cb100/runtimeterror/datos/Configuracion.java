package ar.uba.fi.cb100.runtimeterror.datos;

import java.util.EnumMap;
import java.util.Map;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Todo lo que se lee de configuracion.json.
 *
 * @param energiaInicial energía con la que arranca el héroe (y su tope)
 * @param costos         lo que cuesta cada terreno
 * @param semilla        la semilla del Random, o null para que cada partida sea distinta
 * @param facil          tamaño y cantidades de la dificultad fácil
 * @param medio          tamaño y cantidades de la dificultad media
 * @param dificil        tamaño y cantidades de la dificultad difícil
 * @param cofres         cuánto hace cada contenido de cofre que tiene un número
 * @param monstruos      los números de los monstruos
 * @param cansancio      cada cuántos movimientos se cansa el héroe en cada dificultad
 */
public record Configuracion(int energiaInicial, Costos costos, Long semilla, ParametrosDificultad facil,
                            ParametrosDificultad medio, ParametrosDificultad dificil, ParametrosDeCofres cofres,
                            ParametrosDeMonstruos monstruos, Map<Dificultad, Desgaste> cansancio) {

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Valida los datos requeridos de la configuración; la semilla puede ser null.
     * El cansancio se copia, así nadie lo cambia desde afuera.
     * @throws IllegalArgumentException si la energía inicial no es positiva, si falta algún dato
     *                                  requerido o si falta el cansancio de alguna dificultad
     */
    public Configuracion {
        ValidacionesUtiles.esMayorQueCero(energiaInicial, "energiaInicial");
        ValidacionesUtiles.validarDistintoDeNull(costos, "costos");
        ValidacionesUtiles.validarDistintoDeNull(facil, "facil");
        ValidacionesUtiles.validarDistintoDeNull(medio, "medio");
        ValidacionesUtiles.validarDistintoDeNull(dificil, "dificil");
        ValidacionesUtiles.validarDistintoDeNull(cofres, "cofres");
        ValidacionesUtiles.validarDistintoDeNull(monstruos, "monstruos");
        ValidacionesUtiles.validarDistintoDeNull(cansancio, "cansancio");
        for (Dificultad dificultad : Dificultad.values()) {
            ValidacionesUtiles.validarDistintoDeNull(cansancio.get(dificultad), "cansancio de " + dificultad);
        }
        cansancio = Map.copyOf(new EnumMap<>(cansancio));
    }

//GETTERS -------------------------------------------------------------------------------------------------
    /**
     * Devuelve los parámetros correspondientes a una dificultad. En caso de ser nula, lanza una excepción.
     * @param dificultad nivel de dificultad
     * @return parámetros de generación del nivel
     */
    public ParametrosDificultad para(Dificultad dificultad) {
        ValidacionesUtiles.validarDistintoDeNull(dificultad, "dificultad");
        return switch (dificultad) {
            case FACIL -> facil;
            case MEDIO -> medio;
            case DIFICIL -> dificil;
        };
    }

    /**
     * @param dificultad nivel de dificultad
     * @return cada cuántos movimientos se cansa el héroe en esa dificultad
     * @throws IllegalArgumentException si la dificultad es null
     */
    public Desgaste cansancioPara(Dificultad dificultad) {
        ValidacionesUtiles.validarDistintoDeNull(dificultad, "dificultad");
        return cansancio.get(dificultad);
    }
}
