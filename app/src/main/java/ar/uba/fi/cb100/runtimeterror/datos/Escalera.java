package ar.uba.fi.cb100.runtimeterror.datos;

/**
 * Celda que conecta este plano con otro piso del mismo tablero.
 */
public class Escalera extends CeldaDeConexion {
    private static final char SIMBOLO = 'H';

    /**
     * Crea una escalera asociada a una conexión.
     *
     * @param costo costo de atravesar la escalera
     * @param conexion conexión con el piso de destino
     * @throws IllegalArgumentException si el costo es negativo
     * @throws NullPointerException si la conexión es {@code null}
     */
    public Escalera(int costo, Conexion conexion) {
        super(costo, conexion);
    }

    @Override
    public char simbolo() {
        return SIMBOLO;
    }
}
