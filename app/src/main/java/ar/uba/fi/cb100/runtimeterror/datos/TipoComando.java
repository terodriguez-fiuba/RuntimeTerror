package ar.uba.fi.cb100.runtimeterror.datos;

/**
 * Lo que puede pedir el jugador en un turno.
 *
 * <p>Cada tipo sabe qué datos necesita el {@link Comando}: así el comando se
 * valida sin preguntar con un {@code if} o un {@code switch} qué tipo es.</p>
 */
public enum TipoComando {
//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    MOVER(true, false),
    USAR(false, true),
    ESPERAR(false, false),
    GUARDAR(false, false),
    SALIR(false, false),
    /** Truco (Ctrl+E): la energía vuelve al máximo. No es un paso. */
    TRUCO_ENERGIA(false, false),
    /** Truco (Ctrl+M): no quedan monstruos en el plano actual. No es un paso. */
    TRUCO_MONSTRUOS(false, false),
    /** Truco (Ctrl+F): el agua del plano actual se vuelve piso. No es un paso. */
    TRUCO_AGUA(false, false);

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final boolean necesitaDireccion;
    private final boolean necesitaObjeto;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    TipoComando(boolean necesitaDireccion, boolean necesitaObjeto) {
        this.necesitaDireccion = necesitaDireccion;
        this.necesitaObjeto = necesitaObjeto;
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------
    /**
     * @return true si el comando de este tipo lleva una dirección
     */
    public boolean necesitaDireccion() {
        return necesitaDireccion;
    }

    /**
     * @return true si el comando de este tipo lleva el id de un objeto de la mochila
     */
    public boolean necesitaObjeto() {
        return necesitaObjeto;
    }
}
