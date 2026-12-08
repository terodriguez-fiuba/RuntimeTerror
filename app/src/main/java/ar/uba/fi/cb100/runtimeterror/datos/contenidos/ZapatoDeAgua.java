package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.AguaComoPiso;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.QuitarEfecto;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;
import ar.uba.fi.cb100.runtimeterror.datos.ContextoDeJuego;
import java.util.Objects;

/**
 * Un objeto que queda en la mochila hasta que el jugador lo usa. Al usarlo,
 * el agua cuesta como el piso durante 20 pasos; después la agenda quita el efecto.
 */
public class ZapatoDeAgua implements Aplicable, Usable {
    public static final int DURACION = 20;

    private final int costoPiso;

    /**
     * Pre: costoPiso es mayor o igual a 0 y corresponde al costo de la configuración.
     * Post: los zapatos quedan preparados para crear AguaComoPiso con ese costo.
     */
    public ZapatoDeAgua(int costoPiso) {
        ValidacionesUtiles.validarFalso(costoPiso < 0, "El costo del piso no puede ser negativo.");
        this.costoPiso = costoPiso;
    }

    /**
     * Pre: contexto no es null.
     * Post: agrega una unidad a la mochila. Todavía no cambia el costo del agua
     *       ni programa un vencimiento: eso pasa al usarla.
     */
    @Override
    public void aplicar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        contexto.mochila().agregar(this);
    }

    /**
     * Pre: contexto no es null y pasoActual + DURACION entra en un int.
     * Post: agrega un AguaComoPiso nuevo y programa su QuitarEfecto para dentro
     *       de 20 pasos. Cada uso tiene su propio efecto y su propio vencimiento.
     *
     * ReglaDeUsar ya retiró la unidad de la mochila; acá no se vuelve a sacar.
     * QuitarEfecto recibe la misma instancia que se agregó al héroe.
     */
    @Override
    public void usar(ContextoDeJuego contexto) {
        ValidacionesUtiles.validarDistintoDeNull(contexto, "contexto");
        int vencimiento = Math.addExact(contexto.pasoActual(), DURACION);
        AguaComoPiso efecto = new AguaComoPiso(this.costoPiso);
        contexto.heroe().agregarEfecto(efecto);
        contexto.agenda().programar(vencimiento, new QuitarEfecto(efecto));
    }

    /** Post: devuelve el costo del piso que usarán los efectos de estos zapatos. */
    public int getCostoPiso() {
        return this.costoPiso;
    }

    /** Post: devuelve el nombre con el que se registra y guarda este contenido. */
    @Override
    public String tipo() {
        return "ZAPATOS_DE_AGUA";
    }

    /** Post: devuelve el mismo nombre que tipo(), usado como id de la mochila. */
    @Override
    public String id() {
        return tipo();
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        return costoPiso == ((ZapatoDeAgua) objeto).costoPiso;
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), costoPiso);
    }

    @Override
    public String toString() {
        return tipo() + "[costoPiso=" + costoPiso + "]";
    }
}
