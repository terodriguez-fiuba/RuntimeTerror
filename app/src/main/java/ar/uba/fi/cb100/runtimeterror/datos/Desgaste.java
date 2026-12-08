package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

/**
 * Cada cuántos movimientos el héroe pierde 1 de energía por cansancio.
 *
 * <p>Lo acordó el grupo con el profe: caminar por el piso no cuesta energía, y
 * en cambio cansa según la dificultad (Fácil nunca, Medio cada 10 movimientos,
 * Difícil cada 5). El agua y la lava siguen costando lo suyo. Esperar no es un
 * movimiento, así que no cansa.</p>
 *
 * @param movimientosPorEnergia cada cuántos movimientos se pierde 1; 0 es que nunca
 */
public record Desgaste(int movimientosPorEnergia) {

    /** Lo que se pierde cada vez que toca. */
    public static final int ENERGIA_POR_CANSANCIO = 1;

    /** Para Fácil y para los tests que no lo usan. */
    public static final Desgaste NINGUNO = new Desgaste(0);

    /**
     * @throws IllegalArgumentException si es negativo
     */
    public Desgaste {
        ValidacionesUtiles.validarFalso(movimientosPorEnergia < 0,
                "movimientosPorEnergia no puede ser negativo: " + movimientosPorEnergia);
    }

    /**
     * @param movimiento el número de movimiento que se acaba de hacer (desde 1)
     * @return true si en ese movimiento el héroe se cansa
     */
    public boolean cansaEn(int movimiento) {
        return movimientosPorEnergia > 0 && movimiento % movimientosPorEnergia == 0;
    }
}
