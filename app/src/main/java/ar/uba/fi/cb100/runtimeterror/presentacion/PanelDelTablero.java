package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.swing.JPanel;
import javax.swing.Timer;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;

/**
 * Dibuja el plano actual: el terreno, los cofres, los monstruos (con la marca
 * de dormido) y el héroe (con el aura del escudo), en ese orden.
 *
 * <p><b>Tamaño:</b> cada celda mide lo que entra en el panel (el lado más chico
 * manda), así que lo que se ve siempre ocupa todo el lugar y crece con la ventana.</p>
 *
 * <p><b>Zoom:</b> en vez de todo el plano se ve una ventana cuadrada con el héroe
 * en el medio. Se ve siempre la misma parte del plano: en Fácil (25 × 40) son
 * 11 × 11 celdas, y en Medio y Difícil (15 × 20), 5 × 5 (ver {@link #ladoDelZoom}).
 * Cerca de un borde la ventana no se sale del plano: el héroe queda corrido.
 * La ventana sigue al héroe mientras se desliza, así que también se mueve suave.
 * Cuándo hay zoom lo decide la vista, con un {@link ModoDeZoom}.</p>
 *
 * <p>Usa los sprites de imagenes/png_64, leídos una sola vez. Si falta alguno,
 * esa celda se pinta con su color plano.</p>
 *
 * <p><b>Movimiento fluido:</b> cuando el héroe o un monstruo avanza una celda, no
 * salta: durante {@link #DURACION_DEL_PASO_MS} se dibuja en posiciones intermedias
 * (un {@link Timer} de Swing repinta unas 60 veces por segundo). Si se movió más
 * de una celda (volvió a su lugar, cambió de plano) aparece directamente.</p>
 */
class PanelDelTablero extends JPanel {

    /** Cómo se ve cada terreno: su sprite y su color plano (los mismos de VistaBmp). */
    private record Terreno(String archivo, Color color) { }

    private static final Map<Character, Terreno> TERRENOS = Map.of(
            '#', new Terreno("pared.png", new Color(67, 62, 86)),
            '.', new Terreno("piso.png", new Color(43, 35, 33)),
            '~', new Terreno("agua.png", new Color(31, 101, 133)),
            '^', new Terreno("lava.png", new Color(232, 101, 26)),
            'S', new Terreno("salida.png", new Color(47, 168, 100)),
            'H', new Terreno("escalera.png", new Color(160, 140, 216)),
            'P', new Terreno("pasillo.png", new Color(94, 58, 28)),
            'X', new Terreno("pasillo_cerrado.png", new Color(60, 40, 24)));
    private static final Terreno TERRENO_DESCONOCIDO = TERRENOS.get('.');

    private static final Color COLOR_COFRE = new Color(217, 166, 58);
    private static final Color COLOR_HEROE = new Color(220, 230, 245);
    private static final Color COLOR_MONSTRUO = new Color(198, 40, 40);
    private static final Color COLOR_DORMIDO = new Color(207, 227, 255);
    private static final Color COLOR_ESCUDO = new Color(106, 160, 255);

    /** Cuánto dura el deslizamiento de una celda a la otra. */
    static final int DURACION_DEL_PASO_MS = 100;
    /** Cada cuánto se repinta mientras dura (unas 60 veces por segundo). */
    private static final int CUADRO_MS = 15;
    /**
     * Qué parte del plano se ve con el zoom: {@value #CELDAS_CON_ZOOM} celdas de cada
     * {@value #CELDAS_DEL_LADO_LARGO} del lado largo (11 de las 40 columnas de Fácil).
     */
    static final int CELDAS_CON_ZOOM = 11;
    static final int CELDAS_DEL_LADO_LARGO = 40;
    /** Lo mínimo que se ve con zoom: el héroe y una celda alrededor. */
    private static final int LADO_MINIMO_DEL_ZOOM = 3;

    /**
     * Algo que va encima del terreno: con qué sprite (o color, si falta) y dónde.
     * @param quien un nombre que sigue siendo el mismo en el paso siguiente ("heroe",
     *              "monstruo-2"): así se sabe desde dónde se movió. Las marcas (dormido,
     *              escudo) usan el de su dueño, para moverse con él.
     */
    record Dibujo(String quien, String archivo, Color color, int fila, int columna) { }

    /**
     * Lo que hay que pintar en un paso, ya copiado del plano.
     * @param plano  qué plano es ("tablero-piso"): si cambia, no se anima nada
     * @param grilla el símbolo de cada celda, una fila por String
     */
    record Instantanea(String plano, String[] grilla, List<Dibujo> dibujos) { }

    private final Map<String, Optional<BufferedImage>> imagenes = new HashMap<>();
    private Instantanea instantanea;
    /** Desde dónde viene cada uno que se está moviendo ({fila, columna}, con decimales). */
    private Map<String, double[]> desde = new HashMap<>();
    private long inicioDelPaso;
    private final Timer animacion;
    private boolean conZoom;

    PanelDelTablero() {
        setBackground(Estilo.FONDO);
        animacion = new Timer(CUADRO_MS, evento -> {
            repaint();
            if (progreso() >= 1) {
                ((Timer) evento.getSource()).stop();
            }
        });
    }

    /**
     * Muestra un paso nuevo. Los que avanzaron una celda se deslizan desde donde
     * se los estaba viendo (aunque el paso anterior no haya terminado de animarse).
     * Se llama desde el hilo de Swing.
     */
    void mostrar(Instantanea nueva) {
        Map<String, double[]> dondeSeVen = posicionesQueSeVen();
        boolean mismoPlano = instantanea != null && instantanea.plano().equals(nueva.plano());
        Map<String, double[]> nuevoDesde = new HashMap<>();
        for (Dibujo dibujo : nueva.dibujos()) {
            double[] antes = dondeSeVen.get(dibujo.quien());
            if (mismoPlano && antes != null && seMovioUnPaso(antes, dibujo)) {
                nuevoDesde.put(dibujo.quien(), antes);
            }
        }
        this.desde = nuevoDesde;
        this.instantanea = nueva;
        this.inicioDelPaso = System.currentTimeMillis();
        if (!desde.isEmpty()) {
            animacion.restart();
        }
        repaint();
    }

    /** Prende o apaga el zoom. Se llama desde el hilo de Swing. */
    void ponerZoom(boolean conZoom) {
        if (this.conZoom != conZoom) {
            this.conZoom = conZoom;
            repaint();
        }
    }

    boolean tieneZoom() {
        return conZoom;
    }

    /**
     * Cuántas celdas por lado se ven con el zoom en un plano de ese tamaño: la misma
     * parte del lado largo en todos los planos, bajando al impar (así el héroe queda
     * en el medio). Fácil (25 × 40): 11. Medio y Difícil (15 × 20): 5,5 → 5.
     */
    static int ladoDelZoom(int filas, int columnas) {
        int lado = Math.max(filas, columnas) * CELDAS_CON_ZOOM / CELDAS_DEL_LADO_LARGO;
        if (lado % 2 == 0) {
            lado--;
        }
        return Math.max(LADO_MINIMO_DEL_ZOOM, lado);
    }

    /**
     * Dónde empieza la ventana que se ve, en una dirección (filas o columnas, desde 0):
     * con el centro en el medio, pero sin salirse del plano.
     *
     * @param centro   dónde está el héroe (desde 0; con decimales si se está moviendo)
     * @param visibles cuántas celdas entran en la ventana
     * @param total    cuántas tiene el plano en esa dirección
     */
    static double inicioDeLaVentana(double centro, int visibles, int total) {
        double inicio = centro - (visibles - 1) / 2.0;
        return Math.max(0, Math.min(inicio, total - visibles));
    }

    /**
     * Cuánto avanzó la animación del paso: de 0 a 1, suavizado (arranca y frena despacio).
     */
    private double progreso() {
        double t = Math.min(1, (System.currentTimeMillis() - inicioDelPaso) / (double) DURACION_DEL_PASO_MS);
        return t * t * (3 - 2 * t);
    }

    /** Dónde se está viendo ahora cada uno ({fila, columna}), con la animación a mitad. */
    private Map<String, double[]> posicionesQueSeVen() {
        Map<String, double[]> posiciones = new HashMap<>();
        if (instantanea != null) {
            for (Dibujo dibujo : instantanea.dibujos()) {
                posiciones.put(dibujo.quien(), dondeSeVe(dibujo));
            }
        }
        return posiciones;
    }

    /**
     * La posición entre la de antes y la de ahora, según el progreso:
     * {@code antes + (ahora - antes) × progreso}.
     */
    double[] dondeSeVe(Dibujo dibujo) {
        double[] antes = desde.get(dibujo.quien());
        if (antes == null) {
            return new double[]{dibujo.fila(), dibujo.columna()};
        }
        double t = progreso();
        return new double[]{antes[0] + (dibujo.fila() - antes[0]) * t,
                antes[1] + (dibujo.columna() - antes[1]) * t};
    }

    /** Solo se anima un paso a una celda vecina; si saltó más lejos, aparece directamente. */
    private static boolean seMovioUnPaso(double[] antes, Dibujo dibujo) {
        double distancia = Math.abs(dibujo.fila() - antes[0]) + Math.abs(dibujo.columna() - antes[1]);
        return distancia > 0 && distancia <= 1.5;
    }

    /**
     * Copia del plano lo que hay que dibujar. Se llama desde el hilo del juego.
     */
    static Instantanea instantaneaDe(Plano plano, Heroe heroe, Posicion posicionDelHeroe) {
        String[] grilla = new String[plano.getFilas()];
        List<Dibujo> dibujos = new ArrayList<>();
        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            StringBuilder linea = new StringBuilder();
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                linea.append(plano.celdaEn(posicion).simbolo());
                if (plano.cofres().en(posicion) != null) {
                    dibujos.add(new Dibujo("cofre-" + fila + "-" + columna, "cofre.png", COLOR_COFRE, fila, columna));
                }
            }
            grilla[fila - 1] = linea.toString();
        }
        // Cada monstruo usa el sprite de su tipo (CAZADOR → cazador.png): no se pregunta su clase.
        // Cada monstruo se llama por su lugar en la lista del plano, que no cambia durante la partida.
        List<Monstruo> monstruos = plano.monstruos().todos();
        for (int i = 0; i < monstruos.size(); i++) {
            Monstruo monstruo = monstruos.get(i);
            String quien = "monstruo-" + i;
            Posicion posicion = plano.monstruos().posicionDe(monstruo);
            dibujos.add(new Dibujo(quien, monstruo.tipo().toLowerCase() + ".png", COLOR_MONSTRUO,
                    posicion.fila(), posicion.columna()));
            if (monstruo.estaDormido()) {
                dibujos.add(new Dibujo(quien, "dormido.png", COLOR_DORMIDO, posicion.fila(), posicion.columna()));
            }
        }
        dibujos.add(new Dibujo("heroe", "heroe.png", COLOR_HEROE, posicionDelHeroe.fila(), posicionDelHeroe.columna()));
        if (tieneEscudo(heroe)) {
            dibujos.add(new Dibujo("heroe", "escudo_activo.png", COLOR_ESCUDO, posicionDelHeroe.fila(),
                    posicionDelHeroe.columna()));
        }
        return new Instantanea(plano.getTablero() + "-" + plano.getPiso(), grilla, dibujos);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Instantanea actual = instantanea;
        if (actual == null || actual.grilla().length == 0) {
            return;
        }
        int filas = actual.grilla().length;
        int columnas = actual.grilla()[0].length();
        // Sin zoom se ve todo el plano; con zoom, una ventana alrededor del héroe.
        int lado = ladoDelZoom(filas, columnas);
        int filasQueSeVen = conZoom ? Math.min(lado, filas) : filas;
        int columnasQueSeVen = conZoom ? Math.min(lado, columnas) : columnas;
        double[] heroe = dondeSeVeElHeroe(actual);
        double primeraFila = inicioDeLaVentana(heroe[0] - 1, filasQueSeVen, filas);
        double primeraColumna = inicioDeLaVentana(heroe[1] - 1, columnasQueSeVen, columnas);
        int celda = Math.max(1, Math.min(getWidth() / columnasQueSeVen, getHeight() / filasQueSeVen));
        int anchoQueSeVe = celda * columnasQueSeVen;
        int altoQueSeVe = celda * filasQueSeVen;
        int xVentana = (getWidth() - anchoQueSeVe) / 2;
        int yVentana = (getHeight() - altoQueSeVe) / 2;
        // Se dibuja todo el plano corrido, y el recorte deja ver solo la ventana.
        int x0 = xVentana - (int) Math.round(primeraColumna * celda);
        int y0 = yVentana - (int) Math.round(primeraFila * celda);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.clipRect(xVentana, yVentana, anchoQueSeVe, altoQueSeVe);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int fila = 0; fila < filas; fila++) {
            String linea = actual.grilla()[fila];
            for (int columna = 0; columna < linea.length(); columna++) {
                Terreno terreno = TERRENOS.getOrDefault(linea.charAt(columna), TERRENO_DESCONOCIDO);
                pintar(g2, terreno.archivo(), terreno.color(), x0 + columna * celda, y0 + fila * celda, celda, false);
            }
        }
        for (Dibujo dibujo : actual.dibujos()) {
            double[] seVe = dondeSeVe(dibujo);   // a mitad de camino si se está moviendo
            pintar(g2, dibujo.archivo(), dibujo.color(), x0 + (int) Math.round((seVe[1] - 1) * celda),
                    y0 + (int) Math.round((seVe[0] - 1) * celda), celda, true);
        }
        g2.dispose();
    }

    /** Dónde se ve el héroe ahora ({fila, columna}, desde 1), a mitad de camino si se mueve. */
    private double[] dondeSeVeElHeroe(Instantanea actual) {
        for (Dibujo dibujo : actual.dibujos()) {
            if (dibujo.quien().equals("heroe")) {
                return dondeSeVe(dibujo);
            }
        }
        return new double[]{1, 1};
    }

    /**
     * Con el sprite si está. Si no: el terreno, un cuadrado de su color; lo de
     * encima, un círculo de su color con la inicial del archivo.
     */
    private void pintar(Graphics2D g, String archivo, Color color, int x, int y, int celda, boolean encima) {
        Optional<BufferedImage> imagen = imagenes.computeIfAbsent(archivo,
                nombre -> Optional.ofNullable(Sprites.leer(Sprites.PNG_64, nombre)));
        if (imagen.isPresent()) {
            g.drawImage(imagen.get(), x, y, celda, celda, null);
            return;
        }
        g.setColor(color);
        if (!encima) {
            g.fillRect(x, y, celda, celda);
            return;
        }
        int margen = Math.max(1, celda / 8);
        g.fillOval(x + margen, y + margen, celda - 2 * margen, celda - 2 * margen);
        g.setColor(Estilo.FONDO);
        g.setFont(Estilo.letra(Font.BOLD, celda * 0.5f));
        String inicial = archivo.substring(0, 1).toUpperCase();
        int ancho = g.getFontMetrics().stringWidth(inicial);
        g.drawString(inicial, x + (celda - ancho) / 2, y + celda * 2 / 3);
    }

    /**
     * Se pregunta a los efectos qué hacen, no qué clase son: cualquier efecto
     * que absorba el próximo golpe se muestra como escudo.
     */
    private static boolean tieneEscudo(Heroe heroe) {
        for (Efecto efecto : heroe.getEfectos()) {
            if (efecto.absorbeGolpe()) {
                return true;
            }
        }
        return false;
    }
}
