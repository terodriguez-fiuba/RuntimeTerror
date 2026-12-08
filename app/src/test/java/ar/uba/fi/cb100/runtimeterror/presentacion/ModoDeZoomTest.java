package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Cuándo hay zoom: en Fácil se elige; en Medio y Difícil es obligatorio y la Z
 * deja ver todo 20 pasos, 3 veces por nivel.
 */
class ModoDeZoomTest {

    // ----- Fácil -----

    @Test
    void enFacilArrancaSinZoomYLaZetaLoPrendeYLoApagaSinLimite() {
        ZoomAElegir zoom = new ZoomAElegir();
        assertFalse(zoom.conZoom(0));

        for (int vez = 0; vez < 5; vez++) {
            zoom.apretarZ(vez);
            assertTrue(zoom.conZoom(vez));
            zoom.apretarZ(vez);
            assertFalse(zoom.conZoom(vez));
        }
    }

    // ----- Medio y Difícil -----

    @Test
    void conZoomObligatorioArrancaConZoom() {
        assertTrue(new ZoomObligatorio().conZoom(0));
    }

    @Test
    void laZetaDejaVerTodo20PasosYDespuesVuelveElZoomSolo() {
        ZoomObligatorio zoom = new ZoomObligatorio();

        zoom.apretarZ(5);

        assertFalse(zoom.conZoom(5));
        assertFalse(zoom.conZoom(24));
        assertEquals("Vista completa: quedan 1 pasos.", zoom.recordatorio(24));
        assertTrue(zoom.conZoom(25));
        assertEquals("", zoom.recordatorio(25));
    }

    @Test
    void laZetaMientrasSeVeTodoVuelveElZoomEnseguida() {
        ZoomObligatorio zoom = new ZoomObligatorio();
        zoom.apretarZ(5);

        assertEquals("Volvió el zoom.", zoom.apretarZ(8));

        assertTrue(zoom.conZoom(8));
    }

    @Test
    void soloSePuedeVerTodoTresVecesPorNivel() {
        ZoomObligatorio zoom = new ZoomObligatorio();
        for (int vez = 0; vez < ZoomObligatorio.VECES_POR_NIVEL; vez++) {
            int paso = vez * 100;
            zoom.apretarZ(paso);
            assertFalse(zoom.conZoom(paso));
        }

        String aviso = zoom.apretarZ(1000);

        assertTrue(zoom.conZoom(1000));
        assertEquals("Ya usaste las 3 vistas completas de este nivel.", aviso);
    }

    @Test
    void elAvisoDiceCuantasQuedan() {
        assertEquals("Vista completa por 20 pasos (te quedan 2 en este nivel).",
                new ZoomObligatorio().apretarZ(0));
    }
}
