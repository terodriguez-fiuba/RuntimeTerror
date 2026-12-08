package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;

/**
 * Truco de Ctrl+F: el agua del plano donde está el héroe se vuelve piso común.
 *
 * <p>No pregunta qué celda es: le pide a cada una su versión seca
 * ({@link CeldaDeMazmorra#secada()}). Solo el agua cambia; las demás devuelven
 * la misma celda y se dejan como están.</p>
 */
public class TrucoDeAgua implements Truco {

    @Override
    public void activar(PartidaDeMazmorra partida) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        Plano plano = partida.planoActual();
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                CeldaDeMazmorra celda = plano.celdaEn(posicion);
                CeldaDeMazmorra seca = celda.secada();
                if (seca != celda) {   // ¿es otro objeto? (no se pregunta el tipo)
                    plano.ponerCelda(posicion, seca);   // lo que había arriba pasa a la nueva
                }
            }
        }
    }

    @Override
    public String descripcion() {
        return "el agua de este plano ahora es piso";
    }
}
