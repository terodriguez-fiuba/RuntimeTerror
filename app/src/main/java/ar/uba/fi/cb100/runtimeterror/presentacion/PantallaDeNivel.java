package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;

/**
 * La pantalla del modo carrera antes de cada nivel: un cartel con el título,
 * el {@link MapaDeNiveles} con el caminito y un botón verde para jugar.
 *
 * <p>Se usa en dos momentos: al empezar (o retomar) la carrera y después de
 * ganar un nivel ("¡Nivel 3 de 10 superado!", con el puntaje).</p>
 */
class PantallaDeNivel extends Adornos.Pantalla {

    /**
     * @param titulo   el texto del cartel
     * @param lineas   los textos chicos debajo del cartel
     * @param carrera  la carrera, parada en el nivel que se va a jugar (el que late en el mapa)
     * @param alJugar  qué hacer al tocar el botón
     * @param alVolver qué hacer al tocar "Volver", o null si no hay adónde volver
     */
    private PantallaDeNivel(String titulo, List<String> lineas, Carrera carrera, Runnable alJugar,
                            Runnable alVolver) {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(28, 48, 28, 48));

        JPanel arriba = new JPanel();
        arriba.setLayout(new BoxLayout(arriba, BoxLayout.Y_AXIS));
        arriba.setOpaque(false);
        arriba.add(new Adornos.Cartel(titulo, 40));
        for (String linea : lineas) {
            arriba.add(Box.createVerticalStrut(8));
            JLabel etiqueta = Estilo.etiqueta(linea, Font.PLAIN, 18, Adornos.CREMA);
            etiqueta.setAlignmentX(Component.CENTER_ALIGNMENT);
            arriba.add(etiqueta);
        }
        add(arriba, BorderLayout.NORTH);

        add(new MapaDeNiveles(carrera), BorderLayout.CENTER);

        JButton jugar = Adornos.Boton.verde("Jugar nivel " + carrera.numeroDeNivel(), 24);
        jugar.addActionListener(evento -> alJugar.run());
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.CENTER, 22, 0));
        abajo.setOpaque(false);
        if (alVolver != null) {
            JButton volver = Adornos.Boton.crema("Volver", 22);
            volver.addActionListener(evento -> alVolver.run());
            abajo.add(volver);
        }
        abajo.add(jugar);
        add(abajo, BorderLayout.SOUTH);
    }

    /**
     * Al retomar una carrera guardada (sin "Volver": la partida ya está armada).
     *
     * @param carrera la carrera, en el nivel que se va a jugar
     */
    static PantallaDeNivel alEmpezar(Carrera carrera, Runnable alJugar) {
        return alEmpezar(carrera, alJugar, null);
    }

    /**
     * Al empezar la carrera desde el menú, con un botón para volver al menú.
     *
     * @param carrera  la carrera, en el nivel que se va a jugar
     * @param alVolver qué hacer al tocar "Volver", o null para no mostrarlo
     */
    static PantallaDeNivel alEmpezar(Carrera carrera, Runnable alJugar, Runnable alVolver) {
        String titulo = carrera.nivelActual() == 0 ? "Modo carrera" : "Seguís la carrera";
        return new PantallaDeNivel(titulo, List.of(
                queSigue(carrera) + "   ·   Acumulado: " + carrera.acumulado().total()), carrera, alJugar, alVolver);
    }

    /**
     * Después de ganar un nivel.
     *
     * @param superado la carrera, parada en el nivel que se acaba de ganar
     * @param delNivel el puntaje de ese nivel
     */
    static PantallaDeNivel alSuperar(Carrera superado, Puntaje delNivel, Runnable alJugar) {
        Carrera siguiente = superado.siguiente(delNivel);
        return new PantallaDeNivel(
                "¡Nivel " + superado.numeroDeNivel() + " de " + superado.cantidadDeNiveles() + " superado!",
                List.of("Puntaje del nivel: " + delNivel.total() + "   (" + delNivel.cofresAbiertos() + " cofres, "
                                + delNivel.energiaRestante() + " de energía, " + delNivel.pasos() + " pasos)"
                                + "   ·   Acumulado: " + siguiente.acumulado().total(),
                        queSigue(siguiente) + " Arrancás con la energía llena."),
                siguiente, alJugar, null);
    }

    private static String queSigue(Carrera carrera) {
        return "Nivel " + carrera.numeroDeNivel() + " de " + carrera.cantidadDeNiveles() + ": "
                + Adornos.nombre(carrera.dificultadActual()).toLowerCase() + ".";
    }
}
