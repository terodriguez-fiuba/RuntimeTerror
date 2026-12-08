package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.datos.ProgramableEnLaMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Referencia;

/**
 * Sabe volver a armar un tipo de acción de la agenda al cargar una partida:
 * con su {@link Referencia} encuentra el objeto nuevo (efecto, monstruo o
 * plano) que está en el mismo lugar.
 */
@FunctionalInterface
interface ArmadorDeAccion {

    ProgramableEnLaMazmorra armar(Referencia referencia, Heroe heroe, Mazmorra mazmorra);
}
