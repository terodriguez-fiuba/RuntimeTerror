package ar.uba.fi.cb100.runtimeterror.funcional;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Jugada;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.commons.funcional.AdministradorDePartida;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Desgaste;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.TipoComando;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Las reglas de un paso de la mazmorra. Es una clase funcional: no guarda el
 * estado de la partida, lo lee y lo cambia a través de {@link PartidaDeMazmorra}.
 *
 * <p>El método plantilla es {@link #jugar} (de {@code commons}). Lo propio de
 * cada comando lo hace su {@link ReglaDeComando} (mover, usar, esperar): el
 * administrador busca la regla por el tipo del comando y se lo pide a ella,
 * sin {@code switch}. Guardar y salir no tienen regla porque no son jugadas:
 * los resuelve {@code Juego}.</p>
 *
 * <p>Orden de un paso:</p>
 * <ol>
 *   <li>Validar el comando con su regla (si no vale, excepción y no cuenta como paso).</li>
 *   <li>Empezar el paso: sumar 1 y ejecutar los eventos vencidos de la agenda.</li>
 *   <li>Aplicar la regla del comando (al mover: cobrar, mover, monstruo, cofre y {@code alEntrar}).</li>
 *   <li>Si el héroe quedó en una celda que no puede pisar, bajarlo al piso más cercano y restarle energía.</li>
 *   <li>Mover los monstruos del plano actual, en el orden de la lista (salvo que haya llegado a la salida).</li>
 *   <li>Ver si se ganó (pisó la salida) o se perdió (energía 0).</li>
 * </ol>
 */
public class AdministradorDePartidaDeMazmorra
        extends AdministradorDePartida<Heroe, Comando, PartidaDeMazmorra> {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    private static final String NOMBRE_DEL_JUEGO = "La fuga de la mazmorra";

    /**
     * Energía que se pierde si se termina el Escalador arriba de una pared.
     * Pendiente de confirmar en el grupo (como la Trampa y la Energía); si se
     * quiere configurable, pasa a configuracion.json.
     */
    public static final int PENALIDAD_POR_QUEDAR_EN_LA_PARED = 10;

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final PartidaDeMazmorra partidaInicial;
    private final BuscadorDePiso buscadorDePiso;
    private final Map<TipoComando, ReglaDeComando> reglas;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Administra una partida ya armada: una nueva ({@link PartidaDeMazmorra#nueva})
     * o una cargada de un archivo.
     *
     * @param partida la partida a jugar
     * @throws IllegalArgumentException si la partida es null
     */
    public AdministradorDePartidaDeMazmorra(PartidaDeMazmorra partida) {
        this(partida, Desgaste.NINGUNO);
    }

    /**
     * Igual, pero con cansancio: cada tantos movimientos el héroe pierde 1 de energía.
     *
     * @param partida  la partida a jugar
     * @param desgaste cada cuántos movimientos se cansa (depende de la dificultad)
     * @throws IllegalArgumentException si la partida o el desgaste son null
     */
    public AdministradorDePartidaDeMazmorra(PartidaDeMazmorra partida, Desgaste desgaste) {
        super(jugadoresDe(partida));
        ValidacionesUtiles.validarDistintoDeNull(desgaste, "desgaste");
        this.partidaInicial = partida;
        this.buscadorDePiso = new BuscadorDePiso();
        this.reglas = new EnumMap<>(TipoComando.class);
        this.reglas.put(TipoComando.MOVER, new ReglaDeMover(desgaste));
        this.reglas.put(TipoComando.USAR, new ReglaDeUsar());
        this.reglas.put(TipoComando.ESPERAR, new ReglaDeEsperar());
        iniciarNuevaPartida();
    }

//METODOS DE ADMINISTRADORDEPARTIDA -----------------------------------------------------------------------
    @Override
    public String getNombreDelJuego() {
        return NOMBRE_DEL_JUEGO;
    }

    /**
     * La partida ya viene armada (con la mazmorra, la mochila y el random de la
     * semilla), así que no se crea una nueva: se usa la que se recibió.
     */
    @Override
    protected PartidaDeMazmorra crearPartida(List<Heroe> jugadores) {
        return partidaInicial;
    }

    /**
     * Solo los comandos con regla son jugadas. Guardar y salir no: no avanzan
     * el paso ni mueven a los monstruos.
     */
    @Override
    protected void validarMovimiento(Comando comando) {
        ValidacionesUtiles.validarFalso(!reglas.containsKey(comando.tipo()),
                "El comando " + comando.tipo() + " no es una jugada: lo resuelve el Juego.");
    }

    @Override
    public boolean esJugadaValida(Comando comando) {
        return reglaDe(comando).esValida(comando, getPartida());
    }

    @Override
    protected String explicarJugadaInvalida(Comando comando) {
        return reglaDe(comando).explicarPorQueNo(comando, getPartida());
    }

    @Override
    protected Jugada<Heroe> crearJugada(Heroe heroe, Comando comando, int numero) {
        return new Jugada<>(heroe, numero);
    }

    @Override
    protected void aplicarJugada(Comando comando, Heroe heroe) {
        PartidaDeMazmorra partida = getPartida();
        empezarPaso(partida);
        reglaDe(comando).aplicar(comando, partida);
        asegurarQuePisaPiso(partida);
        if (!partida.llegoALaSalida()) {
            moverMonstruos(partida);
        }
    }

    @Override
    protected Heroe buscarGanador() {
        if (getPartida().llegoALaSalida()) {
            return getPartida().heroe();
        }
        return null;
    }

    @Override
    protected boolean estaPerdida() {
        return !getPartida().heroe().estaVivo();
    }

    @Override
    protected boolean esEmpate() {
        return false;   // en la mazmorra no hay empate
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    private static List<Heroe> jugadoresDe(PartidaDeMazmorra partida) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        return partida.getJugadores();
    }

    /**
     * Pre: el comando ya pasó por validarMovimiento, así que tiene regla.
     */
    private ReglaDeComando reglaDe(Comando comando) {
        return reglas.get(comando.tipo());
    }

    /** Sumar 1 al paso y ejecutar lo que venció en la agenda. */
    private void empezarPaso(PartidaDeMazmorra partida) {
        int paso = partida.avanzarPaso();
        partida.agenda().ejecutarVencidos(paso, partida);
    }

    /**
     * <b>Decisión del grupo:</b> si al terminar lo propio del comando el héroe
     * quedó en una celda que no puede pisar, <b>baja al piso más cercano</b>
     * (ver {@link BuscadorDePiso}) <b>y pierde {@value #PENALIDAD_POR_QUEDAR_EN_LA_PARED}
     * de energía</b> por no haber salido a tiempo.
     *
     * <p>Pasa cuando se termina el Escalador y el héroe está arriba de una pared:
     * porque estaba ahí (esperando, usando algo o caminando por arriba de las
     * paredes) o porque justo en ese paso caminó hacia una. Para evitarlo, el
     * jugador ve en pantalla los pasos que le quedan al efecto
     * ({@link PartidaDeMazmorra#pasosRestantes}) y tiene que bajarse antes.</p>
     *
     * <p>Bajarse no abre cofres ni encuentra monstruos: solo lo saca de la pared.
     * La penalidad es energía perdida, no un golpe: el Escudo no la absorbe.</p>
     */
    private void asegurarQuePisaPiso(PartidaDeMazmorra partida) {
        Plano plano = partida.planoActual();
        Posicion donde = partida.ubicacionHeroe().posicion();
        Posicion piso = buscadorDePiso.masCercano(plano, donde, partida.heroe());
        if (!piso.equals(donde)) {
            partida.moverHeroeA(plano.ubicacionDe(piso));
            partida.heroe().gastarEnergia(PENALIDAD_POR_QUEDAR_EN_LA_PARED);
            partida.bitacora().anotar("Se terminó el efecto arriba de la pared: bajaste al piso más cercano y perdiste "
                    + PENALIDAD_POR_QUEDAR_EN_LA_PARED + " de energía.");
        }
    }

    /** Los monstruos del plano donde quedó el héroe, en el orden de la lista. */
    private void moverMonstruos(PartidaDeMazmorra partida) {
        for (Monstruo monstruo : partida.planoActual().monstruos().todos()) {
            monstruo.actuar(partida);
        }
    }
}
