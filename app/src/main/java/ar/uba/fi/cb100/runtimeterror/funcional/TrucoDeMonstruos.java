package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.MonstruosDelPlano;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;

/**
 * Truco de Ctrl+M: saca para siempre los monstruos del plano donde está el héroe.
 * Los de los otros planos siguen ahí.
 */
public class TrucoDeMonstruos implements Truco {

    @Override
    public void activar(PartidaDeMazmorra partida) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        MonstruosDelPlano monstruos = partida.planoActual().monstruos();
        for (Monstruo monstruo : monstruos.todos()) {   // todos() es una copia: se puede quitar mientras se recorre
            monstruos.quitar(monstruo);
        }
    }

    @Override
    public String descripcion() {
        return "no quedan monstruos en este plano";
    }
}
