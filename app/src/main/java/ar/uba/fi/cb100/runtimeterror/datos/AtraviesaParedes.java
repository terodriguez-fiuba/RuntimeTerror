package ar.uba.fi.cb100.runtimeterror.datos;

/**
 * Permite atravesar paredes mientras está activo.
 * Cada activación tiene identidad propia; el contenido Escalador programa
 * su QuitarEfecto y el administrador resuelve la posición al vencer.
 */
public class AtraviesaParedes extends Efecto {

    @Override
    public boolean atraviesaParedes() {
        return true;
    }

    @Override
    public String tipo() {
        return "ESCALADOR";
    }
}
