package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * Mantiene las entradas del ranking ordenadas por puntaje.
 */
public class Ranking {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    private static final int CANTIDAD_TOP = 10;

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final TreeSet<EntradaDeRanking> entradas;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Crea un ranking vacío.
     */
    public Ranking() {
        this.entradas = new TreeSet<>();
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Agrega una entrada al ranking.
     * @param entrada entrada que se agrega
     * @throws IllegalArgumentException si la entrada es nula
     */
    public void agregar(EntradaDeRanking entrada) {
        ValidacionesUtiles.validarDistintoDeNull(entrada, "entrada");
        entradas.add(entrada);
    }

//GETTERS -------------------------------------------------------------------------------------------------
    /**
     * Devuelve las diez entradas de mayor puntaje en orden.
     * @return hasta diez entradas ordenadas del ranking
     */
    public List<EntradaDeRanking> top10() {
        List<EntradaDeRanking> top10 = new ArrayList<>();
        for (EntradaDeRanking entrada : entradas) {
            top10.add(entrada);
            if (top10.size() == CANTIDAD_TOP) {
                break;
            }
        }

        return top10;
    }

    /**
     * Devuelve todas las entradas del ranking para persistirlas.
     * @return entradas del ranking
     */
    public List<EntradaDeRanking> todas() {
        List<EntradaDeRanking> todas = new ArrayList<>();
        for (EntradaDeRanking entrada : entradas) {
            todas.add(entrada);
        }
        
        return todas;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    /** Dos rankings son iguales si tienen las mismas entradas. */
    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (objeto == null || getClass() != objeto.getClass()) {
            return false;
        }
        return entradas.equals(((Ranking) objeto).entradas);
    }

    @Override
    public int hashCode() {
        return entradas.hashCode();
    }

    @Override
    public String toString() {
        return "Ranking" + todas();
    }
}
