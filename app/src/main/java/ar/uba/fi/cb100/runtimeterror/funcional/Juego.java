package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;
import ar.uba.fi.cb100.runtimeterror.datos.Ranking;
import ar.uba.fi.cb100.runtimeterror.datos.TipoComando;
import ar.uba.fi.cb100.runtimeterror.presentacion.Vista;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * El bucle principal: mostrar → leer comando → hacerlo, hasta que la partida
 * termine o el jugador salga.
 *
 * <ul>
 *   <li>Guardar ({@code g}), salir ({@code q}) y los trucos ({@link Truco}) se
 *       resuelven acá: no son pasos.</li>
 *   <li>Lo demás (mover, usar, esperar) va al administrador. Si la jugada no
 *       vale (por ejemplo, una pared), el motivo se anota en la bitácora y se
 *       sigue jugando: no se cortó nada.</li>
 *   <li><b>Modo carrera:</b> al ganar un nivel, si quedan más, se muestra
 *       "nivel superado" y se arma el siguiente. Una partida suelta es una
 *       carrera de un nivel, así que no hay dos bucles distintos.</li>
 *   <li>Al terminar (el último nivel ganado, o cualquiera perdido), el puntaje
 *       de toda la carrera entra una vez al ranking y se muestra el top 10. Si el
 *       jugador sale antes, no entra al ranking.</li>
 * </ul>
 */
public class Juego {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private AdministradorDePartidaDeMazmorra administrador;
    private Carrera carrera;
    /** Arma la partida del nivel siguiente (una mazmorra nueva de esa dificultad). */
    private final Function<Dificultad, AdministradorDePartidaDeMazmorra> proximoNivel;
    private final Vista vista;
    private final RepositorioDePartidas repositorioDePartidas;
    private final String rutaDePartida;
    private final RepositorioDeRanking repositorioDeRanking;
    private final String rutaDeRanking;
    private final Map<TipoComando, Runnable> comandosDelJuego;
    private boolean quiereSalir;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Una partida suelta: una carrera de un solo nivel.
     *
     * @param administrador         las reglas, con la partida ya armada
     * @param vista                 cómo se muestra y de dónde se leen los comandos
     * @param repositorioDePartidas dónde se guarda la partida con {@code g}
     * @param rutaDePartida         archivo de la partida guardada
     * @param repositorioDeRanking  dónde se guarda el ranking
     * @param rutaDeRanking         archivo del ranking
     * @throws IllegalArgumentException si falta algún dato
     */
    public Juego(AdministradorDePartidaDeMazmorra administrador, Vista vista,
                 RepositorioDePartidas repositorioDePartidas, String rutaDePartida,
                 RepositorioDeRanking repositorioDeRanking, String rutaDeRanking) {
        this(administrador, carreraDeUnaPartida(administrador), dificultad -> {
            throw new IllegalStateException("Una partida suelta no tiene nivel siguiente.");
        }, vista, repositorioDePartidas, rutaDePartida, repositorioDeRanking, rutaDeRanking);
    }

    /**
     * Una carrera (o una partida suelta, si la carrera tiene un solo nivel).
     *
     * @param administrador las reglas, con la partida del nivel actual ya armada
     * @param carrera       en qué nivel se va y cuánto se lleva acumulado
     * @param proximoNivel  arma la partida de un nivel nuevo de esa dificultad
     * @throws IllegalArgumentException si falta algún dato
     */
    public Juego(AdministradorDePartidaDeMazmorra administrador, Carrera carrera,
                 Function<Dificultad, AdministradorDePartidaDeMazmorra> proximoNivel, Vista vista,
                 RepositorioDePartidas repositorioDePartidas, String rutaDePartida,
                 RepositorioDeRanking repositorioDeRanking, String rutaDeRanking) {
        ValidacionesUtiles.validarDistintoDeNull(administrador, "administrador");
        ValidacionesUtiles.validarDistintoDeNull(carrera, "carrera");
        ValidacionesUtiles.validarDistintoDeNull(proximoNivel, "proximoNivel");
        ValidacionesUtiles.validarDistintoDeNull(vista, "vista");
        ValidacionesUtiles.validarDistintoDeNull(repositorioDePartidas, "repositorioDePartidas");
        ValidacionesUtiles.validarDistintoDeNull(rutaDePartida, "rutaDePartida");
        ValidacionesUtiles.validarDistintoDeNull(repositorioDeRanking, "repositorioDeRanking");
        ValidacionesUtiles.validarDistintoDeNull(rutaDeRanking, "rutaDeRanking");
        this.administrador = administrador;
        this.carrera = carrera;
        this.proximoNivel = proximoNivel;
        this.vista = vista;
        this.repositorioDePartidas = repositorioDePartidas;
        this.rutaDePartida = rutaDePartida;
        this.repositorioDeRanking = repositorioDeRanking;
        this.rutaDeRanking = rutaDeRanking;
        this.quiereSalir = false;

        // Los comandos que no son pasos. Los demás van al administrador (sin switch).
        this.comandosDelJuego = new EnumMap<>(TipoComando.class);
        this.comandosDelJuego.put(TipoComando.GUARDAR, this::guardar);
        this.comandosDelJuego.put(TipoComando.SALIR, this::salir);
        this.comandosDelJuego.put(TipoComando.TRUCO_ENERGIA, () -> hacerTrampa(new TrucoDeEnergia()));
        this.comandosDelJuego.put(TipoComando.TRUCO_MONSTRUOS, () -> hacerTrampa(new TrucoDeMonstruos()));
        this.comandosDelJuego.put(TipoComando.TRUCO_AGUA, () -> hacerTrampa(new TrucoDeAgua()));
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Juega nivel por nivel hasta que la carrera termine o el jugador salga.
     *
     * @return el puntaje de toda la carrera si terminó, o null si el jugador salió antes
     */
    public Puntaje jugar() {
        while (true) {
            if (carrera.esCarrera()) {
                vista.empezarNivel(carrera);
            }
            PartidaDeMazmorra partida = jugarNivel();
            if (partida.estaEnCurso()) {
                return null;   // salió sin terminar: no entra al ranking
            }
            Puntaje delNivel = terminarNivel(partida);
            if (!partida.llegoALaSalida() || !carrera.haySiguiente()) {
                return terminarCarrera(partida, carrera.totalCon(delNivel));
            }
            vista.mostrarNivelSuperado(carrera, delNivel);
            carrera = carrera.siguiente(delNivel);
            administrador = proximoNivel.apply(carrera.dificultadActual());
        }
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * El bucle de un nivel.
     * @return la partida, terminada o (si el jugador salió) en curso
     */
    private PartidaDeMazmorra jugarNivel() {
        PartidaDeMazmorra partida = administrador.getPartida();
        while (partida.estaEnCurso() && !quiereSalir) {
            vista.mostrar(partida);
            Comando comando = vista.leerComando(partida);
            comandosDelJuego.getOrDefault(comando.tipo(), () -> jugarPaso(comando)).run();
        }
        return partida;
    }

    private void jugarPaso(Comando comando) {
        try {
            administrador.jugar(comando);
        } catch (IllegalArgumentException jugadaInvalida) {
            administrador.getPartida().bitacora().anotar(jugadaInvalida.getMessage());
        }
    }

    /** Guarda la partida y en qué nivel de la carrera va, para retomarla igual. */
    private void guardar() {
        PartidaDeMazmorra partida = administrador.getPartida();
        try {
            repositorioDePartidas.guardar(partida, carrera, rutaDePartida);
            partida.bitacora().anotar("Partida guardada en " + rutaDePartida + ".");
        } catch (RuntimeException error) {
            partida.bitacora().anotar("No se pudo guardar la partida: " + error.getMessage());
        }
    }

    private void salir() {
        this.quiereSalir = true;
    }

    /**
     * Activa el truco al instante (no es un paso) y marca la carrera: desde
     * ahora el ranking va a decir que se jugó con trucos.
     */
    private void hacerTrampa(Truco truco) {
        PartidaDeMazmorra partida = administrador.getPartida();
        truco.activar(partida);
        carrera = carrera.marcadaConTrucos();
        partida.bitacora().anotar("Truco: " + truco.descripcion() + ".");
    }

    /**
     * Un nivel terminado: borra la partida guardada (ese nivel ya no se puede
     * retomar) y muestra cómo quedó.
     */
    private Puntaje terminarNivel(PartidaDeMazmorra partida) {
        borrarPartidaGuardada(partida);
        vista.mostrar(partida);
        return partida.puntaje();
    }

    /**
     * Si no se puede borrar, lo avisa en la bitácora y el final sigue igual.
     */
    private void borrarPartidaGuardada(PartidaDeMazmorra partida) {
        try {
            repositorioDePartidas.borrar(rutaDePartida);
        } catch (RuntimeException error) {
            partida.bitacora().anotar("No se pudo borrar la partida guardada: " + error.getMessage());
        }
    }

    /**
     * El puntaje de toda la carrera entra una vez al ranking, se guarda y se muestra el top 10.
     * En el ranking queda la dificultad del último nivel jugado.
     */
    private Puntaje terminarCarrera(PartidaDeMazmorra partida, Puntaje total) {
        Ranking ranking = repositorioDeRanking.cargar(rutaDeRanking);
        ranking.agregar(new EntradaDeRanking(partida.heroe().getNombre(), total.total(),
                partida.getDificultad(), LocalDate.now().toString(), carrera.conTrucos()));
        repositorioDeRanking.guardar(ranking, rutaDeRanking);
        vista.mostrarFin(total, ranking.top10());
        return total;
    }

    private static Carrera carreraDeUnaPartida(AdministradorDePartidaDeMazmorra administrador) {
        ValidacionesUtiles.validarDistintoDeNull(administrador, "administrador");
        return Carrera.deUnaPartida(administrador.getPartida().getDificultad());
    }
}
