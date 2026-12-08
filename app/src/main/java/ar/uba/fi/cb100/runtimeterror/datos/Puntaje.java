package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Resultado de una partida terminada.
 *
 * <p>El total es {@code cofres × 100 + energía × 2}. Los pasos se guardan para
 * mostrarlos al final, pero no restan.</p>
 *
 * @param cofresAbiertos  cofres que abrió el héroe
 * @param energiaRestante energía con la que terminó
 * @param pasos           pasos que dio (se muestran, no restan)
 * @throws IllegalArgumentException si algún valor es negativo
 */
public record Puntaje(int cofresAbiertos, int energiaRestante, int pasos) {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    public static final int PUNTOS_POR_COFRE = 100;
    public static final int PUNTOS_POR_ENERGIA = 2;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    public Puntaje {
        ValidacionesUtiles.validarFalso(cofresAbiertos < 0, "Los cofres abiertos no pueden ser negativos.");
        ValidacionesUtiles.validarFalso(energiaRestante < 0, "La energía restante no puede ser negativa.");
        ValidacionesUtiles.validarFalso(pasos < 0, "Los pasos no pueden ser negativos.");
    }

//GETTERS COMPLEJOS ---------------------------------------------------------------------------------------
    /**
     * Los pasos no restan (decisión del grupo, 26/11: el cansancio ya castiga caminar de más).
     * Se guardan igual, para mostrarlos al final.
     *
     * @return {@code cofres × 100 + energía × 2}
     */
    public int total() {
        return cofresAbiertos * PUNTOS_POR_COFRE + energiaRestante * PUNTOS_POR_ENERGIA;
    }

    /**
     * La suma de dos puntajes, cofre por cofre, energía por energía y paso por paso.
     * Como el total es una suma, el total de la suma es la suma de los totales: así
     * se acumulan los niveles de una carrera.
     *
     * @param otro el puntaje que se suma
     * @return un puntaje nuevo con todo sumado
     */
    public Puntaje sumar(Puntaje otro) {
        ValidacionesUtiles.validarDistintoDeNull(otro, "otro");
        return new Puntaje(cofresAbiertos + otro.cofresAbiertos, energiaRestante + otro.energiaRestante,
                pasos + otro.pasos);
    }
}
