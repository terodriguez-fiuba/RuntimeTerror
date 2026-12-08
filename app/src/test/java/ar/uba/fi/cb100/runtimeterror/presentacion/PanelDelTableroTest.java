package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Color;
import java.util.List;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

/**
 * El movimiento fluido: cuánto se ve corrido cada personaje mientras dura el paso.
 */
class PanelDelTableroTest {

    private static final String[] GRILLA = {".....", ".....", "....."};

    private static PanelDelTablero.Instantanea conHeroeEn(String plano, int fila, int columna) {
        return new PanelDelTablero.Instantanea(plano, GRILLA,
                List.of(new PanelDelTablero.Dibujo("heroe", "heroe.png", Color.WHITE, fila, columna)));
    }

    /** Lo que se ve del héroe, preguntado en el hilo de Swing (como lo hace la ventana). */
    private static double[] dondeSeVeElHeroe(PanelDelTablero panel, PanelDelTablero.Instantanea instantanea)
            throws Exception {
        double[][] resultado = new double[1][];
        SwingUtilities.invokeAndWait(() -> resultado[0] = panel.dondeSeVe(instantanea.dibujos().get(0)));
        return resultado[0];
    }

    @Test
    void alDarUnPasoArrancaEnLaCeldaViejaYTerminaEnLaNueva() throws Exception {
        PanelDelTablero panel = new PanelDelTablero();
        PanelDelTablero.Instantanea antes = conHeroeEn("0-0", 2, 2);
        PanelDelTablero.Instantanea despues = conHeroeEn("0-0", 2, 3);
        SwingUtilities.invokeAndWait(() -> panel.mostrar(antes));
        SwingUtilities.invokeAndWait(() -> panel.mostrar(despues));

        double[] alEmpezar = dondeSeVeElHeroe(panel, despues);
        Thread.sleep(PanelDelTablero.DURACION_DEL_PASO_MS + 60);
        double[] alTerminar = dondeSeVeElHeroe(panel, despues);

        assertArrayEquals(new double[]{2, 2}, alEmpezar, 0.2);   // todavía casi en la vieja
        assertArrayEquals(new double[]{2, 3}, alTerminar, 0.001);
    }

    @Test
    void siSaltaMasDeUnaCeldaApareceDirectamente() throws Exception {
        PanelDelTablero panel = new PanelDelTablero();
        PanelDelTablero.Instantanea lejos = conHeroeEn("0-0", 3, 5);
        SwingUtilities.invokeAndWait(() -> panel.mostrar(conHeroeEn("0-0", 1, 1)));
        SwingUtilities.invokeAndWait(() -> panel.mostrar(lejos));

        assertArrayEquals(new double[]{3, 5}, dondeSeVeElHeroe(panel, lejos), 0.001);
    }

    @Test
    void alCambiarDePlanoNoSeAnima() throws Exception {
        PanelDelTablero panel = new PanelDelTablero();
        PanelDelTablero.Instantanea otroPlano = conHeroeEn("0-1", 2, 3);
        SwingUtilities.invokeAndWait(() -> panel.mostrar(conHeroeEn("0-0", 2, 2)));
        SwingUtilities.invokeAndWait(() -> panel.mostrar(otroPlano));

        assertArrayEquals(new double[]{2, 3}, dondeSeVeElHeroe(panel, otroPlano), 0.001);
    }

    // ----- zoom -----

    @Test
    void elZoomMuestraLaMismaParteDelPlanoEnTodasLasDificultades() {
        assertEquals(11, PanelDelTablero.ladoDelZoom(25, 40));   // Fácil
        assertEquals(5, PanelDelTablero.ladoDelZoom(15, 20));    // Medio y Difícil: 5,5 baja a 5
    }

    @Test
    void elLadoDelZoomEsImparYNuncaMenorQueTres() {
        assertEquals(7, PanelDelTablero.ladoDelZoom(10, 30));    // 8,25 → 8 → 7
        assertEquals(3, PanelDelTablero.ladoDelZoom(3, 3));
    }

    @Test
    void conZoomElHeroeQuedaEnElMedioDeLaVentana() {
        // héroe en la columna 20 (desde 1) de 40: la ventana de 7 arranca 3 antes
        assertEquals(16.0, PanelDelTablero.inicioDeLaVentana(19, 7, 40));
    }

    @Test
    void cercaDeUnBordeLaVentanaNoSeSaleDelPlano() {
        assertEquals(0.0, PanelDelTablero.inicioDeLaVentana(1, 7, 40));    // pegado al principio
        assertEquals(33.0, PanelDelTablero.inicioDeLaVentana(39, 7, 40));  // pegado al final: 40 - 7
    }

    @Test
    void siElPlanoEsMasChicoQueLaVentanaSeVeEntero() {
        assertEquals(0.0, PanelDelTablero.inicioDeLaVentana(2, 5, 5));
    }

    @Test
    void arrancaSinZoomYSePrendeYApagaCuandoSeLoPiden() throws Exception {
        boolean[] estados = new boolean[3];
        SwingUtilities.invokeAndWait(() -> {
            PanelDelTablero panel = new PanelDelTablero();
            estados[0] = panel.tieneZoom();
            panel.ponerZoom(true);
            estados[1] = panel.tieneZoom();
            panel.ponerZoom(false);
            estados[2] = panel.tieneZoom();
        });
        assertArrayEquals(new boolean[]{false, true, false}, estados);
    }
}
