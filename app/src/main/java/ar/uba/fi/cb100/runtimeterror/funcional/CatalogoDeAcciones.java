package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.ProgramableEnLaMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarMonstruo;
import ar.uba.fi.cb100.runtimeterror.datos.DespertarTodos;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.QuitarEfecto;
import ar.uba.fi.cb100.runtimeterror.datos.Referencia;

import java.util.Map;

/**
 * Las acciones de la agenda que se pueden guardar, por su {@code tipo()}: para
 * cada una, cómo se vuelve a armar al cargar. Es como {@link CatalogoDeEfectos}:
 * el guardado no pregunta de qué clase es cada acción.
 *
 * <p>Si se agrega una acción nueva a la agenda, se registra acá.</p>
 */
final class CatalogoDeAcciones {

    private static final Map<String, ArmadorDeAccion> ARMADORES = Map.of(
            QuitarEfecto.TIPO, QuitarEfecto::desde,
            DespertarMonstruo.TIPO, DespertarMonstruo::desde,
            DespertarTodos.TIPO, DespertarTodos::desde);

    private CatalogoDeAcciones() {
    }

    /**
     * @return la acción de ese tipo, apuntando a los objetos del héroe y la mazmorra cargados
     * @throws IllegalArgumentException si el tipo no está registrado
     */
    static ProgramableEnLaMazmorra armar(String tipo, Referencia referencia, Heroe heroe, Mazmorra mazmorra) {
        ValidacionesUtiles.validarDistintoDeNull(tipo, "tipo");
        ValidacionesUtiles.validarDistintoDeNull(referencia, "referencia");
        ArmadorDeAccion armador = ARMADORES.get(tipo);
        ValidacionesUtiles.validarFalso(armador == null, "No se sabe cargar la acción de la agenda " + tipo);
        return armador.armar(referencia, heroe, mazmorra);
    }
}
