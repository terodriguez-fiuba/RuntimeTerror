package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;

import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.runtimeterror.datos.Carrera;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;
import ar.uba.fi.cb100.runtimeterror.presentacion.MapaDeNiveles.EstadoDelNivel;

class MapaDeNivelesTest {

    @Test
    void losNivelesAnterioresEstanSuperadosYLosQueSiguenAlActualBloqueados() {
        assertEquals(EstadoDelNivel.SUPERADO, EstadoDelNivel.de(2, 4));
        assertEquals(EstadoDelNivel.ACTUAL, EstadoDelNivel.de(4, 4));
        assertEquals(EstadoDelNivel.BLOQUEADO, EstadoDelNivel.de(5, 4));
    }

    @Test
    void cadaEstadoTieneSuPropioColor() {
        assertNotEquals(EstadoDelNivel.SUPERADO.relleno(), EstadoDelNivel.ACTUAL.relleno());
        assertNotEquals(EstadoDelNivel.ACTUAL.relleno(), EstadoDelNivel.BLOQUEADO.relleno());
        assertNotEquals(EstadoDelNivel.SUPERADO.relleno(), EstadoDelNivel.BLOQUEADO.relleno());
    }

    @Test
    void losNivelesVanEnZigzagDeIzquierdaADerecha() {
        List<Point2D> centros = MapaDeNiveles.centros(1000, 400, 10);

        assertEquals(10, centros.size());
        for (int i = 0; i + 1 < centros.size(); i++) {
            assertTrue(centros.get(i).getX() < centros.get(i + 1).getX());
            assertNotEquals(centros.get(i).getY(), centros.get(i + 1).getY());
        }
        assertEquals(centros.get(0).getY(), centros.get(2).getY());
    }

    @Test
    void seDibujaSinErroresEnCualquierNivel() {
        Carrera carrera = Carrera.completa();
        for (int nivel = 0; nivel < carrera.cantidadDeNiveles(); nivel++) {
            BufferedImage imagen = new BufferedImage(1100, 380, BufferedImage.TYPE_INT_ARGB);
            MapaDeNiveles mapa = new MapaDeNiveles(carrera);
            mapa.setSize(1100, 380);
            Graphics2D g = imagen.createGraphics();
            mapa.paint(g);
            g.dispose();
            if (carrera.haySiguiente()) {
                carrera = carrera.siguiente(new Puntaje(1, 10, 5));
            }
        }
    }
}
