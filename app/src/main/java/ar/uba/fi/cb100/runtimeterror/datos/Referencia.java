package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * A qué apunta una acción de la agenda, dicho con números, para poder guardarla.
 *
 * <p>Una acción tiene adentro un objeto (un efecto, un monstruo, un plano), y
 * en un archivo no se puede escribir "este objeto". En cambio sí se puede
 * escribir "el efecto 1 del héroe" o "el monstruo 2 del plano del tablero 0,
 * piso 1". Al cargar, con esos números se encuentra el objeto nuevo que está
 * en el mismo lugar: el guardado guarda los efectos del héroe y los monstruos
 * de cada plano siempre en el mismo orden.</p>
 *
 * <p>Hay tres formas válidas (un campo que no se usa es null):</p>
 * <ul>
 *   <li>a un efecto: tablero y piso null, índice con valor;</li>
 *   <li>a un monstruo: los tres con valor;</li>
 *   <li>a un plano: tablero y piso con valor, índice null.</li>
 * </ul>
 *
 * @param tablero el tablero del plano, o null (un efecto del héroe)
 * @param piso    el piso del plano, o null (un efecto del héroe)
 * @param indice  el número dentro de la lista (efectos del héroe o monstruos del plano), o
 *                null (cuando la acción apunta al plano entero)
 */
public record Referencia(Integer tablero, Integer piso, Integer indice) {

    /**
     * Cómo se guardaba "no se usa" antes de pasar a null. Solo se lee, para que
     * las partidas guardadas antes del cambio se sigan pudiendo cargar.
     */
    private static final int AUSENTE_EN_GUARDADOS_VIEJOS = -1;

    /**
     * @throws IllegalArgumentException si algún número es negativo, si el
     *         tablero tiene valor y el piso no (o al revés), o si los tres son null
     */
    public Referencia {
        tablero = ausenteSiEraViejo(tablero);
        piso = ausenteSiEraViejo(piso);
        indice = ausenteSiEraViejo(indice);
        validarNoNegativo(tablero, "tablero");
        validarNoNegativo(piso, "piso");
        validarNoNegativo(indice, "indice");
        ValidacionesUtiles.validarFalso((tablero == null) != (piso == null),
                "El tablero y el piso van juntos: o los dos tienen valor o los dos son null");
        ValidacionesUtiles.validarFalso(tablero == null && indice == null,
                "Una referencia tiene que apuntar a algo");
    }

    /** El efecto número {@code indice} del héroe. */
    public static Referencia aEfecto(int indice) {
        return new Referencia(null, null, indice);
    }

    /** El monstruo número {@code indice} del plano (tablero, piso). */
    public static Referencia aMonstruo(Plano plano, int indice) {
        ValidacionesUtiles.validarDistintoDeNull(plano, "plano");
        return new Referencia(plano.getTablero(), plano.getPiso(), indice);
    }

    /** El plano (tablero, piso) entero. */
    public static Referencia aPlano(Plano plano) {
        ValidacionesUtiles.validarDistintoDeNull(plano, "plano");
        return new Referencia(plano.getTablero(), plano.getPiso(), null);
    }

    private static Integer ausenteSiEraViejo(Integer valor) {
        return valor != null && valor == AUSENTE_EN_GUARDADOS_VIEJOS ? null : valor;
    }

    private static void validarNoNegativo(Integer valor, String nombre) {
        ValidacionesUtiles.validarFalso(valor != null && valor < 0,
                "El " + nombre + " no puede ser negativo: " + valor);
    }
}
