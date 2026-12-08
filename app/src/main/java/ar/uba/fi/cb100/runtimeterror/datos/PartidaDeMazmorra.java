package ar.uba.fi.cb100.runtimeterror.datos;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Partida;

import java.util.List;
import java.util.Random;

/**
 * El estado de una partida de la mazmorra: dónde está el héroe, qué lleva,
 * qué está programado y cuántos pasos dio.
 *
 * <p>Es una clase de dato: <b>no tiene las reglas del paso</b>. Esas están en
 * {@code AdministradorDePartidaDeMazmorra}, que modifica la partida con los
 * métodos de esta clase.</p>
 *
 * <p>Implementa {@link ContextoDeJuego}: es lo que reciben las celdas, los
 * cofres, los monstruos y las acciones de la agenda.</p>
 */
public class PartidaDeMazmorra extends Partida<Heroe> implements ContextoDeJuego {

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Dificultad dificultad;
    private final Mazmorra mazmorra;
    private final Mochila mochila;
    private final AgendaDeMazmorra agenda;
    private final Bitacora bitacora;
    private final Random random;
    private Ubicacion ubicacionHeroe;
    private int pasoActual;
    private int cofresAbiertos;
    /** Cuántas veces se movió el héroe (esperar no cuenta): para el cansancio ({@link Desgaste}). */
    private int movimientos;
    private boolean llegoALaSalida;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Crea una partida con todo su estado. Sirve para empezar una partida
     * (ver {@link #nueva}) y para reconstruir una guardada.
     *
     * @param heroe          el héroe, único jugador
     * @param dificultad     dificultad elegida (va al ranking)
     * @param mazmorra       la mazmorra con todos sus planos
     * @param ubicacionHeroe dónde está el héroe
     * @param mochila        la mochila del héroe
     * @param agenda         los eventos programados
     * @param bitacora       los mensajes para el jugador
     * @param random         el generador al azar, creado con la semilla
     * @param pasoActual     pasos dados hasta ahora (0 al empezar)
     * @param cofresAbiertos cofres abiertos hasta ahora
     * @throws IllegalArgumentException si falta algún dato, si un contador es negativo
     *                                  o si la ubicación no está en la mazmorra
     */
    public PartidaDeMazmorra(Heroe heroe, Dificultad dificultad, Mazmorra mazmorra, Ubicacion ubicacionHeroe,
                             Mochila mochila, AgendaDeMazmorra agenda, Bitacora bitacora, Random random,
                             int pasoActual, int cofresAbiertos) {
        super(List.of(validarHeroe(heroe)));
        ValidacionesUtiles.validarDistintoDeNull(dificultad, "dificultad");
        ValidacionesUtiles.validarDistintoDeNull(mazmorra, "mazmorra");
        ValidacionesUtiles.validarDistintoDeNull(mochila, "mochila");
        ValidacionesUtiles.validarDistintoDeNull(agenda, "agenda");
        ValidacionesUtiles.validarDistintoDeNull(bitacora, "bitacora");
        ValidacionesUtiles.validarDistintoDeNull(random, "random");
        ValidacionesUtiles.validarFalso(pasoActual < 0, "El paso actual no puede ser negativo.");
        ValidacionesUtiles.validarFalso(cofresAbiertos < 0, "Los cofres abiertos no pueden ser negativos.");
        this.dificultad = dificultad;
        this.mazmorra = mazmorra;
        this.mochila = mochila;
        this.agenda = agenda;
        this.bitacora = bitacora;
        this.random = random;
        this.pasoActual = pasoActual;
        this.cofresAbiertos = cofresAbiertos;
        this.llegoALaSalida = false;
        this.ubicacionHeroe = validarUbicacion(ubicacionHeroe);
    }

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Crea una partida que recién empieza: paso 0, sin cofres abiertos,
     * con agenda y bitácora vacías, y la celda de inicio ya visitada.
     *
     * @param heroe      el héroe
     * @param dificultad dificultad elegida
     * @param mazmorra   la mazmorra ya construida
     * @param inicio     dónde arranca el héroe (la entrada)
     * @param mochila    la mochila vacía
     * @param random     el generador al azar, creado con la semilla
     * @return la partida en curso
     */
    public static PartidaDeMazmorra nueva(Heroe heroe, Dificultad dificultad, Mazmorra mazmorra,
                                          Ubicacion inicio, Mochila mochila, Random random) {
        PartidaDeMazmorra partida = new PartidaDeMazmorra(heroe, dificultad, mazmorra, inicio,
                mochila, new AgendaDeMazmorra(), new Bitacora(), random, 0, 0);
        partida.planoActual().marcarVisitada(inicio.posicion());
        return partida;
    }

//METODOS DE COMPORTAMIENTO (los usa el administrador) ----------------------------------------------------
    /**
     * Empieza un paso nuevo.
     *
     * @return el número del paso que empieza
     */
    public int avanzarPaso() {
        this.pasoActual++;
        return this.pasoActual;
    }

    /**
     * Cuenta un cofre abierto más.
     */
    public void sumarCofreAbierto() {
        this.cofresAbiertos++;
    }

    /**
     * Cuenta un movimiento más del héroe (esperar y usar no cuentan).
     * @return cuántos movimientos lleva, contando este
     */
    public int contarMovimiento() {
        this.movimientos++;
        return this.movimientos;
    }

    /**
     * Para retomar una partida guardada con la misma cuenta de movimientos.
     * Lo llama la carga de la partida (los movimientos se guardan con ella).
     *
     * @param movimientos los que llevaba la partida guardada
     * @throws IllegalArgumentException si es negativo
     */
    public void restaurarMovimientos(int movimientos) {
        ValidacionesUtiles.validarFalso(movimientos < 0, "movimientos no puede ser negativo: " + movimientos);
        this.movimientos = movimientos;
    }

//METODOS DE CONTEXTODEJUEGO ------------------------------------------------------------------------------
    @Override
    public Heroe heroe() {
        return getJugadorDeTurno();   // es el único jugador
    }

    @Override
    public Mochila mochila() {
        return mochila;
    }

    @Override
    public AgendaDeMazmorra agenda() {
        return agenda;
    }

    @Override
    public Mazmorra mazmorra() {
        return mazmorra;
    }

    @Override
    public Plano planoActual() {
        return mazmorra.planoDe(ubicacionHeroe);
    }

    @Override
    public Ubicacion ubicacionHeroe() {
        return ubicacionHeroe;
    }

    @Override
    public int pasoActual() {
        return pasoActual;
    }

    @Override
    public Bitacora bitacora() {
        return bitacora;
    }

    @Override
    public Random random() {
        return random;
    }

    /**
     * Lleva al héroe a otra ubicación (del mismo plano o de otro)
     * y marca esa celda como visitada. No cobra energía.
     *
     * @param destino a dónde va el héroe
     * @throws IllegalArgumentException si el destino es null o no está en la mazmorra
     */
    @Override
    public void moverHeroeA(Ubicacion destino) {
        this.ubicacionHeroe = validarUbicacion(destino);
        planoActual().marcarVisitada(destino.posicion());
    }

    /**
     * Anota que el héroe llegó a la salida.
     *
     * <p>No termina la partida acá: la Salida llama a este método en el medio
     * del paso, y la partida la termina el administrador al final del paso
     * (en {@code buscarGanador}). Si la terminara acá, el paso no podría
     * registrarse.</p>
     */
    @Override
    public void ganar() {
        this.llegoALaSalida = true;
    }

//GETTERS COMPLEJOS ---------------------------------------------------------------------------------------
    /**
     * @return el puntaje con los cofres, la energía y los pasos de ahora
     */
    public Puntaje puntaje() {
        return new Puntaje(cofresAbiertos, heroe().getEnergia(), pasoActual);
    }

    /**
     * Cuántos pasos le quedan a un efecto del héroe, para mostrarlo en pantalla
     * (por ejemplo, "Escalador: 3").
     *
     * <p>Los pasos se cuentan siempre, haga lo que haga el héroe (caminar por
     * cualquier terreno, esperar o usar algo). Si quedan N, el efecto se quita al
     * empezar el N-ésimo paso desde ahora: con 1, el próximo paso ya es sin el
     * efecto (si se está arriba de una pared, hay que bajarse en ese paso).</p>
     *
     * @param efecto un efecto del héroe
     * @return los pasos que le quedan, o null si no tiene fin programado
     */
    public Integer pasosRestantes(Efecto efecto) {
        Integer paso = agenda.pasoEnQueSeQuita(efecto);
        if (paso == null) {
            return null;
        }
        return paso - pasoActual;
    }

//GETTERS SIMPLES -----------------------------------------------------------------------------------------
    public Dificultad getDificultad() {
        return dificultad;
    }

    public int getCofresAbiertos() {
        return cofresAbiertos;
    }

    public int getMovimientos() {
        return movimientos;
    }

    /**
     * @return true si el héroe ya pisó la salida
     */
    public boolean llegoALaSalida() {
        return llegoALaSalida;
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    private static Heroe validarHeroe(Heroe heroe) {
        ValidacionesUtiles.validarDistintoDeNull(heroe, "heroe");
        return heroe;
    }

    private Ubicacion validarUbicacion(Ubicacion ubicacion) {
        ValidacionesUtiles.validarDistintoDeNull(ubicacion, "ubicacion");
        try {
            mazmorra.planoDe(ubicacion);
        } catch (IndexOutOfBoundsException e) {
            throw new IllegalArgumentException("La ubicación " + ubicacion + " no está en la mazmorra.", e);
        }
        return ubicacion;
    }

//METODOS DE OBJECT ---------------------------------------------------------------------------------------
    @Override
    public String toString() {
        return "PartidaDeMazmorra[dificultad=" + dificultad
                + ", estado=" + getEstado()
                + ", paso=" + pasoActual
                + ", heroe=" + heroe()
                + ", ubicacion=" + ubicacionHeroe
                + ", cofresAbiertos=" + cofresAbiertos
                + ", mochila=" + mochila + "]";
    }
}
