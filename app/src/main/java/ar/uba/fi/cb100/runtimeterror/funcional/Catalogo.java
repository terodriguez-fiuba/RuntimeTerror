package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Asocia nombres de tipos con fábricas para crear objetos por nombre o al azar.
 * Se usa un catálogo para los contenidos y otro para los monstruos, sin que
 * esta clase necesite conocer sus implementaciones concretas.
 *
 * @param <T> tipo de objeto producido por las fábricas registradas
 */
public class Catalogo<T> {
    private final Map<String, Fabrica<T>> fabricas;
    private final List<String> nombres;

    /**
     * Crea un catálogo vacío.
     */
    public Catalogo() {
        fabricas = new HashMap<>();
        nombres = new ArrayList<>();
    }

    /**
     * Registra una fábrica sin ejecutarla. Los nombres se conservan en orden
     * de registro para que los sorteos puedan reproducirse con la misma semilla.
     * Se distinguen mayúsculas y minúsculas.
     *
     * @param nombre identificador del tipo
     * @param fabrica fábrica que produce ese tipo
     * @throws IllegalArgumentException si el nombre es nulo, está en blanco
     *         o ya está registrado, o si la fábrica es nula
     */
    public void registrar(String nombre, Fabrica<T> fabrica) {
        validarNombre(nombre);
        ValidacionesUtiles.validarDistintoDeNull(fabrica, "fabrica");
        ValidacionesUtiles.validarFalso(fabricas.containsKey(nombre),
                "El tipo ya está registrado: " + nombre);

        fabricas.put(nombre, fabrica);
        nombres.add(nombre);
    }

    /**
     * Invoca la fábrica del nombre solicitado. Cada llamada vuelve a ejecutar
     * la fábrica; el catálogo no guarda ni reutiliza los objetos producidos.
     *
     * @param nombre identificador exacto de un tipo registrado
     * @return objeto producido por su fábrica
     * @throws IllegalArgumentException si el nombre es nulo, está en blanco
     *         o no está registrado
     * @throws IllegalStateException si la fábrica devuelve {@code null}
     */
    public T crear(String nombre) {
        validarNombre(nombre);
        Fabrica<T> fabrica = fabricas.get(nombre);
        ValidacionesUtiles.validarFalso(fabrica == null,
                "El tipo no está registrado: " + nombre);

        T objeto = fabrica.crear();
        ValidacionesUtiles.validarEstadoFalso(objeto == null,
                "La fábrica devolvió null para el tipo: " + nombre);
        return objeto;
    }

    /**
     * Elige con igual probabilidad uno de los nombres registrados y crea su
     * objeto. Usa el generador recibido sin reiniciarlo y no consume el registro.
     *
     * @param random generador aleatorio de la partida
     * @return objeto producido por la fábrica sorteada
     * @throws IllegalArgumentException si el generador es nulo
     * @throws IllegalStateException si el catálogo está vacío o la fábrica
     *         sorteada devuelve {@code null}
     */
    public T sortear(Random random) {
        ValidacionesUtiles.validarDistintoDeNull(random, "random");
        ValidacionesUtiles.validarEstadoFalso(nombres.isEmpty(),
                "No se puede sortear un catálogo vacío");

        int indice = random.nextInt(nombres.size());
        return crear(nombres.get(indice));
    }

    private static void validarNombre(String nombre) {
        ValidacionesUtiles.validarDistintoDeNull(nombre, "nombre");
        ValidacionesUtiles.validarFalso(nombre.isBlank(),
                "El nombre del tipo no puede estar en blanco");
    }
}
