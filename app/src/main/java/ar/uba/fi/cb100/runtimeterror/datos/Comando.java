package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;

/**
 * Lo que pidió el jugador en un turno, ya traducido de la tecla.
 *
 * <p>Conviene crearlo con los métodos de clase ({@link #mover}, {@link #usar},
 * {@link #esperar}, {@link #guardar}, {@link #salir}).</p>
 *
 * @param tipo      qué se pide
 * @param direccion hacia dónde moverse; solo en {@link TipoComando#MOVER}, si no es null
 * @param idObjeto  qué objeto de la mochila usar; solo en {@link TipoComando#USAR}, si no es null
 * @throws IllegalArgumentException si falta el tipo, o si la dirección o el objeto
 *                                  no corresponden al tipo
 */
public record Comando(TipoComando tipo, Direccion direccion, String idObjeto) {

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    public Comando {
        ValidacionesUtiles.validarDistintoDeNull(tipo, "tipo");
        ValidacionesUtiles.validarFalso(tipo.necesitaDireccion() != (direccion != null),
                "El comando " + tipo + " no admite esa dirección: " + direccion + ".");
        ValidacionesUtiles.validarFalso(tipo.necesitaObjeto() != (idObjeto != null),
                "El comando " + tipo + " no admite ese objeto: " + idObjeto + ".");
        ValidacionesUtiles.validarFalso(idObjeto != null && idObjeto.isBlank(),
                "El id del objeto no puede estar vacío.");
    }

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * @param direccion hacia dónde moverse
     * @return un comando para mover al héroe una celda
     */
    public static Comando mover(Direccion direccion) {
        return new Comando(TipoComando.MOVER, direccion, null);
    }

    /**
     * @param idObjeto id del objeto de la mochila
     * @return un comando para usar ese objeto
     */
    public static Comando usar(String idObjeto) {
        return new Comando(TipoComando.USAR, null, idObjeto);
    }

    /**
     * @return un comando para dejar pasar un paso sin moverse
     */
    public static Comando esperar() {
        return new Comando(TipoComando.ESPERAR, null, null);
    }

    /**
     * @return un comando para guardar la partida
     */
    public static Comando guardar() {
        return new Comando(TipoComando.GUARDAR, null, null);
    }

    /**
     * @return un comando para salir del juego
     */
    public static Comando salir() {
        return new Comando(TipoComando.SALIR, null, null);
    }

    /**
     * @return un comando para el truco de la energía llena
     */
    public static Comando trucoDeEnergia() {
        return new Comando(TipoComando.TRUCO_ENERGIA, null, null);
    }

    /**
     * @return un comando para el truco que saca los monstruos del plano
     */
    public static Comando trucoDeMonstruos() {
        return new Comando(TipoComando.TRUCO_MONSTRUOS, null, null);
    }

    /**
     * @return un comando para el truco que vuelve piso el agua del plano
     */
    public static Comando trucoDeAgua() {
        return new Comando(TipoComando.TRUCO_AGUA, null, null);
    }
}
