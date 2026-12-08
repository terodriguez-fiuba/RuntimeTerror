package ar.uba.fi.cb100.runtimeterror.datos.contenidos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Los números que necesitan las fábricas de contenidos. Los proporciona quien
 * arma la partida: acá no se eligen valores por defecto para el grupo.
 * Los zapatos no necesitan una duración configurable: duran 20 pasos.
 *
 * @param costoPiso costo que usan los zapatos al caminar por agua (admite 0)
 * @param energiaRecuperada energía que devuelve cada cofre de Energía
 * @param danioTrampa energía que quita cada cofre de Trampa
 * @param pasosEscalador duración de cada uso del Escalador
 * @param pasosSomnifero duración de cada dosis de Somnífero
 */
public record ParametrosDeContenidos(int costoPiso, int energiaRecuperada, int danioTrampa,
                                    int pasosEscalador, int pasosSomnifero) {
    /**
     * Pre: costoPiso es mayor o igual a 0; las cantidades y duraciones son mayores que 0.
     * Post: guarda los valores para crear contenidos nuevos con la misma configuración.
     */
    public ParametrosDeContenidos {
        ValidacionesUtiles.validarFalso(costoPiso < 0, "El costo del piso no puede ser negativo");
        ValidacionesUtiles.esMayorQueCero(energiaRecuperada, "energiaRecuperada");
        ValidacionesUtiles.esMayorQueCero(danioTrampa, "danioTrampa");
        ValidacionesUtiles.esMayorQueCero(pasosEscalador, "pasosEscalador");
        ValidacionesUtiles.esMayorQueCero(pasosSomnifero, "pasosSomnifero");
    }
}
