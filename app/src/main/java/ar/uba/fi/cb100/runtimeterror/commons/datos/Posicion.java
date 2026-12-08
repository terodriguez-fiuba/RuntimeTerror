package ar.uba.fi.cb100.runtimeterror.commons.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Representa una celda dentro de un plano mediante su fila y columna.
 *
 * @param fila fila de la celda, desde 1
 * @param columna columna de la celda, desde 1
 * @throws IllegalArgumentException si alguna coordenada es menor que 1
 */
public record Posicion(int fila, int columna) {
    public Posicion {
        ValidacionesUtiles.validarFalso(fila < 1, "La fila debe ser mayor o igual a 1");
        ValidacionesUtiles.validarFalso(columna < 1, "La columna debe ser mayor o igual a 1");
    }

    /**
     * Obtiene la posición vecina en la dirección indicada.
     *
     * @param direccion dirección en la que se calcula la vecina
     * @return posición desplazada una celda en esa dirección
     * @throws IllegalArgumentException si {@code direccion} es {@code null}
     */
    public Posicion vecina(Direccion direccion) {
        ValidacionesUtiles.validarDistintoDeNull(direccion, "direccion");
        return direccion.aplicar(this);
    }

    /**
     * Calcula la distancia Manhattan entre esta posición y otra.
     *
     * @param otra posición con la que se calcula la distancia
     * @return suma de las diferencias absolutas entre filas y columnas
     * @throws IllegalArgumentException si {@code otra} es {@code null}
     * @throws ArithmeticException si la distancia no se puede representar como un {@code int}
     */
    public int distancia(Posicion otra) {
        ValidacionesUtiles.validarDistintoDeNull(otra, "otra");
        long diferenciaFilas = Math.abs((long) fila - otra.fila);
        long diferenciaColumnas = Math.abs((long) columna - otra.columna);
        return Math.toIntExact(diferenciaFilas + diferenciaColumnas);
    }
}
