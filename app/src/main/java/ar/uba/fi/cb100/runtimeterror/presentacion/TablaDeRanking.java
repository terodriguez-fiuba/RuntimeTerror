package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;

import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;

/**
 * El top 10 en un pergamino: una fila por partida, con una medalla (oro, plata
 * y bronce para los tres primeros), el nombre, la fecha, la dificultad y el
 * puntaje. Lo usan la pantalla de inicio y la de fin.
 */
final class TablaDeRanking {

    /** Oro, plata y bronce; del cuarto en adelante, madera. */
    private static final Color[] MEDALLAS = {
            new Color(236, 190, 70), new Color(200, 204, 210), new Color(205, 127, 70)};
    private static final Color MEDALLA_COMUN = new Color(120, 88, 56);
    private static final int FILAS = 10;

    private TablaDeRanking() {
    }

    static JComponent crear(List<EntradaDeRanking> ranking) {
        Adornos.Pergamino pergamino = new Adornos.Pergamino(new BorderLayout(), "Ranking");
        if (ranking.isEmpty()) {
            pergamino.add(new Vacio(), BorderLayout.CENTER);
            return pergamino;
        }
        JPanel filas = new JPanel(new GridLayout(FILAS, 1, 0, 8));
        filas.setOpaque(false);
        for (int i = 0; i < ranking.size() && i < FILAS; i++) {
            filas.add(new Fila(i + 1, ranking.get(i)));
        }
        pergamino.add(filas, BorderLayout.CENTER);
        return pergamino;
    }

    private static Color medalla(int puesto) {
        return puesto <= MEDALLAS.length ? MEDALLAS[puesto - 1] : MEDALLA_COMUN;
    }

    /** Una fila: medalla con el puesto, nombre y fecha, dificultad y puntaje. */
    private static final class Fila extends JComponent {

        private final int puesto;
        private final EntradaDeRanking entrada;

        Fila(int puesto, EntradaDeRanking entrada) {
            this.puesto = puesto;
            this.entrada = entrada;
            setPreferredSize(new Dimension(440, 50));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = Adornos.suave(graficos);
            int ancho = getWidth();
            int alto = getHeight();
            boolean podio = puesto <= MEDALLAS.length;

            RoundRectangle2D fondo = new RoundRectangle2D.Double(1, 1, ancho - 2, alto - 2, 16, 16);
            g.setColor(podio ? new Color(58, 40, 24) : new Color(40, 27, 16));
            g.fill(fondo);
            g.setColor(Adornos.conAlfa(podio ? medalla(puesto) : Adornos.ORO, podio ? 150 : 60));
            g.setStroke(new BasicStroke(podio ? 2f : 1.4f));
            g.draw(fondo);

            // la medalla
            double radio = alto * 0.36;
            double mx = 10 + radio;
            double my = alto / 2.0;
            Color color = medalla(puesto);
            g.setColor(color.darker());
            g.fill(Adornos.insignia(mx, my, radio * 1.1));
            g.setPaint(new GradientPaint(0, (float) (my - radio), color.brighter(), 0, (float) (my + radio), color));
            g.fill(Adornos.insignia(mx, my, radio * 0.92));
            g.setColor(Adornos.MADERA_OSCURA);
            Adornos.escribirCentrado(g, String.valueOf(puesto), Font.BOLD, (float) (radio * 1.0), mx, my);

            // el nombre y la fecha
            int x = (int) (mx + radio + 14);
            g.setFont(Estilo.letra(Font.BOLD, 18));
            Adornos.escribirConSombra(g, entrada.nombreParaMostrar(), x, (int) (alto * 0.47), Adornos.CREMA, Color.BLACK);
            g.setFont(Estilo.letra(Font.PLAIN, 12));
            g.setColor(Adornos.CREMA_OSCURO);
            g.drawString(entrada.fecha(), x, (int) (alto * 0.83));

            // el puntaje, a la derecha
            g.setFont(Estilo.letra(Font.BOLD, 22));
            FontMetrics medidas = g.getFontMetrics();
            String puntaje = String.valueOf(entrada.puntaje());
            int xPuntaje = ancho - 16 - medidas.stringWidth(puntaje);
            Adornos.escribirConSombra(g, puntaje, xPuntaje, (alto + medidas.getAscent() - medidas.getDescent()) / 2,
                    Adornos.TITULO, Color.BLACK);

            // la dificultad, en una plaquita a la izquierda del puntaje
            String dificultad = Adornos.nombre(entrada.dificultad());
            g.setFont(Estilo.letra(Font.BOLD, 13));
            FontMetrics chicas = g.getFontMetrics();
            double anchoPlaca = chicas.stringWidth(dificultad) + 18;
            double xPlaca = xPuntaje - 18 - anchoPlaca;
            RoundRectangle2D placa = new RoundRectangle2D.Double(xPlaca, alto / 2.0 - 12, anchoPlaca, 24, 24, 24);
            Color deLaDificultad = Adornos.color(entrada.dificultad());
            g.setColor(Adornos.conAlfa(deLaDificultad, 50));
            g.fill(placa);
            g.setColor(deLaDificultad);
            g.setStroke(new BasicStroke(1.5f));
            g.draw(placa);
            Adornos.escribirCentrado(g, dificultad, Font.BOLD, 13, xPlaca + anchoPlaca / 2, alto / 2.0);
            g.dispose();
        }
    }

    /** Cuando todavía no hay partidas terminadas: un candado y un texto. */
    private static final class Vacio extends JComponent {

        Vacio() {
            setPreferredSize(new Dimension(440, 300));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = Adornos.suave(graficos);
            double x = getWidth() / 2.0;
            double y = getHeight() * 0.4;
            Adornos.dibujarCandado(g, x, y, 46, Adornos.GRIS, Adornos.MADERA_OSCURA);
            g.setColor(Adornos.CREMA_OSCURO);
            Adornos.escribirCentrado(g, "Todavía no hay partidas terminadas.", Font.ITALIC, 17, x, y + 60);
            g.dispose();
        }
    }
}
