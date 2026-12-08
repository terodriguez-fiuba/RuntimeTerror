package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Supplier;
import java.util.function.Function;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;

/**
 * La ventana del juego (bonus), hecha con Swing: una sola ventana que cambia de
 * pantalla (inicio → juego → fin) en vez de abrir otras.
 *
 * <ul>
 *   <li><b>Inicio</b> ({@link PantallaDeInicio}): nombre, dificultad, retomar y ranking.
 *       Por eso esta clase también es el {@link MenuDeInicio}.</li>
 *   <li><b>Juego</b>: el plano ({@link PanelDelTablero}, con zoom según el tamaño de la
 *       ventana) y a la derecha el {@link PanelLateral} con el héroe, la mochila y los avisos.</li>
 *   <li><b>Fin</b> ({@link PantallaDeFin}): ganaste o perdiste, el puntaje y el ranking.</li>
 * </ul>
 *
 * <p><b>Dos hilos.</b> El juego corre en el hilo de Main y Swing pinta en el suyo.
 * Main se queda esperando en una cola (la tecla, la elección del menú, el botón
 * Cerrar) y Swing la llena cuando pasa algo. Lo que se dibuja se copia de la partida
 * antes de pasárselo a Swing ({@link Resumen}, {@link PanelDelTablero.Instantanea}).</p>
 *
 * <p>Los BMP de cada paso son obligatorios aunque haya ventana: los sigue escribiendo
 * una {@link VistaBmp} que esta vista tiene adentro.</p>
 *
 * <p>Para agregarla no se tocó ninguna clase del modelo (pregunta 8).</p>
 */
public class VistaGrafica implements Vista, MenuDeInicio {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    private static final String TITULO = "La fuga de la mazmorra";
    private static final String INICIO = "inicio";
    private static final String JUEGO = "juego";
    private static final String FIN = "fin";
    private static final String NIVEL = "nivel";
    /** La tecla que se pone en la cola cuando se cierra la ventana con la X. */
    private static final int CERRAR = -1;
    /**
     * La "tecla" que se pone adelante en la cola después de guardar, cuando el jugador
     * eligió guardar y salir: el próximo comando es salir, sin volver a preguntar.
     */
    private static final int SALIR_YA = -2;
    /**
     * Se le suma al código de la tecla si Ctrl estaba apretado: así E y Ctrl+E
     * son dos teclas distintas en el mismo mapa (los trucos van con Ctrl).
     */
    static final int CON_CTRL = 1 << 16;
    /** Qué parte de la pantalla ocupa la ventana al abrirse. */
    private static final double PARTE_DE_LA_PANTALLA = 0.9;

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final VistaBmp vistaBmp;
    /** Qué comando arma cada tecla. Las que no están se ignoran. Sin switch: cada tecla trae su comando. */
    private final Map<Integer, Function<PartidaDeMazmorra, Comando>> comandos;
    /** Las teclas que se apretaron mientras se jugaba; leerComando las va sacando. */
    private final BlockingDeque<Integer> teclas;
    /** Le pregunta al jugador si guarda antes de salir (un diálogo; en los tests, una respuesta fija). */
    private final Supplier<RespuestaAlSalir> preguntaAlSalir;
    /** Null hasta que se necesita: así se puede probar la clase sin abrir ninguna ventana. */
    private JFrame ventana;
    private JPanel pantallas;
    /** La pantalla que está puesta con cada nombre, para sacarla cuando llega otra con el mismo. */
    private final Map<String, JPanel> pantallasPorNombre = new HashMap<>();
    private PanelDelTablero tablero;
    private PanelLateral lateral;
    /** Qué hacer si se cierra la ventana con la X: cambia según la pantalla. */
    private volatile Runnable alCerrarLaVentana;
    /** Las teclas van a la cola solo en la pantalla del juego (en el inicio se escribe el nombre). */
    private volatile boolean jugando;
    private int mensajesMostrados;
    /** La última partida mostrada: al final dice si se ganó o se perdió. */
    private PartidaDeMazmorra ultimaMostrada;
    /** El modo de zoom de cada dificultad: Fácil se elige; Medio y Difícil es obligatorio. */
    private static final Map<Dificultad, Supplier<ModoDeZoom>> MODOS_DE_ZOOM = new EnumMap<>(Map.of(
            Dificultad.FACIL, ZoomAElegir::new,
            Dificultad.MEDIO, ZoomObligatorio::new,
            Dificultad.DIFICIL, ZoomObligatorio::new));
    /** El modo de zoom del nivel que se está jugando, y de qué partida es. */
    private ModoDeZoom zoom;
    private PartidaDeMazmorra partidaDelZoom;
    /** La carrera en el nivel que se está jugando; una partida suelta es una carrera de un nivel. */
    private Carrera carrera;
    /**
     * En qué nivel quedó el mapa la última vez que se mostró, para no mostrarlo dos veces
     * seguidas; null si todavía no se mostró.
     */
    private Integer nivelDelUltimoMapa = null;
    /** Qué se eligió en la última pantalla del final; Main lo pide con {@link #alTerminar()}. */
    private AlTerminar alTerminar = AlTerminar.CERRAR;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Post: la vista queda lista. La ventana se abre recién en el menú o en el primer mostrar.
     */
    public VistaGrafica() {
        this(null);
    }

    /**
     * Para los tests: la pregunta al salir devuelve una respuesta fija, sin abrir un diálogo.
     *
     * @param preguntaAlSalir qué contesta el jugador; null para preguntar con un diálogo
     */
    VistaGrafica(Supplier<RespuestaAlSalir> preguntaAlSalir) {
        this.preguntaAlSalir = preguntaAlSalir != null ? preguntaAlSalir : this::preguntarConDialogo;
        this.vistaBmp = new VistaBmp();
        this.comandos = new HashMap<>();
        this.teclas = new LinkedBlockingDeque<>();
        this.jugando = false;
        this.mensajesMostrados = 0;
        cargarComandos();
    }

//METODOS DEL MENU ----------------------------------------------------------------------------------------
    @Override
    public Eleccion elegir(Configuracion configuracion, boolean hayPartidaGuardada,
                           List<EntradaDeRanking> ranking) {
        BlockingQueue<Eleccion> eleccion = new LinkedBlockingQueue<>();
        enSwing(() -> {
            abrirVentana();
            alCerrarLaVentana = () -> System.exit(0);   // cerrar en el inicio es no jugar
            cambiarA(INICIO, new PantallaDeInicio(configuracion, hayPartidaGuardada, ranking, eleccion::offer,
                    nombre -> mostrarMapaDeLaCarrera(nombre, eleccion)));
        });
        return esperar(eleccion);
    }

    /**
     * "Jugar la carrera" en el inicio: muestra el mapa con "Volver" (al inicio) y
     * "Jugar nivel 1" (recién ahí se elige la carrera). Corre en el hilo de Swing.
     * Como el mapa ya se vio, al empezar el nivel 1 no se vuelve a mostrar.
     */
    private void mostrarMapaDeLaCarrera(String nombre, BlockingQueue<Eleccion> eleccion) {
        Carrera nueva = Carrera.completa();
        cambiarA(NIVEL, PantallaDeNivel.alEmpezar(nueva,
                () -> {
                    nivelDelUltimoMapa = nueva.nivelActual();
                    eleccion.offer(Eleccion.carrera(nombre));
                },
                () -> cambiarA(INICIO, null)));
    }

//METODOS DE VISTA ----------------------------------------------------------------------------------------
    /**
     * Copia lo que hay que dibujar y se lo pasa a Swing. La primera vez cambia a la pantalla del juego.
     */
    @Override
    public void mostrar(PartidaDeMazmorra partida) {
        vistaBmp.mostrar(partida);              // los BMP siguen saliendo igual
        PanelDelTablero.Instantanea instantanea = PanelDelTablero.instantaneaDe(
                partida.planoActual(), partida.heroe(), partida.ubicacionHeroe().posicion());
        Resumen resumen = Resumen.de(partida, mensajesMostrados, textoDeCarrera());
        mensajesMostrados = partida.bitacora().cantidad();
        ultimaMostrada = partida;
        ModoDeZoom modo = zoomDe(partida);
        boolean conZoom = modo.conZoom(partida.pasoActual());
        String recordatorio = modo.recordatorio(partida.pasoActual());
        enSwing(() -> {
            abrirVentana();
            if (!jugando) {
                jugando = true;
                alCerrarLaVentana = () -> teclas.offer(CERRAR);
                cambiarA(JUEGO, null);
            }
            tablero.ponerZoom(conZoom);
            tablero.mostrar(instantanea);
            lateral.mostrar(resumen);
            if (!recordatorio.isEmpty()) {
                lateral.avisar(recordatorio);
            }
        });
    }

    /**
     * Espera teclas hasta que una sirva.
     */
    @Override
    public Comando leerComando(PartidaDeMazmorra partida) {
        Comando comando = null;
        while (comando == null) {
            comando = comandoPara(esperar(teclas), partida);
        }
        return comando;
    }

    /**
     * Traduce una tecla a un comando. Está separado de leerComando para poder
     * probarlo sin abrir una ventana.
     *
     * @param tecla el código de {@link KeyEvent} (o {@link #CERRAR})
     * @return el comando, o null si la tecla no hace nada
     */
    Comando comandoPara(int tecla, PartidaDeMazmorra partida) {
        Function<PartidaDeMazmorra, Comando> armarComando = comandos.get(tecla);
        if (armarComando == null) {
            return null;
        }
        return armarComando.apply(partida);
    }

    /**
     * Un nivel nuevo de la carrera: el panel muestra en cuál se va. Los avisos
     * vuelven a contar desde cero, porque la partida (y su bitácora) es otra.
     *
     * <p>Al empezar o retomar la carrera muestra el mapa de niveles. Entre un
     * nivel y el otro no, porque ya lo mostró {@link #mostrarNivelSuperado}.</p>
     */
    @Override
    public void empezarNivel(Carrera carreraActual) {
        this.carrera = carreraActual;
        this.mensajesMostrados = 0;
        if (nivelDelUltimoMapa == null || carreraActual.nivelActual() != nivelDelUltimoMapa) {
            mostrarMapa(alJugar -> PantallaDeNivel.alEmpezar(carreraActual, alJugar), carreraActual);
        }
    }

    /**
     * "¡Nivel superado!" con el mapa, y espera a que se toque "Jugar nivel".
     * Cerrar la ventana acá también sigue (para salir está Q dentro del nivel).
     */
    @Override
    public void mostrarNivelSuperado(Carrera carreraActual, Puntaje delNivel) {
        mostrarMapa(alJugar -> PantallaDeNivel.alSuperar(carreraActual, delNivel, alJugar),
                carreraActual.siguiente(delNivel));
    }

    /**
     * Cambia a la pantalla de fin y espera a que se toque un botón: volver al inicio,
     * reintentar o cerrar (cerrar la ventana con la X es cerrar). Si se cierra, cierra
     * la ventana; si no, la deja abierta y lista para otra partida.
     */
    @Override
    public void mostrarFin(Puntaje puntaje, List<EntradaDeRanking> top10) {
        vistaBmp.mostrarFin(puntaje, top10);
        boolean llegoALaSalida = ultimaMostrada != null && ultimaMostrada.llegoALaSalida();
        String[] textos = textosDelFin(llegoALaSalida);
        boolean gano = llegoALaSalida;
        BlockingQueue<AlTerminar> eleccion = new LinkedBlockingQueue<>();
        enSwing(() -> {
            abrirVentana();
            jugando = false;
            alCerrarLaVentana = () -> eleccion.offer(AlTerminar.CERRAR);
            cambiarA(FIN, new PantallaDeFin(gano, textos[0], textos[1], puntaje, top10, eleccion::offer));
        });
        alTerminar = esperar(eleccion);
        if (alTerminar == AlTerminar.CERRAR) {
            cerrarVentana();
        } else {
            olvidarLaPartida();
        }
    }

    /**
     * @return qué se eligió en la última pantalla del final
     */
    @Override
    public AlTerminar alTerminar() {
        return alTerminar;
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Deja la vista como recién creada para la próxima partida: sin carrera, sin
     * zoom, sin avisos ya mostrados, con el mapa de niveles sin ver y sin teclas
     * que hayan quedado de la partida anterior.
     */
    private void olvidarLaPartida() {
        teclas.clear();
        carrera = null;
        zoom = null;
        partidaDelZoom = null;
        ultimaMostrada = null;
        mensajesMostrados = 0;
        nivelDelUltimoMapa = null;
    }

    /** Muestra el mapa de niveles y espera el botón (o que se cierre la ventana). */
    private void mostrarMapa(Function<Runnable, PantallaDeNivel> armar, Carrera queSeVaAJugar) {
        nivelDelUltimoMapa = queSeVaAJugar.nivelActual();
        BlockingQueue<Boolean> seguir = new LinkedBlockingQueue<>();
        enSwing(() -> {
            abrirVentana();
            jugando = false;
            alCerrarLaVentana = () -> seguir.offer(true);
            cambiarA(NIVEL, armar.apply(() -> seguir.offer(true)));
        });
        esperar(seguir);
    }

    /**
     * @return por ejemplo "Carrera: nivel 4 de 10 · acumulado 850", o "" en una partida suelta
     */
    private String textoDeCarrera() {
        if (carrera == null || !carrera.esCarrera()) {
            return "";
        }
        return "Carrera: nivel " + carrera.numeroDeNivel() + " de " + carrera.cantidadDeNiveles()
                + " · acumulado " + carrera.acumulado().total();
    }

    /**
     * El título y el subtítulo del final. En la carrera, ganar es ganar el último nivel.
     */
    private String[] textosDelFin(boolean llegoALaSalida) {
        if (carrera == null || !carrera.esCarrera()) {
            return llegoALaSalida
                    ? new String[]{"¡Ganaste!", "Encontraste la salida de la mazmorra."}
                    : new String[]{"Perdiste", "Te quedaste sin energía."};
        }
        return llegoALaSalida
                ? new String[]{"¡Ganaste la carrera!", "Superaste los " + carrera.cantidadDeNiveles() + " niveles."}
                : new String[]{"Perdiste", "Llegaste hasta el nivel " + carrera.numeroDeNivel() + " de "
                        + carrera.cantidadDeNiveles() + ". El puntaje suma todos los niveles que jugaste."};
    }

    private void cargarComandos() {
        mover(Direccion.ARRIBA, KeyEvent.VK_UP, KeyEvent.VK_W);
        mover(Direccion.ABAJO, KeyEvent.VK_DOWN, KeyEvent.VK_S);
        mover(Direccion.IZQUIERDA, KeyEvent.VK_LEFT, KeyEvent.VK_A);
        mover(Direccion.DERECHA, KeyEvent.VK_RIGHT, KeyEvent.VK_D);
        comandos.put(KeyEvent.VK_E, partida -> Comando.esperar());
        comandos.put(KeyEvent.VK_SPACE, partida -> Comando.esperar());
        comandos.put(KeyEvent.VK_U, partida -> usarObjeto(partida, 0));
        comandos.put(KeyEvent.VK_ENTER, partida -> usarObjeto(partida, 0));
        for (int numero = 1; numero <= 9; numero++) {
            int indice = numero - 1;
            comandos.put(KeyEvent.VK_0 + numero, partida -> usarObjeto(partida, indice));
            comandos.put(KeyEvent.VK_NUMPAD0 + numero, partida -> usarObjeto(partida, indice));
        }
        comandos.put(KeyEvent.VK_G, partida -> Comando.guardar());
        comandos.put(KeyEvent.VK_Q, this::preguntarAntesDeSalir);
        comandos.put(KeyEvent.VK_ESCAPE, this::preguntarAntesDeSalir);
        comandos.put(CERRAR, this::preguntarAntesDeSalir);
        comandos.put(SALIR_YA, this::salir);
        // Los trucos: con Ctrl, para que no se activen sin querer.
        comandos.put(CON_CTRL + KeyEvent.VK_E, partida -> Comando.trucoDeEnergia());
        comandos.put(CON_CTRL + KeyEvent.VK_M, partida -> Comando.trucoDeMonstruos());
        comandos.put(CON_CTRL + KeyEvent.VK_F, partida -> Comando.trucoDeAgua());
        // El zoom no es un comando: solo cambia cómo se ve. Por eso no devuelve nada.
        comandos.put(KeyEvent.VK_Z, this::apretarZ);
    }

    /**
     * Le avisa al modo de zoom del nivel que se apretó la Z, y el tablero se
     * ve como diga el modo.
     * @return null: no es un comando, así que leerComando sigue esperando
     */
    private Comando apretarZ(PartidaDeMazmorra partida) {
        ModoDeZoom modo = zoomDe(partida);
        String aviso = modo.apretarZ(partida.pasoActual());
        boolean conZoom = modo.conZoom(partida.pasoActual());
        enSwing(() -> {
            if (tablero != null) {
                tablero.ponerZoom(conZoom);
            }
        });
        if (!aviso.isEmpty()) {
            avisar(aviso);
        }
        return null;
    }

    /**
     * El modo de zoom de esa partida. Si es otra partida (un nivel nuevo de la
     * carrera, o una retomada), se arma uno nuevo: las veces se cuentan por nivel.
     */
    ModoDeZoom zoomDe(PartidaDeMazmorra partida) {
        if (partida != partidaDelZoom) {
            partidaDelZoom = partida;
            zoom = MODOS_DE_ZOOM.get(partida.getDificultad()).get();
        }
        return zoom;
    }

    private void mover(Direccion direccion, int... teclasDeLaDireccion) {
        for (int tecla : teclasDeLaDireccion) {
            comandos.put(tecla, partida -> Comando.mover(direccion));
        }
    }

    /**
     * El objeto con ese lugar en la mochila (el mismo orden que muestra el panel).
     * Si no hay, avisa en el panel y devuelve null: leerComando sigue esperando.
     */
    private Comando usarObjeto(PartidaDeMazmorra partida, int indice) {
        List<String> ids = partida.mochila().ids();
        if (indice >= ids.size()) {
            avisar(ids.isEmpty() ? "La mochila está vacía." : "No hay objeto " + (indice + 1) + " en la mochila.");
            return null;
        }
        return Comando.usar(ids.get(indice));
    }

    /**
     * Q, Escape o la X de la ventana: antes de salir pregunta si se guarda.
     * <ul>
     *   <li>Guardar y salir: devuelve "guardar" (lo hace el Juego) y deja "salir"
     *       adelante en la cola, para el próximo comando.</li>
     *   <li>Salir sin guardar: sale.</li>
     *   <li>Seguir jugando (o cerrar el diálogo): null, y leerComando sigue esperando.</li>
     * </ul>
     */
    private Comando preguntarAntesDeSalir(PartidaDeMazmorra partida) {
        RespuestaAlSalir respuesta = preguntaAlSalir.get();
        if (respuesta == RespuestaAlSalir.GUARDAR_Y_SALIR) {
            teclas.offerFirst(SALIR_YA);
            return Comando.guardar();
        }
        if (respuesta == RespuestaAlSalir.SALIR_SIN_GUARDAR) {
            return salir(partida);
        }
        return null;
    }

    /**
     * El diálogo con tres botones. Cerrarlo con la X es seguir jugando: no se pierde nada.
     */
    private RespuestaAlSalir preguntarConDialogo() {
        RespuestaAlSalir[] respuesta = {RespuestaAlSalir.SEGUIR_JUGANDO};
        enSwing(() -> {
            jugando = false;   // mientras está el diálogo, las teclas son del diálogo y no del juego
            // En el mismo orden que RespuestaAlSalir: el botón elegido es la respuesta de ese lugar.
            String[] opciones = {"Guardar y salir", "Salir sin guardar", "Seguir jugando"};
            int elegida = JOptionPane.showOptionDialog(ventana,
                    "¿Querés guardar la partida antes de salir?\nSi salís sin guardar, se pierde lo que jugaste.",
                    TITULO, JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
            if (elegida >= 0) {
                respuesta[0] = RespuestaAlSalir.values()[elegida];
            }
            jugando = true;
        });
        return respuesta[0];
    }

    /**
     * Al salir sin terminar no se llama a mostrarFin: se cierra acá la ventana,
     * porque si no queda abierta y el programa no termina.
     */
    private Comando salir(PartidaDeMazmorra partida) {
        cerrarVentana();
        return Comando.salir();
    }

    private void avisar(String texto) {
        enSwing(() -> {
            if (lateral != null) {
                lateral.avisar(texto);
            }
        });
    }

    /**
     * La primera vez arma la ventana con las tres pantallas en un CardLayout.
     * Se llama siempre desde el hilo de Swing.
     */
    private void abrirVentana() {
        if (ventana != null) {
            return;
        }
        tablero = new PanelDelTablero();
        lateral = new PanelLateral();
        JPanel juego = new JPanel(new BorderLayout());
        juego.setBackground(Estilo.FONDO);
        juego.add(tablero, BorderLayout.CENTER);
        juego.add(lateral, BorderLayout.EAST);

        pantallas = new JPanel(new CardLayout());
        pantallas.add(juego, JUEGO);

        ventana = new JFrame(TITULO);
        ventana.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        ventana.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                alCerrarLaVentana.run();
            }
        });
        ventana.setContentPane(pantallas);
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        ventana.setSize((int) (pantalla.width * PARTE_DE_LA_PANTALLA), (int) (pantalla.height * PARTE_DE_LA_PANTALLA));
        ventana.setLocationRelativeTo(null);
        // Las teclas se escuchan en toda la ventana, tenga el foco quien lo tenga.
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(evento -> {
            if (jugando && evento.getID() == KeyEvent.KEY_PRESSED) {
                teclas.offer(evento.getKeyCode() + (evento.isControlDown() ? CON_CTRL : 0));
                return true;
            }
            return false;
        });
        ventana.setVisible(true);
    }

    /**
     * Muestra una pantalla; si es nueva (inicio, mapa, fin), la agrega antes y saca
     * la que había con ese nombre. Si no se sacara, las viejas quedarían escondidas
     * en la ventana (y el mapa de niveles seguiría redibujándose aunque no se vea).
     */
    private void cambiarA(String nombre, JPanel nueva) {
        if (nueva != null) {
            JPanel vieja = pantallasPorNombre.put(nombre, nueva);
            if (vieja != null) {
                pantallas.remove(vieja);
            }
            pantallas.add(nueva, nombre);
        }
        ((CardLayout) pantallas.getLayout()).show(pantallas, nombre);
        pantallas.revalidate();
        pantallas.repaint();
    }

    private void cerrarVentana() {
        jugando = false;
        enSwing(() -> {
            if (ventana != null) {
                ventana.dispose();
            }
        });
    }

    /**
     * Corre algo en el hilo de Swing y espera a que termine. Si ya se está en
     * ese hilo (por ejemplo, un aviso desde una tecla), lo corre directamente.
     */
    private static void enSwing(Runnable tarea) {
        if (SwingUtilities.isEventDispatchThread()) {
            tarea.run();
            return;
        }
        try {
            SwingUtilities.invokeAndWait(tarea);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la ventana", e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Falló la ventana", e.getCause());
        }
    }

    /** Main se queda acá hasta que Swing ponga algo en la cola. */
    private static <T> T esperar(BlockingQueue<T> cola) {
        try {
            return cola.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la espera", e);
        }
    }
}
