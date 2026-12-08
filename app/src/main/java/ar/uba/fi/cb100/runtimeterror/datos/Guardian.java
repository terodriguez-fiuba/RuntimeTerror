package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Monstruo que patrulla aleatoriamente dentro de un radio
 * alrededor de su posicion inicial.
 *
 * <p>Cambio para registrarlo en el catalogo (Mili, para revisar con Jero):
 * antes recibia el {@code centro} en el constructor, pero el catalogo lo crea
 * con una {@code Fabrica} sin parametros, antes de que el
 * {@code ConstructorDeMazmorra} lo ubique en el plano, asi que no habia
 * ninguna posicion para pasarle. Ahora el centro es la posicion donde nace,
 * y se la pide al plano ({@link Plano#posicionInicialDe(Monstruo)}) cuando
 * decide moverse. Como el plano ya guarda esa posicion, no hace falta
 * guardar nada extra en el Guardian para la persistencia.</p>
 */
public class Guardian extends Monstruo {

    private final int radio;
    private final Random random;

    /**
     * Crea un guardian con su radio de patrulla. El centro de la patrulla
     * es la posicion donde se lo agregue al plano.
     *
     * @param radio distancia maxima permitida desde la posicion inicial
     * @param random generador utilizado para elegir movimientos
     */
    public Guardian(int radio, Random random) {
        ValidacionesUtiles.validarDistintoDeNull(random, "random");
        this.random = random;

        ValidacionesUtiles.validarFalso(radio < 0, "El radio no puede ser negativo");

        this.radio = radio;
    }

    /**
     * Elige aleatoriamente un vecino transitable que se
     * encuentre dentro del radio de patrulla, medido desde
     * la posicion inicial del guardian en el plano.
     * Si no hay movimientos posibles, permanece en su posicion.
     *
     * @param plano plano donde se encuentra el guardian
     * @param heroe posicion del heroe, que no altera su patrulla
     * @return siguiente posicion elegida
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        Posicion actual = plano.monstruos().posicionDe(this);
        Posicion centro = plano.monstruos().posicionInicialDe(this);
        List<Posicion> permitidos = new ArrayList<>();

        for (Posicion vecino : plano.grafo().vecinosTransitables(actual)) {
            if (centro.distancia(vecino) <= radio) {
                permitidos.add(vecino);
            }
        }

        if (permitidos.isEmpty()) {
            return actual;
        }

        int indice = random.nextInt(permitidos.size());
        return permitidos.get(indice);
    }

    /**
     * Aplica la penalizacion del encuentro y devuelve
     * al guardian a su posicion inicial.
     *
     * @param ctx contexto de la partida
     */
    @Override
    protected void alAlcanzarAlHeroe(ContextoDeJuego ctx) {
        golpearYVolverAlInicio(ctx);
    }

    /**
     * Devuelve el radio de patrulla.
     *
     * @return radio de patrulla
     */
    public int radioDePatrulla() {
        return radio;
    }

    /**
     * Devuelve el identificador del tipo de monstruo.
     *
     * @return clave del guardian
     */
    @Override
    public String tipo() {
        return "GUARDIAN";
    }
}
