package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;

/**
 * El mapa del modo carrera: los niveles unidos por un caminito en zigzag, dentro
 * de un marco de pergamino con adornos dorados.
 *
 * <ul>
 *   <li>Los <b>superados</b>: insignia dorada con una tilde y un puntito verde.</li>
 *   <li>El <b>actual</b>: insignia violeta con su número, un brillo que late y
 *       las esquinas verde lima de "elegido".</li>
 *   <li>Los <b>bloqueados</b>: insignia gris con un candado.</li>
 * </ul>
 *
 * <p>Arriba de cada grupo de niveles de la misma dificultad hay una cinta con su
 * nombre (gris si todavía no se llegó), y abajo una barra con el avance.</p>
 *
 * <p>Se dibuja a mano con {@link Graphics2D} y todo se calcula según el tamaño
 * del panel, así que se acomoda al agrandar la ventana.</p>
 */
class MapaDeNiveles extends JPanel {

    /** Cada cuánto se redibuja el brillo del nivel actual (milisegundos). */
    private static final int MILIS_POR_CUADRO = 40;
    private static final double AVANCE_DEL_BRILLO = 0.09;

    private static final Color CREMA = Adornos.CREMA;
    private static final Color MADERA_OSCURA = Adornos.MADERA_OSCURA;
    private static final Color ORO = Adornos.ORO;
    private static final Color GRIS = Adornos.GRIS;
    private static final Color GRIS_OSCURO = Adornos.GRIS_OSCURO;
    private static final Color CREMA_OSCURO = Adornos.CREMA_OSCURO;


    private final Carrera carrera;
    /** Hace latir el brillo del nivel actual; corre solo mientras el panel está en la ventana. */
    private final Timer latido;
    private double fase;

    /**
     * @param carrera la carrera, parada en el nivel que hay que mostrar como actual
     */
    MapaDeNiveles(Carrera carrera) {
        this.carrera = carrera;
        this.fase = 0;
        this.latido = new Timer(MILIS_POR_CUADRO, evento -> {
            fase += AVANCE_DEL_BRILLO;
            repaint();
        });
        setOpaque(false);
        setPreferredSize(new Dimension(1100, 470));
    }

    /**
     * Cómo se ve un nivel según dónde está la carrera. Cada estado sabe sus
     * colores, su ícono y su adorno, así el dibujo no pregunta en qué estado está.
     */
    enum EstadoDelNivel {
        SUPERADO(ORO, new Color(150, 104, 30), MADERA_OSCURA, CREMA) {
            @Override
            void dibujarIcono(Graphics2D g, double x, double y, double radio, int numero) {
                g.setColor(ORO);
                g.setStroke(new BasicStroke((float) (radio * 0.16), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D tilde = new Path2D.Double();
                tilde.moveTo(x - radio * 0.32, y + radio * 0.02);
                tilde.lineTo(x - radio * 0.07, y + radio * 0.28);
                tilde.lineTo(x + radio * 0.36, y - radio * 0.28);
                g.draw(tilde);
            }

            @Override
            void dibujarAdorno(Graphics2D g, double x, double y, double radio, double fase) {
                double punto = radio * 0.28;
                double px = x + radio * 0.78;
                double py = y - radio * 0.78;
                g.setColor(MADERA_OSCURA);
                g.fill(new Ellipse2D.Double(px - punto * 0.7, py - punto * 0.7, punto * 1.4, punto * 1.4));
                g.setColor(new Color(120, 220, 70));
                g.fill(new Ellipse2D.Double(px - punto / 2, py - punto / 2, punto, punto));
            }
        },
        ACTUAL(new Color(222, 96, 206), new Color(120, 40, 130), new Color(70, 22, 78), CREMA) {
            @Override
            void dibujarIcono(Graphics2D g, double x, double y, double radio, int numero) {
                g.setColor(new Color(0, 0, 0, 110));
                escribirCentrado(g, String.valueOf(numero), Font.BOLD, (float) (radio * 0.9), x + 2, y + 3);
                g.setColor(CREMA);
                escribirCentrado(g, String.valueOf(numero), Font.BOLD, (float) (radio * 0.9), x, y);
            }

            /** Un brillo violeta que late y las cuatro esquinas lima, que se abren y se cierran. */
            @Override
            void dibujarAdornoDeFondo(Graphics2D g, double x, double y, double radio, double fase) {
                double crecimiento = radio * (0.45 + 0.2 * Math.sin(fase));
                for (int capa = 4; capa >= 1; capa--) {
                    double r = radio + crecimiento * capa / 4;
                    g.setColor(new Color(230, 110, 220, 34));
                    g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
                }
            }

            @Override
            void dibujarAdorno(Graphics2D g, double x, double y, double radio, double fase) {
                double lado = radio * (1.5 + 0.06 * Math.sin(fase * 1.5));
                Adornos.dibujarEsquinasDeElegido(g, x - lado, y - lado, 2 * lado, 2 * lado, radio * 0.5,
                        (float) (radio * 0.16));
            }
        },
        BLOQUEADO(GRIS, GRIS_OSCURO, new Color(92, 88, 85), new Color(170, 164, 156)) {
            @Override
            void dibujarIcono(Graphics2D g, double x, double y, double radio, int numero) {
                Adornos.dibujarCandado(g, x, y, radio * 0.62, new Color(132, 128, 122), new Color(58, 55, 53));
            }
        };

        private final Color relleno;
        private final Color borde;
        private final Color centro;
        private final Color texto;

        EstadoDelNivel(Color relleno, Color borde, Color centro, Color texto) {
            this.relleno = relleno;
            this.borde = borde;
            this.centro = centro;
            this.texto = texto;
        }

        /**
         * @param indice el nivel que se dibuja (desde 0)
         * @param actual el nivel que se está por jugar (desde 0)
         */
        static EstadoDelNivel de(int indice, int actual) {
            if (indice < actual) {
                return SUPERADO;
            }
            return indice == actual ? ACTUAL : BLOQUEADO;
        }

        Color relleno() {
            return relleno;
        }

        Color borde() {
            return borde;
        }

        Color centro() {
            return centro;
        }

        Color texto() {
            return texto;
        }

        abstract void dibujarIcono(Graphics2D g, double x, double y, double radio, int numero);

        /** Lo que va debajo de la insignia (por ejemplo, un brillo). Por defecto, nada. */
        void dibujarAdornoDeFondo(Graphics2D g, double x, double y, double radio, double fase) {
        }

        /** Lo que va encima de la insignia. Por defecto, nada. */
        void dibujarAdorno(Graphics2D g, double x, double y, double radio, double fase) {
        }
    }

//METODOS DE SWING ----------------------------------------------------------------------------------------
    @Override
    public void addNotify() {
        super.addNotify();
        latido.start();
    }

    @Override
    public void removeNotify() {
        latido.stop();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        Graphics2D g = Adornos.suave(graficos);

        int ancho = getWidth();
        int alto = getHeight();
        List<Point2D> centros = centros(ancho, alto, carrera.cantidadDeNiveles());
        double radio = radio(ancho, carrera.cantidadDeNiveles());

        Adornos.dibujarPergamino(g, 0, 0, ancho, alto, CREMA);
        dibujarCintas(g, centros, radio, alto);
        dibujarCamino(g, centros, radio);
        for (int i = 0; i < centros.size(); i++) {
            dibujarNivel(g, i, centros.get(i), radio);
        }
        dibujarAvance(g, ancho, alto);
        g.dispose();
    }

//METODOS PARA LOS TESTS ----------------------------------------------------------------------------------
    /**
     * Dónde va el centro de cada nivel: repartidos a lo ancho y alternando
     * arriba y abajo, que es lo que arma el zigzag.
     */
    static List<Point2D> centros(int ancho, int alto, int cantidad) {
        List<Point2D> centros = new ArrayList<>();
        double margen = ancho * 0.09;
        double separacion = cantidad > 1 ? (ancho - 2 * margen) / (cantidad - 1) : 0;
        double arriba = alto * 0.40;
        double abajo = alto * 0.64;
        for (int i = 0; i < cantidad; i++) {
            double x = cantidad > 1 ? margen + i * separacion : ancho / 2.0;
            centros.add(new Point2D.Double(x, i % 2 == 0 ? arriba : abajo));
        }
        return centros;
    }

    static double radio(int ancho, int cantidad) {
        return Math.max(14, Math.min(40, ancho / (cantidad * 3.4)));
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Una cinta crema arriba de cada grupo de niveles seguidos con la misma
     * dificultad. Si a ese grupo todavía no se llegó, la cinta es gris.
     */
    private void dibujarCintas(Graphics2D g, List<Point2D> centros, double radio, int alto) {
        List<Dificultad> niveles = carrera.niveles();
        int desde = 0;
        while (desde < niveles.size()) {
            int hasta = desde;
            while (hasta + 1 < niveles.size() && niveles.get(hasta + 1) == niveles.get(desde)) {
                hasta++;
            }
            boolean bloqueada = desde > carrera.nivelActual();
            double centroX = (centros.get(desde).getX() + centros.get(hasta).getX()) / 2;
            double y = alto * 0.16;
            double ancho = Math.max(radio * 4, centros.get(hasta).getX() - centros.get(desde).getX() + radio * 1.6);
            double altoCinta = Math.max(26, radio * 0.9);
            Adornos.dibujarCinta(g, centroX, y, ancho, altoCinta, Adornos.nombre(niveles.get(desde)), bloqueada);
            desde = hasta + 1;
        }
    }

    /**
     * El caminito: una zanja oscura con una línea de puntos encima. Hasta el
     * nivel actual va dorado (lo ya recorrido).
     */
    private void dibujarCamino(Graphics2D g, List<Point2D> centros, double radio) {
        Stroke zanja = new BasicStroke((float) (radio * 0.62), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke huella = new BasicStroke((float) (radio * 0.38), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
        Stroke puntos = new BasicStroke((float) (radio * 0.12), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                1f, new float[]{0.1f, (float) (radio * 0.36)}, 0f);
        for (int i = 0; i + 1 < centros.size(); i++) {
            boolean recorrido = i + 1 <= carrera.nivelActual();
            Point2D a = centros.get(i);
            Point2D b = centros.get(i + 1);
            g.setStroke(zanja);
            g.setColor(new Color(30, 20, 12));
            g.drawLine((int) a.getX(), (int) a.getY(), (int) b.getX(), (int) b.getY());
            g.setStroke(huella);
            g.setColor(recorrido ? new Color(176, 132, 50) : new Color(92, 70, 48));
            g.drawLine((int) a.getX(), (int) a.getY(), (int) b.getX(), (int) b.getY());
            g.setStroke(puntos);
            g.setColor(recorrido ? CREMA : new Color(124, 100, 74));
            g.drawLine((int) a.getX(), (int) a.getY(), (int) b.getX(), (int) b.getY());
        }
    }

    private void dibujarNivel(Graphics2D g, int indice, Point2D centro, double radio) {
        EstadoDelNivel estado = EstadoDelNivel.de(indice, carrera.nivelActual());
        double x = centro.getX();
        double y = centro.getY();

        estado.dibujarAdornoDeFondo(g, x, y, radio, fase);

        g.setColor(new Color(0, 0, 0, 110));
        g.fill(insignia(x + 3, y + 6, radio * 1.15));
        g.setColor(estado.borde());
        g.fill(insignia(x, y, radio * 1.15));
        g.setPaint(new GradientPaint((float) x, (float) (y - radio), estado.relleno().brighter(),
                (float) x, (float) (y + radio), estado.relleno()));
        g.fill(insignia(x, y, radio));
        double hueco = radio * 0.66;
        g.setColor(estado.centro());
        g.fill(new Ellipse2D.Double(x - hueco, y - hueco, 2 * hueco, 2 * hueco));
        g.setColor(new Color(0, 0, 0, 60));
        g.setStroke(new BasicStroke((float) (radio * 0.07)));
        g.draw(new Ellipse2D.Double(x - hueco, y - hueco, 2 * hueco, 2 * hueco));

        estado.dibujarIcono(g, x, y, radio, indice + 1);
        estado.dibujarAdorno(g, x, y, radio, fase);

        dibujarEtiqueta(g, "Nivel " + (indice + 1), x, y + radio * 1.95, radio, estado);
    }

    /** La plaquita oscura con el número del nivel, debajo de la insignia. */
    private static void dibujarEtiqueta(Graphics2D g, String texto, double x, double y, double radio,
                                        EstadoDelNivel estado) {
        g.setFont(Estilo.letra(Font.BOLD, (float) Math.max(11, radio * 0.36)));
        FontMetrics medidas = g.getFontMetrics();
        double ancho = medidas.stringWidth(texto) + radio * 0.6;
        double alto = medidas.getHeight() + 4;
        RoundRectangle2D placa = new RoundRectangle2D.Double(x - ancho / 2, y - alto / 2, ancho, alto, alto, alto);
        g.setColor(new Color(28, 18, 10, 220));
        g.fill(placa);
        g.setColor(estado.borde());
        g.setStroke(new BasicStroke(2f));
        g.draw(placa);
        g.setColor(estado.texto());
        escribirCentrado(g, texto, Font.BOLD, (float) Math.max(11, radio * 0.36), x, y);
    }

    /** La barra de abajo: cuántos niveles de la carrera ya se superaron. */
    private void dibujarAvance(Graphics2D g, int ancho, int alto) {
        double x = ancho * 0.12;
        double largo = ancho * 0.76;
        double y = alto * 0.86;
        double grosor = 14;
        double avance = (double) carrera.nivelActual() / carrera.cantidadDeNiveles();
        g.setColor(new Color(26, 17, 10));
        g.fill(new RoundRectangle2D.Double(x, y, largo, grosor, grosor, grosor));
        if (avance > 0) {
            g.setPaint(new GradientPaint((float) x, 0, CREMA_OSCURO, (float) (x + largo), 0, ORO));
            g.fill(new RoundRectangle2D.Double(x + 2, y + 2, (largo - 4) * avance, grosor - 4, grosor, grosor));
        }
        g.setColor(CREMA_OSCURO);
        escribirCentrado(g, carrera.nivelActual() + " de " + carrera.cantidadDeNiveles() + " niveles superados",
                Font.BOLD, 13, ancho / 2.0, y + grosor + 14);
    }

    private static Shape insignia(double x, double y, double radio) {
        return Adornos.insignia(x, y, radio);
    }

    private static void escribirCentrado(Graphics2D g, String texto, int estilo, float tamanio, double x, double y) {
        Adornos.escribirCentrado(g, texto, estilo, tamanio, x, y);
    }
}
