package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;

/**
 * Esperar (tecla e): el héroe no hace nada, pero el paso pasa igual
 * (corre la agenda y se mueven los monstruos). No cuesta energía.
 */
public class ReglaDeEsperar implements ReglaDeComando {

    @Override
    public boolean esValida(Comando comando, PartidaDeMazmorra partida) {
        return true;   // siempre se puede esperar
    }

    @Override
    public String explicarPorQueNo(Comando comando, PartidaDeMazmorra partida) {
        return "";   // nunca es inválido
    }

    @Override
    public void aplicar(Comando comando, PartidaDeMazmorra partida) {
        // nada propio: lo común del paso lo hace el administrador
    }
}
