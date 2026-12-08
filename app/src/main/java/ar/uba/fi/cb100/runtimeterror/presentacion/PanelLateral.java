package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;

/**
 * El panel de la derecha mientras se juega: el héroe con su nombre, la energía,
 * el paso, los cofres, la mochila (con la tecla de cada objeto), los efectos
 * activos con los pasos que les quedan, los últimos avisos y las teclas.
 *
 * <p>Se vuelve a armar entero en cada paso con un {@link Resumen}: son pocos
 * componentes y así no hay que llevar la cuenta de qué cambió.</p>
 */
class PanelLateral extends JPanel {

    /** Ancho del panel: entra la letra grande sin cortar las palabras. */
    private static final int ANCHO = 420;
    private static final int ICONO = 34;
    private static final String TECLAS = "<html>Moverse: flechas o W A S D<br>"
            + "Usar: U o Enter (el 1º) · 1 a 9 (cada objeto)<br>"
            + "Esperar: E o espacio · Guardar: G · Zoom: Z<br>Salir: Q o Escape (pregunta si guardar)</html>";

    private final JPanel contenido;
    private final JLabel aviso;
    private final Map<String, Optional<ImageIcon>> iconos = new HashMap<>();

    PanelLateral() {
        super(new BorderLayout());
        setBackground(Estilo.PANEL);
        setPreferredSize(new Dimension(ANCHO, 0));
        setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Estilo.BORDE));

        contenido = new ColumnaDelAnchoDelPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBackground(Estilo.PANEL);
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JScrollPane desplazable = new JScrollPane(contenido);
        desplazable.setBorder(null);
        desplazable.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazable.getViewport().setBackground(Estilo.PANEL);
        add(desplazable, BorderLayout.CENTER);

        JPanel abajo = new JPanel(new BorderLayout(0, 8));
        abajo.setBackground(Estilo.PANEL);
        abajo.setBorder(BorderFactory.createEmptyBorder(10, 18, 14, 18));
        aviso = Estilo.etiqueta(" ", Font.BOLD, 17, Estilo.AMARILLO);
        abajo.add(aviso, BorderLayout.NORTH);
        abajo.add(Estilo.etiqueta(TECLAS, Font.PLAIN, 16, Estilo.TEXTO_SUAVE), BorderLayout.CENTER);
        add(abajo, BorderLayout.SOUTH);
    }

    /** Un aviso de la vista que no está en la bitácora (por ejemplo, "la mochila está vacía"). */
    void avisar(String texto) {
        aviso.setText(texto);
    }

    void mostrar(Resumen resumen) {
        aviso.setText(" ");
        contenido.removeAll();

        JLabel heroe = Estilo.etiqueta(resumen.nombre(), Font.BOLD, 30, Estilo.TEXTO);
        heroe.setIcon(icono("heroe.png", 48));
        heroe.setIconTextGap(12);
        agregar(heroe);
        agregar(Estilo.etiqueta(resumen.dificultad() + " · " + resumen.ubicacion(), Font.PLAIN, 17,
                Estilo.TEXTO_SUAVE));
        if (!resumen.carrera().isEmpty()) {
            separar(4);
            agregar(Estilo.etiqueta(resumen.carrera(), Font.BOLD, 17, Estilo.DORADO));
        }
        separar(14);

        agregar(Estilo.etiqueta("Energía  " + resumen.energia() + " / " + resumen.energiaMaxima(),
                Font.BOLD, 18, Estilo.TEXTO));
        separar(4);
        agregar(barraDeEnergia(resumen.energia(), resumen.energiaMaxima()));
        separar(10);
        agregar(Estilo.etiqueta("Paso " + resumen.paso() + "   ·   Cofres " + resumen.cofres()
                + "   ·   Puntaje " + resumen.puntaje(), Font.PLAIN, 17, Estilo.TEXTO));
        separar(18);

        titulo("Mochila");
        if (resumen.mochila().isEmpty()) {
            agregar(Estilo.etiqueta("Vacía", Font.ITALIC, 17, Estilo.TEXTO_SUAVE));
        }
        for (Resumen.Objeto objeto : resumen.mochila()) {
            String texto = objeto.tecla() + ".  " + objeto.nombre()
                    + (objeto.cantidad() > 1 ? "  x" + objeto.cantidad() : "");
            JLabel fila = Estilo.etiqueta(texto, Font.PLAIN, 18, Estilo.TEXTO);
            fila.setIcon(icono(objeto.archivo(), ICONO));
            fila.setIconTextGap(10);
            agregar(fila);
            separar(4);
        }
        separar(14);

        titulo("Efectos");
        if (resumen.efectos().isEmpty()) {
            agregar(Estilo.etiqueta("Ninguno", Font.ITALIC, 17, Estilo.TEXTO_SUAVE));
        }
        for (String efecto : resumen.efectos()) {
            agregar(Estilo.etiqueta(efecto, Font.PLAIN, 17, Estilo.VERDE));
        }
        separar(18);

        titulo("Qué pasó");
        for (int i = 0; i < resumen.avisos().size(); i++) {
            boolean nuevo = i < resumen.avisosNuevos();
            agregar(Estilo.etiqueta("<html><body style='width:" + (ANCHO - 110) + "px'>"
                    + resumen.avisos().get(i) + "</body></html>",
                    nuevo ? Font.BOLD : Font.PLAIN, 16, nuevo ? Estilo.DORADO : Estilo.TEXTO_SUAVE));
            separar(4);
        }

        contenido.revalidate();
        contenido.repaint();
    }

    private JProgressBar barraDeEnergia(int energia, int maxima) {
        JProgressBar barra = new JProgressBar(0, Math.max(1, maxima));
        barra.setValue(energia);
        barra.setForeground(Estilo.colorDeEnergia(energia, maxima));
        barra.setBackground(Estilo.FONDO);
        barra.setBorderPainted(false);
        barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 14));
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);
        return barra;
    }

    private void titulo(String texto) {
        agregar(Estilo.etiqueta(texto.toUpperCase(), Font.BOLD, 16, Estilo.DORADO));
        separar(6);
    }

    private void agregar(Component componente) {
        contenido.add(componente);
    }

    private void separar(int alto) {
        contenido.add(Box.createVerticalStrut(alto));
    }

    /**
     * Un panel que mide lo mismo que el lateral: así los textos largos se cortan
     * en renglones en vez de estirarlo, y solo hay desplazamiento vertical.
     */
    private static class ColumnaDelAnchoDelPanel extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
            return visible.height;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** El sprite achicado, leído una sola vez; null si no está (la etiqueta queda solo con texto). */
    private ImageIcon icono(String archivo, int tamanio) {
        return iconos.computeIfAbsent(archivo + "@" + tamanio, clave -> {
            BufferedImage imagen = Sprites.leer(Sprites.PNG_64, archivo);
            return Optional.ofNullable(imagen)
                    .map(leida -> new ImageIcon(leida.getScaledInstance(tamanio, tamanio, Image.SCALE_SMOOTH)));
        }).orElse(null);
    }
}
