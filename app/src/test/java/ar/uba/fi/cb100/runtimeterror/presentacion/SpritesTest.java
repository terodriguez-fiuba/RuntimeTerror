package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

class SpritesTest {

    @Test
    void encuentraLosSpritesDeLaVentana() {
        for (String archivo : new String[]{"pared.png", "piso.png", "agua.png", "lava.png", "salida.png",
                "escalera.png", "pasillo.png", "cofre.png", "heroe.png", "errante.png", "cazador.png",
                "dormilon.png", "guardian.png", "ladron.png", "dormido.png", "escudo_activo.png"}) {
            Path imagen = Sprites.buscar(archivo);
            assertNotNull(imagen, archivo);
            assertTrue(Files.exists(imagen), archivo);
        }
    }

    @Test
    void siElSpriteNoExisteDevuelveNull() {
        assertNull(Sprites.buscar("no-existe.png"));
    }

    @Test
    void leeLosSpritesDelBmpConSuTamanioOriginal() {
        BufferedImage piso = Sprites.leer(Sprites.PNG_16, "piso.png");

        assertNotNull(piso);
        assertEquals(16, piso.getWidth());
        assertEquals(16, piso.getHeight());
    }

    @Test
    void siElSpriteALeerNoExisteDevuelveNull() {
        assertNull(Sprites.leer(Sprites.PNG_16, "no-existe.png"));
        assertNull(Sprites.leer("/imagenes/no-existe/", "piso.png"));
    }
}
