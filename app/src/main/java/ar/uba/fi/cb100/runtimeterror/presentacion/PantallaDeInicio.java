package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Configuracion;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.ParametrosDificultad;

/**
 * La primera pantalla de la ventana: nombre, dificultad (una tarjeta por cada
 * una), retomar, el modo carrera y el ranking.
 *
 * <p>Al tocar "Jugar", "Retomar" o "Jugar la carrera" le pasa la {@link Eleccion}
 * a quien la creó; la ventana cambia de pantalla, no se abre otra.</p>
 */
class PantallaDeInicio extends Adornos.Pantalla {

    private final List<TarjetaDeDificultad> tarjetas;
    private Dificultad elegida;

    /**
     * @param alElegir        qué hacer con la elección (VistaGrafica la pone en una cola que espera Main)
     * @param alElegirCarrera qué hacer al tocar "Jugar la carrera", con el nombre escrito
     *                        (VistaGrafica muestra el mapa de niveles, desde donde se puede volver)
     */
    PantallaDeInicio(Configuracion configuracion, boolean hayPartidaGuardada, List<EntradaDeRanking> ranking,
                     Consumer<Eleccion> alElegir, Consumer<String> alElegirCarrera) {
        super(new BorderLayout(28, 18));
        setBorder(BorderFactory.createEmptyBorder(22, 36, 26, 36));
        this.tarjetas = new ArrayList<>();
        this.elegida = MenuDeInicio.DIFICULTAD_POR_DEFECTO;

        JPanel titulo = new JPanel();
        titulo.setLayout(new BoxLayout(titulo, BoxLayout.Y_AXIS));
        titulo.setOpaque(false);
        titulo.add(new Adornos.Cartel("La fuga de la mazmorra", 44));
        titulo.add(Box.createVerticalStrut(8));
        titulo.add(centrada(Estilo.etiqueta("Encontrá la salida antes de quedarte sin energía.", Font.PLAIN, 18,
                Adornos.CREMA_OSCURO)));
        add(titulo, BorderLayout.NORTH);

        add(aventura(configuracion, hayPartidaGuardada, alElegir, alElegirCarrera), BorderLayout.CENTER);

        JComponent tabla = TablaDeRanking.crear(ranking);
        tabla.setPreferredSize(new Dimension(560, 0));
        add(tabla, BorderLayout.EAST);
    }

    /** El pergamino de la izquierda: nombre, las tres tarjetas, los botones y la carrera. */
    private JPanel aventura(Configuracion configuracion, boolean hayPartidaGuardada, Consumer<Eleccion> alElegir,
                            Consumer<String> alElegirCarrera) {
        Adornos.Pergamino pergamino = new Adornos.Pergamino(new BorderLayout(0, 18), "Elegí tu aventura");

        JTextField nombre = campoDeNombre();
        Runnable jugar = () -> alElegir.accept(Eleccion.nueva(elegida, nombreDe(nombre)));
        nombre.addActionListener(evento -> jugar.run());   // Enter en el nombre también juega
        JPanel filaDelNombre = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        filaDelNombre.setOpaque(false);
        filaDelNombre.add(Estilo.etiqueta("Nombre del héroe", Font.BOLD, 20, Adornos.CREMA));
        filaDelNombre.add(nombre);
        pergamino.add(filaDelNombre, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 18));
        centro.setOpaque(false);
        JPanel filaDeTarjetas = new JPanel(new GridLayout(1, 0, 22, 0));
        filaDeTarjetas.setOpaque(false);
        for (Dificultad dificultad : Dificultad.values()) {
            TarjetaDeDificultad tarjeta = new TarjetaDeDificultad(dificultad, configuracion.para(dificultad),
                    this::elegir, jugar);
            tarjetas.add(tarjeta);
            filaDeTarjetas.add(tarjeta);
        }
        elegir(elegida);
        centro.add(filaDeTarjetas, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 0));
        acciones.setOpaque(false);
        JButton botonJugar = Adornos.Boton.verde("Jugar", 24);
        botonJugar.addActionListener(evento -> jugar.run());
        acciones.add(botonJugar);
        JButton botonRetomar = Adornos.Boton.crema("Retomar guardada", 20);
        botonRetomar.setEnabled(hayPartidaGuardada);
        botonRetomar.setToolTipText(hayPartidaGuardada ? null : "No hay ninguna partida guardada");
        botonRetomar.addActionListener(evento -> alElegir.accept(Eleccion.retomarLaGuardada()));
        acciones.add(botonRetomar);
        centro.add(acciones, BorderLayout.SOUTH);
        pergamino.add(centro, BorderLayout.CENTER);

        pergamino.add(carrera(() -> alElegirCarrera.accept(nombreDe(nombre))), BorderLayout.SOUTH);
        return pergamino;
    }

    private void elegir(Dificultad dificultad) {
        elegida = dificultad;
        for (TarjetaDeDificultad tarjeta : tarjetas) {
            tarjeta.marcar(tarjeta.dificultad == dificultad);
        }
    }

    /**
     * El modo carrera: los niveles de {@link Carrera#NIVELES_DE_LA_CARRERA} seguidos,
     * con el nombre que esté escrito arriba. Una franja con un caminito chiquito.
     */
    private static JComponent carrera(Runnable jugarCarrera) {
        JPanel franja = new JPanel(new BorderLayout(18, 0)) {
            @Override
            protected void paintComponent(Graphics graficos) {
                Graphics2D g = Adornos.suave(graficos);
                RoundRectangle2D fondo = new RoundRectangle2D.Double(1, 1, getWidth() - 2, getHeight() - 2, 22, 22);
                g.setColor(new Color(36, 22, 34, 220));
                g.fill(fondo);
                g.setColor(new Color(214, 92, 200, 150));
                g.setStroke(new BasicStroke(2.5f));
                g.draw(fondo);
                g.dispose();
            }
        };
        franja.setOpaque(false);
        franja.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        textos.add(Estilo.etiqueta("Modo carrera", Font.BOLD, 22, new Color(240, 160, 230)));
        textos.add(Box.createVerticalStrut(4));
        textos.add(Estilo.etiqueta("<html><body style='width:230px'>" + Carrera.NIVELES_DE_LA_CARRERA.size()
                + " niveles seguidos. Al ganar uno pasás al siguiente con la energía llena; "
                + "si perdés, termina.</body></html>", Font.PLAIN, 14, Adornos.CREMA_OSCURO));
        franja.add(textos, BorderLayout.WEST);
        franja.add(new MiniCamino(), BorderLayout.CENTER);

        JButton boton = Adornos.Boton.violeta("Jugar la carrera", 20);
        boton.addActionListener(evento -> jugarCarrera.run());
        JPanel lugarDelBoton = new JPanel(new GridLayout(1, 1));
        lugarDelBoton.setOpaque(false);
        lugarDelBoton.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        lugarDelBoton.add(boton);
        franja.add(lugarDelBoton, BorderLayout.EAST);
        return franja;
    }

    private static JTextField campoDeNombre() {
        JTextField nombre = new JTextField(MenuDeInicio.NOMBRE_POR_DEFECTO, 16);
        nombre.setFont(Estilo.letra(Font.BOLD, 20));
        nombre.setBackground(Adornos.MADERA_NEGRA);
        nombre.setForeground(Adornos.CREMA);
        nombre.setCaretColor(Adornos.CREMA);
        nombre.setSelectionColor(Adornos.conAlfa(Adornos.ORO, 140));
        nombre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Adornos.CREMA_OSCURO, 2, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        return nombre;
    }

    private static String nombreDe(JTextField campo) {
        String nombre = campo.getText().strip();
        return nombre.isEmpty() ? MenuDeInicio.NOMBRE_POR_DEFECTO : nombre;
    }

    private static JLabel centrada(JLabel etiqueta) {
        etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
        return etiqueta;
    }

    /**
     * Una tarjeta por dificultad: la cinta con el nombre, un dibujito de los
     * planos (uno por tablero y piso, con escaleras y pasillos) y los números.
     * La elegida tiene borde lima y las esquinas de "elegido". Un clic la elige;
     * doble clic, además, juega.
     */
    private static final class TarjetaDeDificultad extends JComponent {

        private static final int MARGEN = 14;
        private final Dificultad dificultad;
        private final ParametrosDificultad parametros;
        private boolean elegida;
        private boolean bajoElMouse;

        TarjetaDeDificultad(Dificultad dificultad, ParametrosDificultad parametros,
                            Consumer<Dificultad> alElegir, Runnable alJugar) {
            this.dificultad = dificultad;
            this.parametros = parametros;
            setPreferredSize(new Dimension(230, 330));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent evento) {
                    alElegir.accept(dificultad);
                    if (evento.getClickCount() == 2) {
                        alJugar.run();
                    }
                }

                @Override
                public void mouseEntered(MouseEvent evento) {
                    bajoElMouse = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent evento) {
                    bajoElMouse = false;
                    repaint();
                }
            });
        }

        void marcar(boolean comoElegida) {
            this.elegida = comoElegida;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = Adornos.suave(graficos);
            double x = MARGEN;
            double y = MARGEN + 18;
            double ancho = getWidth() - 2 * MARGEN;
            double alto = getHeight() - 2 * MARGEN - 18;
            Color deLaDificultad = Adornos.color(dificultad);

            // el cuerpo de la tarjeta
            Color borde = elegida ? Adornos.LIMA : bajoElMouse ? Adornos.CREMA : Adornos.CREMA_OSCURO;
            g.setColor(new Color(0, 0, 0, 120));
            g.fill(new RoundRectangle2D.Double(x + 4, y + 7, ancho, alto, 26, 26));
            g.setColor(borde);
            g.fill(new RoundRectangle2D.Double(x, y, ancho, alto, 26, 26));
            RoundRectangle2D adentro = new RoundRectangle2D.Double(x + 8, y + 8, ancho - 16, alto - 16, 18, 18);
            g.setPaint(new GradientPaint(0, (float) y, Adornos.MADERA, 0, (float) (y + alto), Adornos.MADERA_OSCURA));
            g.fill(adentro);
            g.setColor(Adornos.conAlfa(deLaDificultad, elegida ? 70 : 35));
            g.fill(new RoundRectangle2D.Double(x + 18, y + 34, ancho - 36, alto * 0.42, 14, 14));

            dibujarPlanos(g, x + 18, y + 34, ancho - 36, alto * 0.42, deLaDificultad);

            // los números
            int planos = parametros.tableros() * parametros.pisos();
            double medio = x + ancho / 2;
            double yTextos = y + 34 + alto * 0.42 + 26;
            g.setColor(Adornos.CREMA);
            Adornos.escribirCentrado(g, planos + (planos == 1 ? " plano" : " planos") + " de "
                    + parametros.filas() + " × " + parametros.columnas(), Font.BOLD, 16, medio, yTextos);
            g.setColor(Adornos.CREMA_OSCURO);
            Adornos.escribirCentrado(g, parametros.cofres() + " cofres  ·  " + parametros.monstruos() + " monstruos",
                    Font.PLAIN, 15, medio, yTextos + 26);

            // la plaquita de abajo: "Elegida" en lima, o "Elegir"
            double anchoPlaca = ancho * 0.62;
            double altoPlaca = 36;
            double yPlaca = y + alto - altoPlaca - 18;
            RoundRectangle2D placa = new RoundRectangle2D.Double(medio - anchoPlaca / 2, yPlaca, anchoPlaca, altoPlaca,
                    12, 12);
            g.setColor(elegida ? Adornos.LIMA_OSCURO : Adornos.MADERA_NEGRA);
            g.fill(placa);
            g.setColor(elegida ? Adornos.LIMA : Adornos.CREMA_OSCURO);
            g.setStroke(new BasicStroke(2.5f));
            g.draw(placa);
            g.setColor(elegida ? Color.WHITE : Adornos.CREMA_OSCURO);
            Adornos.escribirCentrado(g, elegida ? "Elegida" : "Elegir", Font.BOLD, 17, medio, yPlaca + altoPlaca / 2);

            // la cinta con el nombre, encima del borde de arriba
            Adornos.dibujarCinta(g, medio, y + 2, ancho * 0.84, 40, Adornos.nombre(dificultad), false);
            g.setColor(deLaDificultad);
            g.fill(Adornos.rombo(medio, y + 26, 5));

            if (elegida) {
                Adornos.dibujarEsquinasDeElegido(g, 4, 4, getWidth() - 8, getHeight() - 8, 30, 6f);
            }
            g.dispose();
        }

        /**
         * Un cuadradito por plano: los tableros a lo ancho y los pisos a lo alto.
         * Entre pisos, una escalera; entre tableros, un pasillo.
         */
        private void dibujarPlanos(Graphics2D g, double x, double y, double ancho, double alto, Color color) {
            int columnas = parametros.tableros();
            int filas = parametros.pisos();
            double separacion = 14;
            double lado = Math.min((ancho - 24 - separacion * (columnas - 1)) / columnas,
                    (alto - 24 - separacion * (filas - 1)) / filas);
            double inicioX = x + (ancho - (lado * columnas + separacion * (columnas - 1))) / 2;
            double inicioY = y + (alto - (lado * filas + separacion * (filas - 1))) / 2;

            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(Adornos.ORO);
            for (int f = 0; f < filas; f++) {
                for (int c = 0; c < columnas; c++) {
                    double px = inicioX + c * (lado + separacion);
                    double py = inicioY + f * (lado + separacion);
                    if (c + 1 < columnas) {
                        g.drawLine((int) (px + lado), (int) (py + lado / 2), (int) (px + lado + separacion),
                                (int) (py + lado / 2));
                    }
                    if (f + 1 < filas) {
                        g.drawLine((int) (px + lado / 2), (int) (py + lado), (int) (px + lado / 2),
                                (int) (py + lado + separacion));
                    }
                }
            }
            for (int f = 0; f < filas; f++) {
                for (int c = 0; c < columnas; c++) {
                    dibujarPlano(g, inicioX + c * (lado + separacion), inicioY + f * (lado + separacion), lado,
                            color);
                }
            }
        }

        /** Un plano chiquito: un cuadrado con un laberintito adentro. */
        private static void dibujarPlano(Graphics2D g, double x, double y, double lado, Color color) {
            RoundRectangle2D plano = new RoundRectangle2D.Double(x, y, lado, lado, lado * 0.18, lado * 0.18);
            g.setColor(Adornos.MADERA_NEGRA);
            g.fill(plano);
            g.setColor(color);
            g.setStroke(new BasicStroke((float) Math.max(1.5, lado * 0.06)));
            g.draw(plano);
            double paso = lado / 4;
            g.setColor(Adornos.conAlfa(Adornos.CREMA, 150));
            g.setStroke(new BasicStroke((float) Math.max(1.2, lado * 0.045), BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g.drawLine((int) (x + paso), (int) (y + paso), (int) (x + 3 * paso), (int) (y + paso));
            g.drawLine((int) (x + paso), (int) (y + paso), (int) (x + paso), (int) (y + 3 * paso));
            g.drawLine((int) (x + 2 * paso), (int) (y + 2 * paso), (int) (x + 3 * paso), (int) (y + 2 * paso));
            g.drawLine((int) (x + 3 * paso), (int) (y + 2 * paso), (int) (x + 3 * paso), (int) (y + 3 * paso));
            g.drawLine((int) (x + 2 * paso), (int) (y + 3 * paso), (int) (x + 2 * paso), (int) (y + 2 * paso));
        }
    }

    /** Los niveles de la carrera en chiquito: insignias en zigzag, del color de su dificultad. */
    private static final class MiniCamino extends JComponent {

        MiniCamino() {
            setPreferredSize(new Dimension(260, 80));
        }

        @Override
        protected void paintComponent(Graphics graficos) {
            Graphics2D g = Adornos.suave(graficos);
            List<Dificultad> niveles = Carrera.NIVELES_DE_LA_CARRERA;
            List<Point2D> centros = MapaDeNiveles.centros(getWidth(), (int) (getHeight() * 1.35), niveles.size());
            double radio = Math.min(13, getWidth() / (niveles.size() * 3.0));
            double corrimiento = -getHeight() * 0.12;
            g.setStroke(new BasicStroke((float) (radio * 0.45), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(new Color(176, 132, 50));
            for (int i = 0; i + 1 < centros.size(); i++) {
                g.drawLine((int) centros.get(i).getX(), (int) (centros.get(i).getY() + corrimiento),
                        (int) centros.get(i + 1).getX(), (int) (centros.get(i + 1).getY() + corrimiento));
            }
            for (int i = 0; i < centros.size(); i++) {
                double cx = centros.get(i).getX();
                double cy = centros.get(i).getY() + corrimiento;
                Color color = Adornos.color(niveles.get(i));
                g.setColor(color.darker());
                g.fill(Adornos.insignia(cx, cy, radio * 1.15));
                g.setColor(color);
                g.fill(Adornos.insignia(cx, cy, radio));
                g.setColor(Adornos.MADERA_OSCURA);
                Adornos.escribirCentrado(g, String.valueOf(i + 1), Font.BOLD, (float) (radio * 0.95), cx, cy);
            }
            g.dispose();
        }
    }
}
