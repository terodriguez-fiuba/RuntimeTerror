package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/**
 * Busca la celda más cercana que el héroe puede pisar.
 *
 * <p><b>Decisión del grupo:</b> si el héroe queda parado en una celda que ya
 * no puede pisar (por ejemplo, adentro de una pared cuando se le termina el
 * Escalador), avanza al piso más cercano. "Más cercano" es en cantidad de
 * celdas, sin importar si en el medio hay paredes: es un BFS que atraviesa
 * todo. Si hay varias a la misma distancia, gana la primera en el orden de
 * {@link Direccion} (arriba, abajo, izquierda, derecha), así la misma
 * partida siempre da lo mismo.</p>
 */
public class BuscadorDePiso {

    /**
     * @param plano el plano donde está el héroe
     * @param desde dónde está parado
     * @param heroe el héroe (con sus efectos de ahora)
     * @return {@code desde} si la puede pisar; si no, la celda pisable más cercana
     * @throws IllegalStateException si en todo el plano no hay ninguna celda que pueda pisar
     */
    public Posicion masCercano(Plano plano, Posicion desde, Heroe heroe) {
        ValidacionesUtiles.validarDistintoDeNull(plano, "plano");
        ValidacionesUtiles.validarDistintoDeNull(desde, "desde");
        ValidacionesUtiles.validarDistintoDeNull(heroe, "heroe");

        Queue<Posicion> pendientes = new ArrayDeque<>();
        Set<Posicion> vistas = new HashSet<>();
        pendientes.offer(desde);
        vistas.add(desde);
        while (!pendientes.isEmpty()) {
            Posicion actual = pendientes.poll();
            if (plano.celdaEn(actual).admite(heroe)) {
                return actual;
            }
            for (Direccion direccion : Direccion.values()) {
                Posicion vecina = vecinaDentro(plano, actual, direccion);
                if (vecina != null && vistas.add(vecina)) {
                    pendientes.offer(vecina);
                }
            }
        }
        throw new IllegalStateException("No hay ninguna celda que el héroe pueda pisar en el plano.");
    }

    /**
     * @return la vecina en esa dirección, o null si se sale del plano
     */
    static Posicion vecinaDentro(Plano plano, Posicion posicion, Direccion direccion) {
        int fila = posicion.fila() + direccion.getDeltaFila();
        int columna = posicion.columna() + direccion.getDeltaColumna();
        if (fila < 1 || columna < 1) {
            return null;   // Posicion no admite filas ni columnas menores que 1
        }
        Posicion vecina = new Posicion(fila, columna);
        return plano.estaDentro(vecina) ? vecina : null;
    }
}
