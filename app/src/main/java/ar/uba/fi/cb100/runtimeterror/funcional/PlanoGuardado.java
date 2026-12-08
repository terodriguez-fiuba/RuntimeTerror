package ar.uba.fi.cb100.runtimeterror.funcional;

import java.util.ArrayList;
import java.util.List;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Cofre;
import ar.uba.fi.cb100.runtimeterror.datos.Conexion;
import ar.uba.fi.cb100.runtimeterror.datos.Aplicable;
import ar.uba.fi.cb100.runtimeterror.datos.Escalera;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.Pasillo;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;

/**
 * Un plano de la mazmorra, como datos simples.
 * El terreno va como una línea de texto por fila, con el simbolo() de cada celda.
 * Monstruos y cofres van aparte porque no son celdas: están encima del piso.
 *
 * @param tablero   número de tablero del plano
 * @param piso      número de piso del plano
 * @param entrada   la entrada del plano (en el terreno es un piso común)
 * @param terreno   una línea por fila, de arriba hacia abajo
 * @param visitadas posiciones que el héroe ya recorrió
 * @param monstruos los monstruos, en el mismo orden en que se mueven
 * @param cofres    los cofres que siguen cerrados
 */
record PlanoGuardado(int tablero, int piso, Posicion entrada, List<String> terreno,
                     List<Posicion> visitadas, List<MonstruoGuardado> monstruos,
                     List<CofreGuardado> cofres) {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    /**
     * Símbolo de la escalera en el terreno. Escalera lo tiene, pero privado.
     */
    private static final char SIMBOLO_ESCALERA = 'H';

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Copia el plano recorriendo cada posición una vez, fila por fila.
     * @param plano el plano a guardar
     * @return el plano como datos simples
     */
    static PlanoGuardado de(Plano plano) {
        List<String> terreno = new ArrayList<>();
        List<Posicion> visitadas = new ArrayList<>();
        List<CofreGuardado> cofres = new ArrayList<>();

        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            StringBuilder linea = new StringBuilder();
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                linea.append(plano.celdaEn(posicion).simbolo());
                if (plano.fueVisitada(posicion)) {
                    visitadas.add(posicion);
                }
                Cofre cofre = plano.cofres().en(posicion);
                if (cofre != null) {
                    cofres.add(CofreGuardado.de(posicion, cofre));
                }
            }
            terreno.add(linea.toString());
        }

        List<MonstruoGuardado> monstruos = new ArrayList<>();
        for (Monstruo monstruo : plano.monstruos().todos()) {
            monstruos.add(MonstruoGuardado.de(monstruo, plano));
        }

        return new PlanoGuardado(plano.getTablero(), plano.getPiso(), plano.getEntrada(),
                terreno, visitadas, monstruos, cofres);
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Hace el camino inverso de de: arma el plano con su terreno y sus cofres.
     * Las escaleras y los pasillos no los pone acá, porque necesitan su conexión:
     * los pone MazmorraGuardada después de armar todos los planos. Por eso los
     * monstruos y las visitadas tampoco van acá (ver ponerMonstruosYVisitadas).
     * @param fabrica    crea cada celda a partir de su símbolo
     * @param contenidos el Catalogo de contenidos de los cofres
     * @return el plano armado, todavía sin escaleras, pasillos, monstruos ni visitadas
     */
    Plano crearPlano(FabricaDeCeldas fabrica, Catalogo<Aplicable> contenidos) {
        Plano plano = new Plano(terreno.size(), terreno.get(0).length(), tablero, piso, entrada);

        for (int fila = 1; fila <= terreno.size(); fila++) {
            String linea = terreno.get(fila - 1);
            for (int columna = 1; columna <= linea.length(); columna++) {
                char simbolo = linea.charAt(columna - 1);
                if (!esCeldaDeConexion(simbolo)) {
                    plano.poner(new Posicion(fila, columna), fabrica.crear(simbolo));
                }
            }
        }

        for (CofreGuardado cofre : cofres) {
            plano.cofres().poner(cofre.posicion(), cofre.crearCofre(contenidos));
        }
        return plano;
    }

    /**
     * Pone los monstruos (en el mismo orden en que se mueven) y marca lo visitado.
     * Va después de poner las escaleras y los pasillos: un monstruo puede estar
     * parado en una escalera, y el héroe pudo haberla pisado, y el plano no deja
     * usar una celda que todavía no se armó.
     * @param plano     el plano armado con crearPlano, ya con sus escaleras y pasillos
     * @param monstruos el Catalogo de monstruos, armado con el Random de la partida
     */
    void ponerMonstruosYVisitadas(Plano plano, Catalogo<Monstruo> monstruos) {
        for (MonstruoGuardado monstruo : this.monstruos) {
            monstruo.agregarA(plano, monstruos);
        }
        for (Posicion posicion : visitadas) {
            plano.marcarVisitada(posicion);
        }
    }

    /**
     * Pone en el plano la escalera o el pasillo donde empieza una conexión.
     * Cuál se crea lo dice el símbolo guardado en el terreno: escalera, pasillo abierto o pasillo cerrado.
     * @param plano    el plano armado con crearPlano
     * @param guardada la conexión guardada, que trae el costo de la celda
     * @param conexion la conexión ya creada, la misma que se agrega a la mazmorra
     */
    void ponerCeldaDeConexion(Plano plano, ConexionGuardada guardada, Conexion conexion) {
        Posicion posicion = guardada.origen().posicion();
        CeldaDeMazmorra celda = crearCeldaDeConexion(simboloEn(posicion), guardada.costo(), conexion);
        plano.poner(posicion, celda);
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Devuelve el símbolo guardado en una posición del terreno.
     * @param posicion la posición, empezando en (1, 1)
     * @return el símbolo de esa celda
     */
    private char simboloEn(Posicion posicion) {
        return terreno.get(posicion.fila() - 1).charAt(posicion.columna() - 1);
    }

    /**
     * Dice si el símbolo es de una celda que necesita su conexión para crearse:
     * la escalera o el pasillo (abierto o cerrado). Esas no las crea FabricaDeCeldas.
     * @param simbolo el símbolo guardado en el terreno
     * @return true si es una escalera o un pasillo
     */
    private static boolean esCeldaDeConexion(char simbolo) {
        return (simbolo == SIMBOLO_ESCALERA || simbolo == Pasillo.SIMBOLO_ABIERTO || simbolo == Pasillo.SIMBOLO_CERRADO);
    }

    /**
     * Crea la escalera o el pasillo según el símbolo guardado.
     * El pasillo vuelve abierto o cerrado, como estaba al guardar, porque cada estado tiene su símbolo.
     * @param simbolo  el símbolo guardado en el terreno
     * @param costo    el costo de la celda
     * @param conexion a dónde lleva
     * @return la celda creada
     * @throws IllegalArgumentException si el símbolo no es de una escalera ni de un pasillo
     */
    private static CeldaDeMazmorra crearCeldaDeConexion(char simbolo, int costo, Conexion conexion) {
        ValidacionesUtiles.validarFalso(!esCeldaDeConexion(simbolo),
                "El símbolo " + simbolo + " no es una escalera ni un pasillo.");
        if (simbolo == SIMBOLO_ESCALERA) {
            return new Escalera(costo, conexion);
        }
        return new Pasillo(costo, conexion, simbolo == Pasillo.SIMBOLO_ABIERTO);
    }
}
