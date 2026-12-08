package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Hace que atravesar agua cueste lo mismo que el piso configurado.
 * Cada activación conserva su identidad para poder vencer por separado.
 * El contenido que lo activa programa su vencimiento en la agenda.
 */
public class AguaComoPiso extends Efecto {

    private final int costoPiso;

    /**
     * @param costoPiso costo del piso tomado de la configuración
     * @throws IllegalArgumentException si el costo es negativo; cero es válido
     */
    public AguaComoPiso(int costoPiso) {
        ValidacionesUtiles.validarFalso(costoPiso < 0, "El costo del piso no puede ser negativo.");
        this.costoPiso = costoPiso;
    }

    /** Devuelve el costo del piso, independientemente del costo original del agua. */
    @Override
    public int costoAgua(int costo) {
        return this.costoPiso;
    }

    /** @return costo necesario para reconstruir el efecto al cargar la partida */
    public int getCostoPiso() {
        return this.costoPiso;
    }

    @Override
    public String tipo() {
        return "ZAPATOS_DE_AGUA";
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    @Override
    public String toString() {
        return tipo() + "[costoPiso=" + costoPiso + "]";
    }
}
