package ar.uba.fi.cb100.runtimeterror.presentacion;

import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * El {@link MenuDeInicio} por consola: para cuando no hay pantalla.
 *
 * <p>Lee la entrada de a un byte (ver {@link #leerLinea}) para no quedarse con
 * las teclas que después lee la vista sobre el mismo System.in.</p>
 *
 * <p>Se puede contestar la dificultad con el número o con el nombre. Con Enter
 * (o si la entrada se terminó) queda la de por defecto; si la respuesta no es
 * ninguna opción, se vuelve a preguntar.</p>
 */
public class MenuPorConsola implements MenuDeInicio {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final InputStream entrada;
    private final PrintStream salida;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @param entrada de dónde se leen las respuestas (System.in)
     * @param salida  dónde se escriben las preguntas (System.out)
     */
    public MenuPorConsola(InputStream entrada, PrintStream salida) {
        this.entrada = entrada;
        this.salida = salida;
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Muestra el ranking y hace las preguntas de a una: retomar (solo si hay
     * partida guardada), dificultad y nombre.
     */
    @Override
    public Eleccion elegir(Configuracion configuracion, boolean hayPartidaGuardada,
                           List<EntradaDeRanking> ranking) throws IOException {
        mostrarRanking(ranking);
        if (hayPartidaGuardada && quiereRetomar()) {
            return Eleccion.retomarLaGuardada();
        }
        if (quiereLaCarrera()) {
            return Eleccion.carrera(pedirNombre(NOMBRE_POR_DEFECTO));
        }
        Dificultad dificultad = elegirDificultad(configuracion, DIFICULTAD_POR_DEFECTO);
        return Eleccion.nueva(dificultad, pedirNombre(NOMBRE_POR_DEFECTO));
    }

    /**
     * @return true si se contesta que sí al modo carrera
     */
    public boolean quiereLaCarrera() throws IOException {
        preguntar("¿Querés jugar el modo carrera (" + Carrera.NIVELES_DE_LA_CARRERA.size()
                + " niveles seguidos)? (s/n): ");
        return esRespuestaAfirmativa(leerLinea(entrada));
    }

    /**
     * @return true si se contesta que sí
     */
    public boolean quiereRetomar() throws IOException {
        preguntar("Hay una partida guardada. ¿Querés retomarla? (s/n): ");
        return esRespuestaAfirmativa(leerLinea(entrada));
    }

    /**
     * Se puede contestar con el número o con el nombre.
     */
    public Dificultad elegirDificultad(Configuracion configuracion, Dificultad porDefecto) throws IOException {
        Dificultad[] opciones = Dificultad.values();
        salida.println("Elegí la dificultad:");
        for (int i = 0; i < opciones.length; i++) {
            salida.println("  " + (i + 1) + ") " + MenuDeInicio.descripcion(opciones[i], configuracion));
        }
        Dificultad elegida = null;
        while (elegida == null) {
            preguntar("Opción [" + (porDefecto.ordinal() + 1) + "]: ");
            String respuesta = leerLinea(entrada);
            elegida = respuesta.isEmpty() ? porDefecto : opcionDe(respuesta, opciones);
            if (elegida == null) {
                salida.println("\"" + respuesta + "\" no es una opción. Escribí un número del 1 al " + opciones.length + ".");
            }
        }
        return elegida;
    }

    /**
     * @return el nombre escrito, o el de por defecto si la línea está vacía
     */
    public String pedirNombre(String porDefecto) throws IOException {
        preguntar("Nombre del héroe [" + porDefecto + "]: ");
        String nombre = leerLinea(entrada);
        return nombre.isEmpty() ? porDefecto : nombre;
    }

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Lee una línea de a un byte, hasta el Enter, sin leer nada de más.
     *
     * <p>No usa Scanner a propósito: TecladoPorConsola después lee las teclas con su
     * propio Scanner sobre el mismo System.in, y un Scanner acá se llevaría a su
     * buffer comandos que todavía no le tocaban.</p>
     *
     * @return la línea sin el salto de línea, o "" si la entrada se terminó
     */
    static String leerLinea(InputStream entrada) throws IOException {
        ByteArrayOutputStream linea = new ByteArrayOutputStream();
        int leido = entrada.read();
        while (leido != -1 && leido != '\n') {
            linea.write(leido);
            leido = entrada.read();
        }
        return linea.toString(StandardCharsets.UTF_8).strip();
    }

    /**
     * @return true si la respuesta es "s", "si" o "sí" (sin importar mayúsculas);
     *         cualquier otra cosa, incluida la línea vacía, es que no
     */
    static boolean esRespuestaAfirmativa(String respuesta) {
        String normalizada = respuesta.strip().toLowerCase();
        return normalizada.equals("s") || normalizada.equals("si") || normalizada.equals("sí");
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    private void mostrarRanking(List<EntradaDeRanking> ranking) {
        if (ranking.isEmpty()) {
            return;
        }
        salida.println("Ranking:");
        for (int i = 0; i < ranking.size(); i++) {
            EntradaDeRanking entrada = ranking.get(i);
            salida.println("  " + (i + 1) + ". " + entrada.nombreParaMostrar() + " " + entrada.puntaje()
                    + " (" + entrada.dificultad() + ", " + entrada.fecha() + ")");
        }
    }

    private void preguntar(String pregunta) {
        salida.print(pregunta);
        salida.flush();
    }

    /**
     * @return la opción con ese número (desde 1) o ese nombre, o null si no hay ninguna
     */
    private static Dificultad opcionDe(String respuesta, Dificultad[] opciones) {
        for (int i = 0; i < opciones.length; i++) {
            if (respuesta.equals(String.valueOf(i + 1)) || respuesta.equalsIgnoreCase(opciones[i].name())) {
                return opciones[i];
            }
        }
        return null;
    }
}
