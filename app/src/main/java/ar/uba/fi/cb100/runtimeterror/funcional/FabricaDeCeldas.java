package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Agua;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Costos;
import ar.uba.fi.cb100.runtimeterror.datos.Lava;
import ar.uba.fi.cb100.runtimeterror.datos.Pared;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Salida;

/**
 * Convierte los símbolos de los planos generados en celdas del modelo.
 */
public class FabricaDeCeldas {
    private final Costos costos;

    /**
     * Crea una fábrica con los costos de la configuración de la partida.
     *
     * @param costos costos configurados para los terrenos
     * @throws IllegalArgumentException si {@code costos} es {@code null}
     */
    public FabricaDeCeldas(Costos costos) {
        ValidacionesUtiles.validarDistintoDeNull(costos, "costos");
        this.costos = costos;
    }

    /**
     * Crea la celda representada por un símbolo del generador.
     *
     * @param simbolo símbolo del plano generado
     * @return celda que corresponde al símbolo
     * @throws IllegalArgumentException si el símbolo no está reconocido
     */
    public CeldaDeMazmorra crear(char simbolo) {
        return switch (simbolo) {
            case '#' -> new Pared(costos.piso());
            case '.', 'E', 'C', 'M' -> new Piso(costos.piso());
            case '~' -> new Agua(costos.agua());
            case '^' -> new Lava(costos.lava());
            case 'S' -> new Salida(costos.piso());
            default -> throw new IllegalArgumentException(
                    "Símbolo de celda no reconocido: '" + simbolo + "'");
        };
    }
}
