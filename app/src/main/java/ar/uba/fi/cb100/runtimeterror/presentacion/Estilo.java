package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;

/**
 * Colores, letras y botones de la ventana, en un solo lugar: si se quiere
 * cambiar cómo se ve, se cambia acá.
 */
final class Estilo {

    static final Color FONDO = new Color(22, 19, 27);
    static final Color PANEL = new Color(35, 30, 43);
    static final Color BORDE = new Color(62, 54, 75);
    static final Color TEXTO = new Color(236, 231, 222);
    static final Color TEXTO_SUAVE = new Color(165, 156, 178);
    static final Color DORADO = new Color(217, 166, 58);
    static final Color VERDE = new Color(72, 187, 120);
    static final Color AMARILLO = new Color(236, 201, 75);
    static final Color ROJO = new Color(229, 83, 75);

    private static final String LETRA = Font.SANS_SERIF;

    private Estilo() {
    }

    static Font letra(int estilo, float tamanio) {
        return new Font(LETRA, estilo, Math.round(tamanio));
    }

    static JLabel etiqueta(String texto, int estilo, float tamanio, Color color) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(letra(estilo, tamanio));
        etiqueta.setForeground(color);
        etiqueta.setAlignmentX(Component.LEFT_ALIGNMENT);
        return etiqueta;
    }

    static JButton boton(String texto, Color fondo) {
        JButton boton = new JButton(texto);
        boton.setFont(letra(Font.BOLD, 16));
        boton.setForeground(FONDO);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    /** Verde con más de la mitad, amarillo hasta un cuarto, rojo debajo. */
    static Color colorDeEnergia(int energia, int maxima) {
        if (energia * 2 > maxima) {
            return VERDE;
        }
        return energia * 4 > maxima ? AMARILLO : ROJO;
    }
}
