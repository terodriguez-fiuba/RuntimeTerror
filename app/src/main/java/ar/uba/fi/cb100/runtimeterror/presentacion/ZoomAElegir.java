package ar.uba.fi.cb100.runtimeterror.presentacion;

/**
 * Fácil: arranca viendo todo el plano y la Z prende o apaga el zoom, sin límite.
 */
class ZoomAElegir implements ModoDeZoom {

    private boolean conZoom;

    @Override
    public boolean conZoom(int paso) {
        return conZoom;
    }

    @Override
    public String apretarZ(int paso) {
        conZoom = !conZoom;
        return "";
    }

    @Override
    public String recordatorio(int paso) {
        return "";
    }
}
