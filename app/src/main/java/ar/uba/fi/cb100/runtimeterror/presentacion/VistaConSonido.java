package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.util.List;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;

/**
 * Le agrega sonido a otra vista (la ventana o la consola) sin cambiarla: le pasa
 * cada llamado igual y, en cada mostrar, compara la partida con cómo estaba la
 * vez anterior para saber qué pasó en el paso y qué sonido toca.
 */
public class VistaConSonido implements Vista {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    /**
     * Lo que quita un monstruo al alcanzar al héroe. Ninguna otra cosa quita
     * tanto en un solo paso (la lava 8, la trampa 20), así que una baja así es
     * un golpe.
     */
    static final int ENERGIA_DE_UN_GOLPE = 30;

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Vista vista;
    private final SonidosDelJuego sonidos;

    private PartidaDeMazmorra partidaAnterior;
    private int movimientosAntes;
    private int cofresAntes;
    private int energiaAntes;
    private boolean estabaEnCurso;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * @param vista   la vista que muestra la partida de verdad
     * @param sonidos los sonidos que se reproducen
     * @throws IllegalArgumentException si alguno es nulo
     */
    public VistaConSonido(Vista vista, SonidosDelJuego sonidos) {
        ValidacionesUtiles.validarDistintoDeNull(vista, "vista");
        ValidacionesUtiles.validarDistintoDeNull(sonidos, "sonidos");
        this.vista = vista;
        this.sonidos = sonidos;
        this.partidaAnterior = null;
    }

//METODOS DE VISTA ----------------------------------------------------------------------------------------
    /**
     * Con una partida nueva (el primer nivel, el siguiente de la carrera o una
     * retomada) pone la música de su dificultad. Con la misma de antes, reproduce
     * los sonidos de lo que pasó desde el mostrar anterior. Después se acuerda de
     * cómo quedó la partida y la muestra con la otra vista.
     */
    @Override
    public void mostrar(PartidaDeMazmorra partida) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        if (partida == partidaAnterior) {
            sonarLoQuePaso(partida);
        } else {
            sonidos.musica(partida.getDificultad());
        }
        recordar(partida);
        vista.mostrar(partida);
    }

    @Override
    public Comando leerComando(PartidaDeMazmorra partida) {
        return vista.leerComando(partida);
    }

    @Override
    public void mostrarFin(Puntaje puntaje, List<EntradaDeRanking> top10) {
        vista.mostrarFin(puntaje, top10);
    }

    @Override
    public void empezarNivel(Carrera carrera) {
        vista.empezarNivel(carrera);
    }

    @Override
    public void mostrarNivelSuperado(Carrera carrera, Puntaje delNivel) {
        vista.mostrarNivelSuperado(carrera, delNivel);
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Si la partida terminó en este paso, suena ganar o perder y nada más. Si
     * sigue, suena cada cosa que haya pasado: pueden ser varias a la vez (por
     * ejemplo, un paso y un cofre), porque cada sonido es un Clip aparte.
     */
    private void sonarLoQuePaso(PartidaDeMazmorra partida) {
        if (estabaEnCurso && !partida.estaEnCurso()) {
            sonarElFinal(partida);
            return;
        }
        if (partida.getMovimientos() > movimientosAntes) {
            sonidos.paso();
        }
        if (partida.getCofresAbiertos() > cofresAntes) {
            sonidos.cofre();
        }
        if (energiaAntes - partida.heroe().getEnergia() >= ENERGIA_DE_UN_GOLPE) {
            sonidos.golpe();
        }
    }

    /** Corta la música, así se escucha bien el sonido del final. */
    private void sonarElFinal(PartidaDeMazmorra partida) {
        sonidos.pararMusica();
        if (partida.llegoALaSalida()) {
            sonidos.ganar();
        } else {
            sonidos.perder();
        }
    }

    /**
     * Guarda los números de ahora para comparar en el próximo mostrar. Con una
     * partida nueva no suena ningún efecto: no hay un paso anterior con qué
     * comparar.
     */
    private void recordar(PartidaDeMazmorra partida) {
        partidaAnterior = partida;
        movimientosAntes = partida.getMovimientos();
        cofresAntes = partida.getCofresAbiertos();
        energiaAntes = partida.heroe().getEnergia();
        estabaEnCurso = partida.estaEnCurso();
    }
}
