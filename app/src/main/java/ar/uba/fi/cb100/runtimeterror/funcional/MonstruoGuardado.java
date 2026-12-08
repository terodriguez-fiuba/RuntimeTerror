package ar.uba.fi.cb100.runtimeterror.funcional;

import java.util.Map;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;

/**
 * Un monstruo de un plano, como datos simples. Va por su tipo() porque Monstruo es abstracta
 * y al cargar se vuelve a crear con el Catalogo de monstruos.
 *
 * <p>El sueño se guarda en dos partes: el natural (el Dormilón nace dormido) y las suspensiones
 * temporales (cada Somnífero suma una). Si se guardara solo estaDormido(), un monstruo dormido
 * por un Somnífero volvería dormido para siempre.</p>
 *
 * @param tipo                   tipo() del monstruo (el nombre con el que está en el Catalogo)
 * @param posicion               dónde está ahora
 * @param inicial                dónde nació; vuelve ahí cuando alcanza al héroe
 * @param dormidoNaturalmente    si está dormido por su estado natural, sin contar el Somnífero
 * @param suspensionesTemporales cuántos sueños temporales (Somnífero) tiene activos
 * @param estadoPropio           lo que guarda cada tipo de monstruo además de lo común (el Dormilón,
 *                               si espera al héroe); vacío en los demás. Puede venir null en una
 *                               partida guardada antes de que existiera.
 */
record MonstruoGuardado(String tipo, Posicion posicion, Posicion inicial, boolean dormidoNaturalmente,
                        int suspensionesTemporales, Map<String, String> estadoPropio) {

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Copia el monstruo junto con sus posiciones, que las sabe el plano.
     * @param monstruo el monstruo a guardar
     * @param plano    el plano donde está
     * @return el monstruo como datos simples
     */
    static MonstruoGuardado de(Monstruo monstruo, Plano plano) {
        return new MonstruoGuardado(
                monstruo.tipo(),
                plano.monstruos().posicionDe(monstruo),
                plano.monstruos().posicionInicialDe(monstruo),
                monstruo.estaDormidoNaturalmente(),
                monstruo.cantidadSuspensionesTemporales(),
                monstruo.estadoPropio());
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Hace el camino inverso de de: crea un monstruo nuevo del mismo tipo y lo pone en el plano.
     * Primero lo agrega en su posición inicial (así el plano recuerda a dónde vuelve) y
     * después lo mueve a donde estaba al guardar.
     * @param plano     el plano donde va el monstruo
     * @param monstruos el Catalogo de monstruos, armado con el Random de la partida
     * @return el monstruo ya puesto en el plano
     */
    Monstruo agregarA(Plano plano, Catalogo<Monstruo> monstruos) {
        Monstruo monstruo = monstruos.crear(tipo);
        plano.monstruos().agregar(monstruo, inicial);
        plano.monstruos().mover(monstruo, posicion);
        // Se pisa lo que trae el monstruo recién creado (el Dormilón nace dormido y esperando).
        monstruo.restaurarEstadoDeSueno(dormidoNaturalmente, suspensionesTemporales);
        // Sin preguntar el tipo: cada monstruo sabe qué hacer con lo suyo (la mayoría, nada).
        monstruo.restaurarEstadoPropio(estadoPropio == null ? Map.of() : estadoPropio);
        return monstruo;
    }
}
