package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Una acción anotada en la agenda para un paso.
 *
 * <p>Se ordena por paso y, si dos caen en el mismo paso, por orden de llegada.
 * El heap de la agenda no es estable: sin el orden, dos eventos del mismo paso
 * podrían salir en cualquier orden y la misma semilla daría partidas distintas.</p>
 *
 * @param paso   en qué paso se ejecuta (el primero es 1)
 * @param orden  número de llegada a la agenda; desempata eventos del mismo paso
 * @param accion qué se ejecuta
 * @param <A> el tipo de acción
 */
public record EventoProgramado<A>(int paso, int orden, A accion)
        implements Comparable<EventoProgramado<A>> {

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @throws IllegalArgumentException si el paso no es positivo, el orden es negativo
     *                                  o la acción es null
     */
    public EventoProgramado {
        ValidacionesUtiles.esMayorQueCero(paso, "paso");
        ValidacionesUtiles.validarFalso(orden < 0, "El orden no puede ser negativo.");
        ValidacionesUtiles.validarDistintoDeNull(accion, "accion");
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * @param paso número de paso actual
     * @return true si el evento ya tiene que ejecutarse en ese paso
     */
    public boolean vencioEn(int paso) {
        return this.paso <= paso;
    }

//METODOS DE COMPARABLE -----------------------------------------------------------------------------------
    /**
     * Primero el de paso menor; con el mismo paso, el que llegó antes.
     */
    @Override
    public int compareTo(EventoProgramado<A> otro) {
        int porPaso = Integer.compare(this.paso, otro.paso);
        if (porPaso != 0) {
            return porPaso;
        }
        return Integer.compare(this.orden, otro.orden);
    }
}
