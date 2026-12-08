package ar.uba.fi.cb100.runtimeterror.presentacion;

/**
 * Medio y Difícil: se juega con zoom. La Z deja ver todo el plano durante
 * {@link #PASOS_SIN_ZOOM} pasos, y eso se puede hacer {@link #VECES_POR_NIVEL}
 * veces por nivel.
 *
 * <ul>
 *   <li>Apretar la Z mientras se ve todo vuelve el zoom enseguida (no devuelve la vez usada).</li>
 *   <li>Los pasos son los del juego: esperar también cuenta; los trucos no.</li>
 * </ul>
 */
class ZoomObligatorio implements ModoDeZoom {

    /** Cuántos pasos dura cada vista completa. */
    static final int PASOS_SIN_ZOOM = 20;
    /** Cuántas veces por nivel se puede pedir. */
    static final int VECES_POR_NIVEL = 3;

    /** Hasta qué paso (sin incluirlo) se ve todo el plano. */
    private int sinZoomHasta;
    private int vecesUsadas;

    @Override
    public boolean conZoom(int paso) {
        return paso >= sinZoomHasta;
    }

    @Override
    public String apretarZ(int paso) {
        if (!conZoom(paso)) {
            sinZoomHasta = paso;   // ya lo vio: vuelve el zoom
            return "Volvió el zoom.";
        }
        if (vecesUsadas == VECES_POR_NIVEL) {
            return "Ya usaste las " + VECES_POR_NIVEL + " vistas completas de este nivel.";
        }
        vecesUsadas++;
        sinZoomHasta = paso + PASOS_SIN_ZOOM;
        return "Vista completa por " + PASOS_SIN_ZOOM + " pasos (te quedan "
                + (VECES_POR_NIVEL - vecesUsadas) + " en este nivel).";
    }

    @Override
    public String recordatorio(int paso) {
        return conZoom(paso) ? "" : "Vista completa: quedan " + (sinZoomHasta - paso) + " pasos.";
    }
}
