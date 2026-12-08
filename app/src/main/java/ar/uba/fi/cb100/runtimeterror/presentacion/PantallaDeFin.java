package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RadialGradientPaint;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;

/**
 * La última pantalla: un estandarte con "¡Ganaste!" o "Perdiste", cómo se
 * calculó el puntaje y el ranking.
 */
class PantallaDeFin extends Adornos.Pantalla {

    /**
     * @param gano      si ganó (la partida, o toda la carrera): el estandarte es verde y dorado, o rojo y naranja
     * @param titulo    por ejemplo "¡Ganaste!" o "¡Ganaste la carrera!"
     * @param subtitulo la explicación de abajo
     * @param alElegir  qué hacer con el botón que se toque: volver al inicio, reintentar o cerrar
     */
    PantallaDeFin(boolean gano, String titulo, String subtitulo, Puntaje puntaje,
                  List<EntradaDeRanking> ranking, Consumer<AlTerminar> alElegir) {
        super(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(16, 48, 24, 48));

        JPanel arriba = new JPanel();
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.setOpaque(false);
        arriba.add(gano ? Estandarte.victoria(titulo) : Estandarte.derrota(titulo));
        JLabel explicacion = Estilo.etiqueta(subtitulo, Font.PLAIN, 19, Adornos.CREMA);
        explicacion.setAlignmentX(Component.CENTER_ALIGNMENT);
        arriba.add(explicacion);
        add(arriba, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridLayout(1, 2, 28, 0));
        centro.setOpaque(false);
        centro.add(resumen(puntaje));
        centro.add(TablaDeRanking.crear(ranking));
        add(centro, BorderLayout.CENTER);

        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        abajo.setOpaque(false);
        abajo.add(boton(Adornos.Boton.crema("Volver al inicio", 22), AlTerminar.VOLVER_AL_INICIO, alElegir));
        abajo.add(boton(Adornos.Boton.verde("Reintentar", 22), AlTerminar.REINTENTAR, alElegir));
        abajo.add(boton(Adornos.Boton.crema("Cerrar", 22), AlTerminar.CERRAR, alElegir));
        add(abajo, BorderLayout.SOUTH);
    }

    /** Cada botón avisa su elección; así no hace falta preguntar cuál se tocó. */
    private static JButton boton(JButton boton, AlTerminar eleccion, Consumer<AlTerminar> alElegir) {
        boton.addActionListener(evento -> alElegir.accept(eleccion));
        return boton;
    }

    /** El pergamino del puntaje: cofres, energía y pasos, y el total abajo. */
    private static JComponent resumen(Puntaje puntaje) {
        Adornos.Pergamino pergamino = new Adornos.Pergamino(new BorderLayout(0, 18), "Tu puntaje");
        JPanel filas = new JPanel(new GridLayout(0, 1, 0, 10));
        filas.setOpaque(false);
        filas.add(new Linea("Cofres", puntaje.cofresAbiertos() + " × 100", "+" + puntaje.cofresAbiertos() * 100,
                Adornos.ORO));
        filas.add(new Linea("Energía", puntaje.energiaRestante() + " × 2", "+" + puntaje.energiaRestante() * 2,
                Estilo.VERDE));
        filas.add(new Linea("Pasos", String.valueOf(puntaje.pasos()), "no restan", Adornos.GRIS));
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        arriba.add(filas, BorderLayout.NORTH);
        pergamino.add(arriba, BorderLayout.CENTER);
        pergamino.add(new Total(puntaje.total()), BorderLayout.SOUTH);
        return pergamino;
    }

    /** Una fila del puntaje, por ejemplo: "Cofres   3 × 100   +300". */
    private static final class Linea extends JComponent {

        private final String concepto;
        private final String cuenta;
        private final String resultado;
        private final Color color;

        Linea(String concepto, String cuenta, String resultado, Color color) {
            this.concepto = concepto;
            this.cuenta = cuenta;
            this.resultado = resultado;
            this.color = color;
            setPreferredSize(new Dimension(380, 54));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = Adornos.suave(graficos);
            int ancho = getWidth();
            int alto = getHeight();
            RoundRectangle2D fondo = new RoundRectangle2D.Double(1, 1, ancho - 2, alto - 2, 16, 16);
            g.setColor(new Color(40, 27, 16));
            g.fill(fondo);
            g.setColor(Adornos.conAlfa(Adornos.ORO, 70));
            g.setStroke(new BasicStroke(1.5f));
            g.draw(fondo);

            double radio = alto * 0.3;
            double cx = 14 + radio;
            g.setColor(color.darker());
            g.fill(Adornos.insignia(cx, alto / 2.0, radio * 1.12));
            g.setColor(color);
            g.fill(Adornos.insignia(cx, alto / 2.0, radio * 0.9));

            int base = (alto + 14) / 2;
            g.setFont(Estilo.letra(Font.BOLD, 20));
            Adornos.escribirConSombra(g, concepto, (int) (cx + radio + 14), base, Adornos.CREMA, Color.BLACK);
            g.setFont(Estilo.letra(Font.PLAIN, 18));
            g.setColor(Adornos.CREMA_OSCURO);
            g.drawString(cuenta, (int) (ancho * 0.42), base);
            g.setFont(Estilo.letra(Font.BOLD, 20));
            FontMetrics medidas = g.getFontMetrics();
            Adornos.escribirConSombra(g, resultado, ancho - 18 - medidas.stringWidth(resultado), base, Adornos.TITULO,
                    Color.BLACK);
            g.dispose();
        }
    }

    /** El total, en una placa con borde dorado y números grandes. */
    private static final class Total extends JComponent {

        private final int total;

        Total(int total) {
            this.total = total;
            setPreferredSize(new Dimension(380, 84));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = Adornos.suave(graficos);
            int ancho = getWidth();
            int alto = getHeight();
            RoundRectangle2D placa = new RoundRectangle2D.Double(3, 3, ancho - 6, alto - 6, 22, 22);
            g.setColor(Adornos.MADERA_NEGRA);
            g.fill(placa);
            g.setColor(Adornos.ORO);
            g.setStroke(new BasicStroke(3f));
            g.draw(placa);
            g.fill(Adornos.rombo(3, alto / 2.0, 8));
            g.fill(Adornos.rombo(ancho - 3, alto / 2.0, 8));

            g.setFont(Estilo.letra(Font.BOLD, 24));
            int base = (alto + g.getFontMetrics().getAscent() - g.getFontMetrics().getDescent()) / 2;
            Adornos.escribirConSombra(g, "Puntaje", 28, base, Adornos.CREMA, Color.BLACK);
            g.setFont(Estilo.letra(Font.BOLD, 44));
            FontMetrics medidas = g.getFontMetrics();
            String texto = String.valueOf(total);
            int baseGrande = (alto + medidas.getAscent() - medidas.getDescent()) / 2;
            Adornos.escribirConSombra(g, texto, ancho - 28 - medidas.stringWidth(texto), baseGrande, Adornos.TITULO,
                    new Color(80, 50, 10));
            g.dispose();
        }
    }

    /**
     * El estandarte del final: una placa con alas en punta y una corona de
     * picos, con un resplandor detrás. Verde y dorado al ganar; rojo y naranja
     * al perder.
     */
    private static final class Estandarte extends JComponent {

        private final String texto;
        private final Color claro;
        private final Color oscuro;
        private final Color borde;
        private final Color resplandor;

        private Estandarte(String texto, Color claro, Color oscuro, Color borde, Color resplandor) {
            this.texto = texto;
            this.claro = claro;
            this.oscuro = oscuro;
            this.borde = borde;
            this.resplandor = resplandor;
            setAlignmentX(Component.CENTER_ALIGNMENT);
            setPreferredSize(new Dimension(900, 170));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        }

        static Estandarte victoria(String texto) {
            return new Estandarte(texto, new Color(120, 196, 64), new Color(40, 110, 36), new Color(236, 190, 70),
                    new Color(255, 230, 120));
        }

        static Estandarte derrota(String texto) {
            return new Estandarte(texto, new Color(222, 72, 40), new Color(120, 22, 18), new Color(250, 150, 40),
                    new Color(255, 120, 40));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = Adornos.suave(graficos);
            Font letra = Estilo.letra(Font.BOLD, 54);
            g.setFont(letra);
            FontMetrics medidas = g.getFontMetrics();
            double anchoPlaca = Math.min(getWidth() - 160, medidas.stringWidth(texto) + 120);
            double altoPlaca = 86;
            double cx = getWidth() / 2.0;
            double cy = getHeight() / 2.0 + 10;
            double izquierda = cx - anchoPlaca / 2;
            double arriba = cy - altoPlaca / 2;

            // el resplandor de atrás
            // (un círculo estirado a lo ancho, que se apaga antes de llegar al borde del componente)
            float radio = (float) (getHeight() / 2.0 - 2);
            Graphics2D brillo = (Graphics2D) g.create();
            brillo.translate(cx, getHeight() / 2.0);
            brillo.scale(anchoPlaca * 0.75 / radio, 1);
            brillo.setPaint(new RadialGradientPaint(0f, 0f, radio, new float[]{0f, 1f},
                    new Color[]{Adornos.conAlfa(resplandor, 110), Adornos.conAlfa(resplandor, 0)}));
            brillo.fill(new Ellipse2D.Double(-radio, -radio, 2 * radio, 2 * radio));
            brillo.dispose();

            // las alas en punta
            for (int lado = -1; lado <= 1; lado += 2) {
                double base = cx + lado * anchoPlaca / 2;
                Path2D ala = new Path2D.Double();
                ala.moveTo(base - lado * 10, arriba + 12);
                ala.lineTo(base + lado * 70, arriba + 4);
                ala.lineTo(base + lado * 44, cy + 4);
                ala.lineTo(base + lado * 74, arriba + altoPlaca + 6);
                ala.lineTo(base - lado * 10, arriba + altoPlaca - 10);
                ala.closePath();
                g.setColor(borde);
                g.fill(ala);
                g.setColor(oscuro);
                g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(ala);
            }

            // la corona de picos arriba
            Path2D corona = new Path2D.Double();
            corona.moveTo(cx - 80, arriba + 6);
            corona.lineTo(cx - 60, arriba - 26);
            corona.lineTo(cx - 34, arriba - 4);
            corona.lineTo(cx, arriba - 44);
            corona.lineTo(cx + 34, arriba - 4);
            corona.lineTo(cx + 60, arriba - 26);
            corona.lineTo(cx + 80, arriba + 6);
            corona.closePath();
            g.setColor(borde);
            g.fill(corona);
            g.setColor(oscuro);
            g.draw(corona);
            g.setColor(claro);
            g.fill(Adornos.rombo(cx, arriba - 20, 8));

            // la placa
            RoundRectangle2D placa = new RoundRectangle2D.Double(izquierda, arriba, anchoPlaca, altoPlaca, 30, 30);
            g.setColor(new Color(0, 0, 0, 120));
            g.fill(new RoundRectangle2D.Double(izquierda + 4, arriba + 8, anchoPlaca, altoPlaca, 30, 30));
            g.setColor(borde);
            g.fill(placa);
            g.setPaint(new GradientPaint(0, (float) arriba, claro, 0, (float) (arriba + altoPlaca), oscuro));
            g.fill(new RoundRectangle2D.Double(izquierda + 7, arriba + 7, anchoPlaca - 14, altoPlaca - 14, 22, 22));
            g.setColor(new Color(255, 255, 255, 50));
            g.fill(new RoundRectangle2D.Double(izquierda + 14, arriba + 11, anchoPlaca - 28, altoPlaca * 0.3, 16, 16));
            g.setColor(oscuro.darker());
            g.setStroke(new BasicStroke(3f));
            g.draw(placa);

            // chispas alrededor
            g.setColor(Adornos.conAlfa(resplandor, 200));
            double[][] chispas = {{-0.62, -0.55}, {0.6, -0.6}, {-0.5, 0.75}, {0.66, 0.7}, {-0.75, 0.1}, {0.78, 0.05}};
            for (double[] chispa : chispas) {
                g.fill(Adornos.rombo(cx + chispa[0] * anchoPlaca * 0.75, cy + chispa[1] * altoPlaca, 5));
            }

            g.setFont(letra);
            int x = (int) (cx - medidas.stringWidth(texto) / 2.0);
            int y = (int) (cy + (medidas.getAscent() - medidas.getDescent()) / 2.0);
            g.setColor(oscuro.darker().darker());
            g.drawString(texto, x + 3, y + 4);
            g.setColor(Adornos.CREMA);
            g.drawString(texto, x, y);
            g.dispose();
        }
    }
}
