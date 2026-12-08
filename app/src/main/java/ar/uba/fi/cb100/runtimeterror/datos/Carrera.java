package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;

import java.util.List;

/**
 * Una serie de niveles que se juegan uno detrás del otro, con el puntaje sumado.
 *
 * <p>El modo carrera son 10 niveles: 3 fáciles, 3 medios y 4 difíciles. Al
 * ganar un nivel se pasa al siguiente con la energía llena; al perder, la
 * carrera termina. Entra una sola vez al ranking, con la suma de todos los
 * niveles jugados.</p>
 *
 * <p>Una partida suelta es una carrera de un solo nivel: así el juego trata
 * igual los dos casos, sin preguntar en qué modo está.</p>
 *
 * <p>Es un valor: pasar de nivel devuelve una carrera nueva.</p>
 *
 * @param niveles     la dificultad de cada nivel, en orden
 * @param nivelActual cuál se está jugando (desde 0)
 * @param acumulado   la suma de los niveles ya terminados
 * @param conTrucos   true si en algún nivel se usó un truco: así lo dice el ranking.
 *                    Una partida guardada antes de los trucos lo lee como false.
 */
public record Carrera(List<Dificultad> niveles, int nivelActual, Puntaje acumulado, boolean conTrucos) {

    /** Los niveles del modo carrera (decisión del grupo, 26/11). */
    public static final List<Dificultad> NIVELES_DE_LA_CARRERA = List.of(
            Dificultad.FACIL, Dificultad.FACIL, Dificultad.FACIL,
            Dificultad.MEDIO, Dificultad.MEDIO, Dificultad.MEDIO,
            Dificultad.DIFICIL, Dificultad.DIFICIL, Dificultad.DIFICIL, Dificultad.DIFICIL);

    private static final Puntaje NADA = new Puntaje(0, 0, 0);

    /**
     * @throws IllegalArgumentException si no hay niveles, alguno es null, el nivel
     *                                  actual no existe o el acumulado es null
     */
    public Carrera {
        ValidacionesUtiles.validarDistintoDeNull(niveles, "niveles");
        ValidacionesUtiles.validarFalso(niveles.isEmpty(), "La carrera necesita al menos un nivel.");
        niveles = List.copyOf(niveles);
        ValidacionesUtiles.validarRango(nivelActual, 0, niveles.size() - 1, "nivelActual");
        ValidacionesUtiles.validarDistintoDeNull(acumulado, "acumulado");
    }

    /** Una carrera sin trucos. */
    public Carrera(List<Dificultad> niveles, int nivelActual, Puntaje acumulado) {
        this(niveles, nivelActual, acumulado, false);
    }

    /** El modo carrera desde el primer nivel. */
    public static Carrera completa() {
        return new Carrera(NIVELES_DE_LA_CARRERA, 0, NADA);
    }

    /** Una partida suelta: un solo nivel de esa dificultad. */
    public static Carrera deUnaPartida(Dificultad dificultad) {
        return new Carrera(List.of(dificultad), 0, NADA);
    }

    /** @return la dificultad del nivel que se está jugando */
    public Dificultad dificultadActual() {
        return niveles.get(nivelActual);
    }

    /** @return el número del nivel que se está jugando, desde 1 (para mostrar) */
    public int numeroDeNivel() {
        return nivelActual + 1;
    }

    public int cantidadDeNiveles() {
        return niveles.size();
    }

    /** @return true si tiene más de un nivel (una partida suelta no muestra "nivel 1 de 1") */
    public boolean esCarrera() {
        return niveles.size() > 1;
    }

    /** @return true si después del nivel actual queda otro */
    public boolean haySiguiente() {
        return nivelActual + 1 < niveles.size();
    }

    /**
     * El puntaje de toda la carrera si el nivel actual terminó con ese puntaje.
     */
    public Puntaje totalCon(Puntaje delNivel) {
        return acumulado.sumar(delNivel);
    }

    /**
     * Pasa al nivel siguiente, sumando el puntaje del que se terminó.
     *
     * @throws IllegalStateException si era el último nivel
     */
    public Carrera siguiente(Puntaje delNivel) {
        ValidacionesUtiles.validarEstadoFalso(!haySiguiente(), "Era el último nivel de la carrera.");
        return new Carrera(niveles, nivelActual + 1, totalCon(delNivel), conTrucos);
    }

    /**
     * La misma carrera, marcada como jugada con trucos. La marca no se va más,
     * aunque se pase de nivel o se guarde y se retome.
     */
    public Carrera marcadaConTrucos() {
        return new Carrera(niveles, nivelActual, acumulado, true);
    }
}
