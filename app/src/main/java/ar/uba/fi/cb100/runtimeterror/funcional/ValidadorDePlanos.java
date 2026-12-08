package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDeGeneracion;
import ar.uba.fi.cb100.runtimeterror.datos.ResultadoDeValidacion;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * Valida las once reglas del Anexo B sobre un plano generado.
 */
public class ValidadorDePlanos {
    private static final Set<Character> SIMBOLOS = Set.of(
            '#', '.', '~', '^', 'C', 'M', 'E', 'S');
    private static final int[][] DIRECCIONES = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    /**
     * Comprueba todas las reglas aplicables y devuelve cada incumplimiento.
     *
     * <p>Precondición: {@code parametros} no es {@code null}.</p>
     * <p>Postcondición: el resultado es válido solamente si no se detectó
     * ninguna regla incumplida.</p>
     *
     * @param filas representación del plano, una cadena por fila
     * @param parametros parámetros con los que se solicitó el plano
     * @return resultado con las reglas incumplidas
     * @throws IllegalArgumentException si {@code parametros} es {@code null}
     */
    public ResultadoDeValidacion validar(
            String[] filas,
            ParametrosDeGeneracion parametros) {
        ValidacionesUtiles.validarDistintoDeNull(parametros, "parametros");
        List<String> errores = new ArrayList<>();

        validarDimensiones(filas, parametros, errores);
        validarSimbolos(filas, errores);
        validarBorde(filas, parametros, errores);
        validarEntradaYSalida(filas, parametros, errores);
        validarConectividad(filas, parametros, errores);
        validarBifurcaciones(filas, parametros, errores);
        validarProporcionTransitable(filas, parametros, errores);
        validarCantidades(filas, parametros, errores);
        validarSalidaMasLejana(filas, parametros, errores);
        validarAguaYLava(filas, parametros, errores);
        validarMonstruosLejosDeEntrada(filas, parametros, errores);

        return errores.isEmpty()
                ? ResultadoDeValidacion.valido()
                : ResultadoDeValidacion.invalido(errores);
    }

    private void validarDimensiones(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (!tieneFormaEsperada(filas, parametros)) {
            errores.add("R1: dimensiones distintas de las solicitadas o menores a 5");
        }
    }

    private void validarSimbolos(String[] filas, List<String> errores) {
        if (filas == null) {
            errores.add("R2: el plano es nulo");
            return;
        }
        for (String fila : filas) {
            if (fila == null) {
                errores.add("R2: una fila es nula");
                return;
            }
            for (int columna = 0; columna < fila.length(); columna++) {
                if (!SIMBOLOS.contains(fila.charAt(columna))) {
                    errores.add("R2: el plano contiene símbolos no permitidos");
                    return;
                }
            }
        }
    }

    private void validarBorde(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (!tieneFormaEsperada(filas, parametros)) {
            errores.add("R3: no se puede comprobar el borde del plano");
            return;
        }
        int ultimaFila = filas.length - 1;
        int ultimaColumna = parametros.columnas() - 1;
        for (int columna = 0; columna <= ultimaColumna; columna++) {
            if (filas[0].charAt(columna) != '#'
                    || filas[ultimaFila].charAt(columna) != '#') {
                errores.add("R3: el borde exterior debe estar formado por paredes");
                return;
            }
        }
        for (String fila : filas) {
            if (fila.charAt(0) != '#' || fila.charAt(ultimaColumna) != '#') {
                errores.add("R3: el borde exterior debe estar formado por paredes");
                return;
            }
        }
    }

    private void validarEntradaYSalida(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        int entradas = contar(filas, 'E');
        int salidas = contar(filas, 'S');
        int salidasEsperadas = parametros.conSalida() ? 1 : 0;
        if (entradas != 1 || salidas != salidasEsperadas) {
            errores.add("R4: debe haber una entrada y la cantidad de salidas solicitada");
        }
    }

    private void validarConectividad(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (!tieneFormaEsperada(filas, parametros)) {
            errores.add("R5: no se puede comprobar la conectividad");
            return;
        }
        int[] entrada = buscar(filas, 'E');
        int transitables = contarTransitables(filas);
        if (entrada == null
                || recorrer(filas, entrada).alcanzadas() != transitables) {
            errores.add("R5: no todas las celdas transitables están conectadas");
        }
    }

    private void validarBifurcaciones(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (!tieneFormaEsperada(filas, parametros)) {
            errores.add("R6: no se pueden comprobar las bifurcaciones");
            return;
        }
        int transitables = 0;
        int bifurcaciones = 0;
        for (int fila = 0; fila < filas.length; fila++) {
            for (int columna = 0; columna < filas[fila].length(); columna++) {
                if (esTransitable(filas[fila].charAt(columna))) {
                    transitables++;
                    if (vecinosTransitables(filas, fila, columna) >= 3) {
                        bifurcaciones++;
                    }
                }
            }
        }
        if (transitables == 0 || bifurcaciones * 100 < transitables * 10) {
            errores.add("R6: menos del 10 % de las transitables son bifurcaciones");
        }
    }

    private void validarProporcionTransitable(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (!tieneFormaEsperada(filas, parametros)) {
            errores.add("R7: no se puede comprobar la proporción transitable");
            return;
        }
        int total = parametros.filas() * parametros.columnas();
        int transitables = contarTransitables(filas);
        if (transitables * 100 < total * 30
                || transitables * 100 > total * 60) {
            errores.add("R7: las transitables deben ocupar entre 30 % y 60 %");
        }
    }

    private void validarCantidades(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (contar(filas, 'C') != parametros.cofres()
                || contar(filas, 'M') != parametros.monstruos()) {
            errores.add("R8: las cantidades de cofres o monstruos no coinciden");
        }
    }

    private void validarSalidaMasLejana(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (!parametros.conSalida()) {
            return;
        }
        if (!tieneFormaEsperada(filas, parametros)) {
            errores.add("R9: no se puede comprobar la distancia de la salida");
            return;
        }
        int[] entrada = buscar(filas, 'E');
        int[] salida = buscar(filas, 'S');
        if (entrada == null || salida == null) {
            errores.add("R9: faltan la entrada o la salida");
            return;
        }
        Recorrido recorrido = recorrer(filas, entrada);
        Integer distanciaSalida = recorrido.distancias()[salida[0]][salida[1]];
        if (distanciaSalida == null || distanciaSalida != recorrido.maximaDistancia()) {
            errores.add("R9: la salida no está entre las celdas más lejanas");
        }
    }

    private void validarAguaYLava(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (!tieneFormaEsperada(filas, parametros)) {
            errores.add("R10: no se puede comprobar el agua y la lava");
            return;
        }
        int transitables = contarTransitables(filas);
        int peligrosas = contar(filas, '~') + contar(filas, '^');
        if (transitables == 0 || peligrosas * 100 > transitables * 25) {
            errores.add("R10: agua y lava superan el 25 % de las transitables");
        }
    }

    private void validarMonstruosLejosDeEntrada(String[] filas,
            ParametrosDeGeneracion parametros, List<String> errores) {
        if (!tieneFormaEsperada(filas, parametros)) {
            errores.add("R11: no se puede comprobar la distancia de monstruos");
            return;
        }
        int[] entrada = buscar(filas, 'E');
        if (entrada == null) {
            errores.add("R11: falta la entrada");
            return;
        }
        for (int fila = 0; fila < filas.length; fila++) {
            for (int columna = 0; columna < filas[fila].length(); columna++) {
                if (filas[fila].charAt(columna) == 'M'
                        && Math.abs(fila - entrada[0])
                        + Math.abs(columna - entrada[1]) < 3) {
                    errores.add("R11: hay un monstruo a menos de tres celdas de la entrada");
                    return;
                }
            }
        }
    }

    private boolean tieneFormaEsperada(String[] filas,
            ParametrosDeGeneracion parametros) {
        if (filas == null || parametros.filas() < 5
                || parametros.columnas() < 5
                || filas.length != parametros.filas()) {
            return false;
        }
        for (String fila : filas) {
            if (fila == null || fila.length() != parametros.columnas()) {
                return false;
            }
        }
        return true;
    }

    private int contar(String[] filas, char simbolo) {
        if (filas == null) {
            return 0;
        }
        int cantidad = 0;
        for (String fila : filas) {
            if (fila == null) {
                continue;
            }
            for (int columna = 0; columna < fila.length(); columna++) {
                if (fila.charAt(columna) == simbolo) {
                    cantidad++;
                }
            }
        }
        return cantidad;
    }

    private int contarTransitables(String[] filas) {
        int cantidad = 0;
        for (String fila : filas) {
            for (int columna = 0; columna < fila.length(); columna++) {
                if (esTransitable(fila.charAt(columna))) {
                    cantidad++;
                }
            }
        }
        return cantidad;
    }

    private boolean esTransitable(char simbolo) {
        return simbolo != '#' && SIMBOLOS.contains(simbolo);
    }

    private int[] buscar(String[] filas, char simbolo) {
        if (filas == null) {
            return null;
        }
        for (int fila = 0; fila < filas.length; fila++) {
            if (filas[fila] == null) {
                continue;
            }
            int columna = filas[fila].indexOf(simbolo);
            if (columna >= 0) {
                return new int[]{fila, columna};
            }
        }
        return null;
    }

    private int vecinosTransitables(String[] filas, int fila, int columna) {
        int cantidad = 0;
        for (int[] direccion : DIRECCIONES) {
            int vecinaFila = fila + direccion[0];
            int vecinaColumna = columna + direccion[1];
            if (estaDentro(filas, vecinaFila, vecinaColumna)
                    && esTransitable(filas[vecinaFila].charAt(vecinaColumna))) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private Recorrido recorrer(String[] filas, int[] origen) {
        Integer[][] distancias = new Integer[filas.length][filas[0].length()];   // null: no se llegó
        Queue<int[]> pendientes = new ArrayDeque<>();
        pendientes.offer(origen);
        distancias[origen[0]][origen[1]] = 0;
        int alcanzadas = 0;
        int maxima = 0;

        while (!pendientes.isEmpty()) {
            int[] actual = pendientes.poll();
            alcanzadas++;
            int distancia = distancias[actual[0]][actual[1]];
            maxima = Math.max(maxima, distancia);
            for (int[] direccion : DIRECCIONES) {
                int fila = actual[0] + direccion[0];
                int columna = actual[1] + direccion[1];
                if (estaDentro(filas, fila, columna)
                        && distancias[fila][columna] == null
                        && esTransitable(filas[fila].charAt(columna))) {
                    distancias[fila][columna] = distancia + 1;
                    pendientes.offer(new int[]{fila, columna});
                }
            }
        }
        return new Recorrido(distancias, alcanzadas, maxima);
    }

    private boolean estaDentro(String[] filas, int fila, int columna) {
        return fila >= 0 && fila < filas.length
                && columna >= 0 && columna < filas[fila].length();
    }

    private record Recorrido(
            Integer[][] distancias,
            int alcanzadas,
            int maximaDistancia) {
    }
}
