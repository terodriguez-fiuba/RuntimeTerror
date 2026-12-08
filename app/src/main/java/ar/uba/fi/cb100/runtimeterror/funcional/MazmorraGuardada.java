package ar.uba.fi.cb100.runtimeterror.funcional;

import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;

/**
 * La mazmorra entera, como datos simples: sus planos, sus escaleras y pasillos, y la salida.
 *
 * @param tableros   cuántos tableros tiene la mazmorra
 * @param pisos      cuántos pisos tiene cada tablero
 * @param salida     dónde está la salida de la mazmorra
 * @param planos     todos los planos, en orden de tablero y luego de piso
 * @param conexiones las escaleras y los pasillos
 */
record MazmorraGuardada(int tableros, int pisos, Ubicacion salida, List<PlanoGuardado> planos,
                        List<ConexionGuardada> conexiones) {

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Copia cada plano y cada conexión de la mazmorra.
     * @param mazmorra la mazmorra a guardar
     * @return la mazmorra como datos simples
     */
    static MazmorraGuardada de(Mazmorra mazmorra) {
        List<PlanoGuardado> planos = new ArrayList<>();
        for (Plano plano : mazmorra.todosLosPlanos()) {
            planos.add(PlanoGuardado.de(plano));
        }

        List<ConexionGuardada> conexiones = new ArrayList<>();
        for (Conexion conexion : mazmorra.getConexiones()) {
            conexiones.add(ConexionGuardada.de(conexion, mazmorra));
        }

        // Todos los tableros tienen la misma cantidad de pisos, así que alcanza con preguntar por el primero.
        return new MazmorraGuardada(mazmorra.getCantidadDeTableros(), mazmorra.getCantidadDePisos(0),
                mazmorra.getSalida(), planos, conexiones);
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Hace el camino inverso de de: arma cada plano, crea la mazmorra con ellos,
     * pone las escaleras y los pasillos (que necesitan los planos ya armados) y
     * recién al final los monstruos y las visitadas, que pueden estar sobre una
     * escalera o un pasillo.
     * @param fabrica    crea cada celda a partir de su símbolo
     * @param monstruos  el Catalogo de monstruos, armado con el Random de la partida
     * @param contenidos el Catalogo de contenidos de los cofres
     * @return la mazmorra armada
     */
    Mazmorra crearMazmorra(FabricaDeCeldas fabrica, Catalogo<Monstruo> monstruos, Catalogo<Aplicable> contenidos) {
        // Las dos matrices van en paralelo: en [tablero][piso] está el plano guardado y el armado.
        PlanoGuardado[][] guardados = new PlanoGuardado[tableros][pisos];
        Plano[][] armados = new Plano[tableros][pisos];
        for (PlanoGuardado plano : planos) {
            guardados[plano.tablero()][plano.piso()] = plano;
            armados[plano.tablero()][plano.piso()] = plano.crearPlano(fabrica, contenidos);
        }

        Mazmorra mazmorra = new Mazmorra(armados, salida);
        for (ConexionGuardada guardada : conexiones) {
            Conexion conexion = guardada.crearConexion();
            Ubicacion origen = guardada.origen();
            guardados[origen.tablero()][origen.piso()]
                    .ponerCeldaDeConexion(armados[origen.tablero()][origen.piso()], guardada, conexion);
            mazmorra.agregarConexion(conexion);
        }

        for (PlanoGuardado plano : planos) {
            plano.ponerMonstruosYVisitadas(armados[plano.tablero()][plano.piso()], monstruos);
        }
        return mazmorra;
    }
}
