package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.EnumMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;

/**
 * El estilo "pergamino y madera" de las pantallas de la ventana (inicio, mapa de
 * niveles y fin), en un solo lugar: colores, el marco, las cintas, el cartel del
 * título y los botones. Todo se dibuja a mano con {@link Graphics2D}.
 */
final class Adornos {

    static final Color CREMA = new Color(244, 230, 192);
    static final Color CREMA_OSCURO = new Color(208, 184, 134);
    static final Color MADERA = new Color(78, 55, 33);
    static final Color MADERA_OSCURA = new Color(48, 33, 20);
    static final Color MADERA_NEGRA = new Color(30, 20, 12);
    static final Color ORO = new Color(226, 180, 74);
    static final Color TITULO = new Color(240, 212, 140);
    static final Color LIMA = new Color(178, 222, 44);
    static final Color LIMA_OSCURO = new Color(84, 122, 18);
    static final Color GRIS = new Color(124, 120, 116);
    static final Color GRIS_OSCURO = new Color(72, 68, 66);

    private static final Map<Dificultad, String> NOMBRES = new EnumMap<>(Map.of(
            Dificultad.FACIL, "Fácil", Dificultad.MEDIO, "Medio", Dificultad.DIFICIL, "Difícil"));
    private static final Map<Dificultad, Color> COLORES = new EnumMap<>(Map.of(
            Dificultad.FACIL, new Color(96, 170, 230),
            Dificultad.MEDIO, new Color(236, 150, 60),
            Dificultad.DIFICIL, new Color(229, 83, 75)));

    /** Cuánto ocupa el borde del pergamino hacia adentro (para dejar lugar al contenido). */
    static final int GROSOR_DEL_MARCO = 34;

    private Adornos() {
    }

    /** @return "Fácil", "Medio" o "Difícil" */
    static String nombre(Dificultad dificultad) {
        return NOMBRES.get(dificultad);
    }

    /** @return celeste, naranja o rojo */
    static Color color(Dificultad dificultad) {
        return COLORES.get(dificultad);
    }

//DIBUJOS -------------------------------------------------------------------------------------------------
    static Graphics2D suave(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g;
    }

    /** El fondo de las pantallas: oscuro, un poco más claro en el centro. */
    static void dibujarFondo(Graphics2D g, int ancho, int alto) {
        float radio = Math.max(ancho, alto) * 0.7f;
        g.setPaint(new RadialGradientPaint(ancho / 2f, alto / 2f, Math.max(1, radio), new float[]{0f, 1f},
                new Color[]{new Color(46, 40, 30), new Color(14, 12, 10)}));
        g.fillRect(0, 0, ancho, alto);
    }

    /**
     * El pergamino: borde grueso (crema, o del color que se pida), madera adentro,
     * un filete dorado y adornos en las esquinas.
     */
    static void dibujarPergamino(Graphics2D g, double x, double y, double ancho, double alto, Color borde) {
        double m = 6;
        double curva = 46;
        g.setColor(new Color(0, 0, 0, 120));
        g.fill(new RoundRectangle2D.Double(x + m + 4, y + m + 8, ancho - 2 * m, alto - 2 * m, curva, curva));
        g.setColor(borde);
        g.fill(new RoundRectangle2D.Double(x + m, y + m, ancho - 2 * m, alto - 2 * m, curva, curva));
        double muesca = 16;
        g.fill(new Ellipse2D.Double(x + ancho / 2 - muesca, y + m - muesca * 0.6, 2 * muesca, 2 * muesca));
        g.fill(new Ellipse2D.Double(x + ancho / 2 - muesca, y + alto - m - muesca * 1.4, 2 * muesca, 2 * muesca));

        double grosor = 13;
        RoundRectangle2D adentro = new RoundRectangle2D.Double(x + m + grosor, y + m + grosor,
                ancho - 2 * (m + grosor), alto - 2 * (m + grosor), curva * 0.6, curva * 0.6);
        g.setPaint(new GradientPaint(0, (float) y, MADERA, 0, (float) (y + alto), MADERA_OSCURA));
        g.fill(adentro);
        g.setColor(new Color(0, 0, 0, 70));
        g.setStroke(new BasicStroke(4));
        g.draw(adentro);

        double filete = m + grosor + 12;
        g.setColor(conAlfa(ORO, 90));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new RoundRectangle2D.Double(x + filete, y + filete, ancho - 2 * filete, alto - 2 * filete, 22, 22));

        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sy = -1; sy <= 1; sy += 2) {
                double cx = sx < 0 ? x + filete + 18 : x + ancho - filete - 18;
                double cy = sy < 0 ? y + filete + 18 : y + alto - filete - 18;
                dibujarRulo(g, cx, cy, -sx, -sy);
            }
        }
    }

    /** Un adorno de esquina: dos líneas en escuadra, un rulo cuadrado y un rombito. */
    private static void dibujarRulo(Graphics2D g, double x, double y, int haciaX, int haciaY) {
        g.setColor(conAlfa(ORO, 150));
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D escuadra = new Path2D.Double();
        escuadra.moveTo(x + haciaX * 70, y);
        escuadra.lineTo(x, y);
        escuadra.lineTo(x, y + haciaY * 50);
        g.draw(escuadra);
        Path2D rulo = new Path2D.Double();
        rulo.moveTo(x + haciaX * 12, y + haciaY * 12);
        rulo.lineTo(x + haciaX * 34, y + haciaY * 12);
        rulo.lineTo(x + haciaX * 34, y + haciaY * 24);
        rulo.lineTo(x + haciaX * 22, y + haciaY * 24);
        g.draw(rulo);
        g.fill(rombo(x + haciaX * 86, y, 5));
    }

    /** Una cinta con las puntas recortadas y un texto en el medio. Gris si está bloqueada. */
    static void dibujarCinta(Graphics2D g, double x, double y, double ancho, double alto, String texto,
                             boolean bloqueada) {
        double pico = alto * 0.35;
        Path2D cinta = new Path2D.Double();
        cinta.moveTo(x - ancho / 2, y - alto / 2);
        cinta.lineTo(x + ancho / 2, y - alto / 2);
        cinta.lineTo(x + ancho / 2 - pico, y);
        cinta.lineTo(x + ancho / 2, y + alto / 2);
        cinta.lineTo(x - ancho / 2, y + alto / 2);
        cinta.lineTo(x - ancho / 2 + pico, y);
        cinta.closePath();
        g.setColor(new Color(0, 0, 0, 100));
        g.translate(2, 4);
        g.fill(cinta);
        g.translate(-2, -4);
        g.setColor(bloqueada ? new Color(150, 146, 140) : CREMA);
        g.fill(cinta);
        g.setColor(bloqueada ? GRIS_OSCURO : CREMA_OSCURO);
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(cinta);
        g.setColor(bloqueada ? GRIS_OSCURO : MADERA_OSCURA);
        escribirCentrado(g, texto, Font.BOLD, (float) (alto * 0.6), x, y);
    }

    /** Las cuatro esquinas verde lima que marcan lo elegido, alrededor de un rectángulo. */
    static void dibujarEsquinasDeElegido(Graphics2D g, double x, double y, double ancho, double alto, double brazo,
                                         float grosor) {
        g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int sx = 0; sx <= 1; sx++) {
            for (int sy = 0; sy <= 1; sy++) {
                double cx = x + sx * ancho;
                double cy = y + sy * alto;
                double dx = sx == 0 ? brazo : -brazo;
                double dy = sy == 0 ? brazo : -brazo;
                Path2D esquina = new Path2D.Double();
                esquina.moveTo(cx, cy + dy);
                esquina.lineTo(cx, cy);
                esquina.lineTo(cx + dx, cy);
                g.setColor(new Color(60, 80, 10));
                g.translate(1.5, 2);
                g.draw(esquina);
                g.translate(-1.5, -2);
                g.setColor(LIMA);
                g.draw(esquina);
            }
        }
    }

    /** Una insignia festoneada (un círculo con lóbulos, como una flor o un sello). */
    static Shape insignia(double x, double y, double radio) {
        int lobulos = 10;
        int puntos = 120;
        Path2D forma = new Path2D.Double();
        for (int i = 0; i <= puntos; i++) {
            double angulo = 2 * Math.PI * i / puntos;
            double r = radio * (1 + 0.075 * Math.cos(lobulos * angulo));
            double px = x + r * Math.cos(angulo);
            double py = y + r * Math.sin(angulo);
            if (i == 0) {
                forma.moveTo(px, py);
            } else {
                forma.lineTo(px, py);
            }
        }
        forma.closePath();
        return forma;
    }

    static Shape rombo(double x, double y, double radio) {
        Path2D rombo = new Path2D.Double();
        rombo.moveTo(x, y - radio);
        rombo.lineTo(x + radio, y);
        rombo.lineTo(x, y + radio);
        rombo.lineTo(x - radio, y);
        rombo.closePath();
        return rombo;
    }

    /** Un candado: arco arriba, cuerpo redondeado y el ojo de la cerradura. */
    static void dibujarCandado(Graphics2D g, double x, double y, double tamanio, Color color, Color hueco) {
        double ancho = tamanio;
        double alto = tamanio * 0.74;
        g.setStroke(new BasicStroke((float) (tamanio * 0.19)));
        g.setColor(color);
        g.drawArc((int) (x - ancho * 0.32), (int) (y - alto * 1.2), (int) (ancho * 0.64), (int) (alto * 1.3), 0, 180);
        g.fill(new RoundRectangle2D.Double(x - ancho / 2, y - alto * 0.5, ancho, alto, tamanio * 0.3, tamanio * 0.3));
        g.setColor(hueco);
        double ojo = tamanio * 0.22;
        g.fill(new Ellipse2D.Double(x - ojo / 2, y - alto * 0.3, ojo, ojo));
        g.fill(new RoundRectangle2D.Double(x - ojo * 0.2, y - alto * 0.1, ojo * 0.4, alto * 0.38, 2, 2));
    }

    static void escribirCentrado(Graphics2D g, String texto, int estilo, float tamanio, double x, double y) {
        g.setFont(Estilo.letra(estilo, tamanio));
        FontMetrics medidas = g.getFontMetrics();
        int ancho = medidas.stringWidth(texto);
        int subida = (medidas.getAscent() - medidas.getDescent()) / 2;
        g.drawString(texto, (int) (x - ancho / 2.0), (int) (y + subida));
    }

    /** Un texto con una sombra corrida, para que se lea sobre fondos claros u oscuros. */
    static void escribirConSombra(Graphics2D g, String texto, int x, int y, Color color, Color sombra) {
        g.setColor(sombra);
        g.drawString(texto, x + 1, y + 2);
        g.setColor(color);
        g.drawString(texto, x, y);
    }

    static Color conAlfa(Color color, int alfa) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alfa);
    }

//COMPONENTES ---------------------------------------------------------------------------------------------
    /** Una pantalla con el fondo oscuro de las demás. */
    static class Pantalla extends JPanel {

        Pantalla(LayoutManager layout) {
            super(layout);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = suave(graficos);
            dibujarFondo(g, getWidth(), getHeight());
            g.dispose();
        }
    }

    /**
     * Un panel con el marco de pergamino detrás de lo que tiene adentro y, si se
     * le da un título, una cinta arriba.
     */
    static class Pergamino extends JPanel {

        private final String titulo;
        private final Color borde;

        /**
         * @param titulo el texto de la cinta de arriba, o null para no poner cinta
         */
        Pergamino(LayoutManager layout, String titulo) {
            this(layout, titulo, CREMA);
        }

        Pergamino(LayoutManager layout, String titulo, Color borde) {
            super(layout);
            this.titulo = titulo;
            this.borde = borde;
            setOpaque(false);
            int arriba = titulo == null ? GROSOR_DEL_MARCO + 8 : GROSOR_DEL_MARCO + 62;
            setBorder(BorderFactory.createEmptyBorder(arriba, GROSOR_DEL_MARCO + 12,
                    GROSOR_DEL_MARCO + 10, GROSOR_DEL_MARCO + 12));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = suave(graficos);
            dibujarPergamino(g, 0, 0, getWidth(), getHeight(), borde);
            if (titulo != null) {
                double ancho = Math.min(getWidth() * 0.7, g.getFontMetrics(Estilo.letra(Font.BOLD, 22))
                        .stringWidth(titulo) + 110);
                dibujarCinta(g, getWidth() / 2.0, GROSOR_DEL_MARCO + 20, ancho, 38, titulo, false);
            }
            g.dispose();
        }
    }

    /** El título en un cartel oscuro y redondeado, con letras doradas. */
    static final class Cartel extends JComponent {

        private final String texto;
        private final Font letra;

        Cartel(String texto, float tamanio) {
            this.texto = texto;
            this.letra = Estilo.letra(Font.BOLD, tamanio);
            setAlignmentX(Component.CENTER_ALIGNMENT);
            int ancho = getFontMetrics(letra).stringWidth(texto) + (int) (tamanio * 3);
            int alto = (int) (tamanio * 1.75);
            setPreferredSize(new Dimension(ancho, alto));
            setMaximumSize(new Dimension(ancho, alto));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = suave(graficos);
            g.setColor(new Color(0, 0, 0, 150));
            g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));
            g.setFont(letra);
            FontMetrics medidas = g.getFontMetrics();
            int x = (getWidth() - medidas.stringWidth(texto)) / 2;
            int y = (getHeight() + medidas.getAscent() - medidas.getDescent()) / 2;
            escribirConSombra(g, texto, x, y, TITULO, new Color(60, 40, 10));
            g.dispose();
        }
    }

    /** Un botón grande, redondeado y con relieve. Se aclara con el mouse y se pone gris si está deshabilitado. */
    static final class Boton extends JButton {

        private final Color claro;
        private final Color oscuro;
        private final Color letras;
        private final Color sombraDeLetras;

        private Boton(String texto, float tamanio, Color claro, Color oscuro, Color letras, Color sombraDeLetras) {
            super(texto);
            this.claro = claro;
            this.oscuro = oscuro;
            this.letras = letras;
            this.sombraDeLetras = sombraDeLetras;
            Font letra = Estilo.letra(Font.BOLD, tamanio);
            setFont(letra);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setMargin(new Insets(0, 0, 0, 0));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(getFontMetrics(letra).stringWidth(texto) + (int) (tamanio * 3.4),
                    (int) (tamanio * 2.5)));
        }

        /** El botón principal ("Jugar"): verde lima con letras blancas. */
        static Boton verde(String texto, float tamanio) {
            return new Boton(texto, tamanio, LIMA, LIMA_OSCURO, Color.WHITE, new Color(50, 72, 8));
        }

        /** Un botón secundario: crema con borde dorado y letras de madera. */
        static Boton crema(String texto, float tamanio) {
            return new Boton(texto, tamanio, new Color(226, 208, 158), new Color(150, 112, 48), MADERA_OSCURA,
                    new Color(255, 245, 215));
        }

        /** Para la carrera: violeta, como el nivel actual del mapa. */
        static Boton violeta(String texto, float tamanio) {
            return new Boton(texto, tamanio, new Color(214, 92, 200), new Color(96, 30, 104), Color.WHITE,
                    new Color(70, 20, 76));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = suave(graficos);
            double ancho = getWidth() - 6;
            double alto = getHeight() - 8;
            Color cara = !isEnabled() ? GRIS : getModel().isRollover() ? claro.brighter() : claro;
            Color marco = isEnabled() ? oscuro : GRIS_OSCURO;
            double hundido = getModel().isPressed() ? 2 : 0;
            g.setColor(new Color(0, 0, 0, 120));
            g.fill(new RoundRectangle2D.Double(4, 7, ancho, alto, 18, 18));
            g.translate(0, hundido);
            g.setColor(marco);
            g.fill(new RoundRectangle2D.Double(1, 1, ancho, alto, 18, 18));
            g.setColor(cara);
            g.fill(new RoundRectangle2D.Double(5, 5, ancho - 8, alto - 8, 12, 12));
            g.setColor(new Color(255, 255, 255, 60));
            g.fill(new RoundRectangle2D.Double(9, 8, ancho - 16, alto * 0.32, 10, 10));
            g.setColor(new Color(255, 255, 255, 90));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(new RoundRectangle2D.Double(5, 5, ancho - 8, alto - 8, 12, 12));

            g.setFont(getFont());
            FontMetrics medidas = g.getFontMetrics();
            String texto = getText();
            int x = (int) ((ancho + 2 - medidas.stringWidth(texto)) / 2);
            int y = (int) ((alto + 2 + medidas.getAscent() - medidas.getDescent()) / 2);
            escribirConSombra(g, texto, x, y, isEnabled() ? letras : new Color(200, 196, 190),
                    isEnabled() ? sombraDeLetras : GRIS_OSCURO);
            g.dispose();
        }
    }
}
