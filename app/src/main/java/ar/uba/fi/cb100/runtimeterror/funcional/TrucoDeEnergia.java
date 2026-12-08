package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;

/**
 * Truco de Ctrl+E: la energía del héroe vuelve al máximo (la energía inicial).
 */
public class TrucoDeEnergia implements Truco {

    @Override
    public void activar(PartidaDeMazmorra partida) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        Heroe heroe = partida.heroe();
        heroe.recuperarEnergia(heroe.getEnergiaMaxima());   // recuperarEnergia ya no pasa del máximo
    }

    @Override
    public String descripcion() {
        return "energía al máximo";
    }
}
