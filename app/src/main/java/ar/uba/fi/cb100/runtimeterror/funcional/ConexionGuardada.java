package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;

/**
 * Una escalera o un pasillo de la mazmorra, como datos simples.
 * Cada conexión sale de una sola celda (la de su origen), así que al cargar se usa para rearmar esa celda.
 *
 * @param origen  dónde está la escalera o el pasillo
 * @param destino a dónde lleva
 * @param costo   lo que cuesta pisar la celda del origen (depende del terreno que había debajo)
 */
record ConexionGuardada(Ubicacion origen, Ubicacion destino, int costo) {

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Copia la conexión y el costo de la celda donde empieza.
     * @param conexion la conexión a guardar
     * @param mazmorra la mazmorra, para buscar la celda del origen
     * @return la conexión como datos simples
     */
    static ConexionGuardada de(Conexion conexion, Mazmorra mazmorra) {
        Ubicacion origen = conexion.origen();
        int costo = mazmorra.planoDe(origen).celdaEn(origen.posicion()).costoBase();
        return new ConexionGuardada(origen, conexion.destino(), costo);
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Hace el camino inverso de de: vuelve a crear la conexión.
     * El costo no va en la Conexion, sino en la celda que se arma con ella.
     * @return la conexión, con el mismo origen y destino que la guardada
     */
    Conexion crearConexion() {
        return new Conexion(origen, destino);
    }
}
