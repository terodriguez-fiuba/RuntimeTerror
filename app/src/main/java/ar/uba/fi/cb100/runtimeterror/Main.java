package ar.uba.fi.cb100.runtimeterror;

import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;
import ar.uba.fi.cb100.runtimeterror.funcional.FabricaDePartidas;
import ar.uba.fi.cb100.runtimeterror.funcional.Juego;
import ar.uba.fi.cb100.runtimeterror.funcional.LectorDeConfiguracion;
import ar.uba.fi.cb100.runtimeterror.funcional.RepositorioDeRanking;
import ar.uba.fi.cb100.runtimeterror.presentacion.AlTerminar;
import ar.uba.fi.cb100.runtimeterror.presentacion.Eleccion;
import ar.uba.fi.cb100.runtimeterror.presentacion.Presentacion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Punto de entrada: {@code ./gradlew run}. Lee la configuración, muestra el menú
 * de inicio, arma la partida con la {@link FabricaDePartidas} y la juega. Al final
 * se puede volver al inicio o reintentar; si no, el programa termina.
 */
public class Main {

    private static final String CARPETA_DE_SALIDA = "salida";
    private static final String RUTA_DE_PARTIDA = CARPETA_DE_SALIDA + "/partida.json";
    private static final String RUTA_DE_RANKING = CARPETA_DE_SALIDA + "/ranking.json";

    public static void main(String[] args) throws IOException {
        Configuracion configuracion = new LectorDeConfiguracion().leer("configuracion.json");
        Files.createDirectories(Path.of(CARPETA_DE_SALIDA));
        FabricaDePartidas fabrica = new FabricaDePartidas(configuracion);
        RepositorioDeRanking ranking = new RepositorioDeRanking();
        Presentacion presentacion = Presentacion.elegir();

        Eleccion eleccion = elegir(presentacion, configuracion, ranking);
        while (eleccion != null) {
            Carrera carrera = fabrica.carrera(eleccion.retomar(), eleccion.carrera(), eleccion.dificultad(),
                    RUTA_DE_PARTIDA);
            PartidaDeMazmorra partida = fabrica.partida(eleccion.retomar(), RUTA_DE_PARTIDA,
                    carrera.dificultadActual(), eleccion.nombre());
            String nombre = partida.heroe().getNombre();

            Puntaje puntaje = new Juego(fabrica.administrador(partida), carrera, fabrica.proximosNiveles(nombre),
                    presentacion.vista(), fabrica.repositorioDePartidas(), RUTA_DE_PARTIDA,
                    ranking, RUTA_DE_RANKING).jugar();
            eleccion = despues(puntaje, Eleccion.reintento(carrera, nombre), presentacion, configuracion, ranking);
        }
    }

    /** El menú de inicio, con el ranking actualizado y si hay una partida para retomar. */
    private static Eleccion elegir(Presentacion presentacion, Configuracion configuracion,
                                   RepositorioDeRanking ranking) throws IOException {
        return presentacion.menu().elegir(configuracion,
                Files.exists(Path.of(RUTA_DE_PARTIDA)), ranking.cargar(RUTA_DE_RANKING).top10());
    }

    /**
     * Qué se juega después. Nada si se salió sin terminar (puntaje null) o se tocó
     * "Cerrar"; lo mismo otra vez si se tocó "Reintentar"; lo que se elija en el
     * inicio si se tocó "Volver al inicio".
     */
    private static Eleccion despues(Puntaje puntaje, Eleccion reintento, Presentacion presentacion,
                                    Configuracion configuracion, RepositorioDeRanking ranking) throws IOException {
        AlTerminar alTerminar = puntaje == null ? AlTerminar.CERRAR : presentacion.menu().alTerminar();
        if (alTerminar == AlTerminar.CERRAR) {
            return null;
        }
        if (alTerminar == AlTerminar.REINTENTAR) {
            return reintento;
        }
        return elegir(presentacion, configuracion, ranking);
    }
}
