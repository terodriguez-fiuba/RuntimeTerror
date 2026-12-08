package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Usable;

/**
 * Usar un objeto de la mochila (tecla u). Cuenta como paso (regla 2).
 */
public class ReglaDeUsar implements ReglaDeComando {

    @Override
    public boolean esValida(Comando comando, PartidaDeMazmorra partida) {
        return partida.mochila().tiene(comando.idObjeto());
    }

    @Override
    public String explicarPorQueNo(Comando comando, PartidaDeMazmorra partida) {
        return "No tenés " + comando.idObjeto() + " en la mochila.";
    }

    /**
     * Saca el objeto de la mochila y lo usa: cada objeto sabe qué hace.
     */
    @Override
    public void aplicar(Comando comando, PartidaDeMazmorra partida) {
        Usable objeto = partida.mochila().sacar(comando.idObjeto());
        partida.bitacora().anotar("Usaste: " + NombresLegibles.de(objeto.id()) + ".");
        objeto.usar(partida);
    }
}
