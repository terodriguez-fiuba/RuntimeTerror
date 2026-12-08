package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystemNotFoundException;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/**
 * Busca los sprites de las vistas (app/src/main/resources/imagenes).
 *
 * <p>{@link VistaGrafica} usa los de png_64 con {@link #buscar(String)};
 * {@link VistaBmp} usa los de png_16 con {@link #leer(String, String)}. Si una
 * imagen no está, se devuelve null y la vista dibuja ese elemento con su color
 * plano: el juego nunca se cae por un sprite que falta.</p>
 */
final class Sprites {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    /** Sprites de 64 x 64 px, para la ventana. */
    static final String PNG_64 = "/imagenes/png_64/";
    /** Sprites de 16 x 16 px (el tamaño original del dibujo), para los BMP. */
    static final String PNG_16 = "/imagenes/png_16/";
    private static final String CARPETA = PNG_64;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    private Sprites() {
        // Solo métodos de clase.
    }

//METODOS DE CLASE ----------------------------------------------------------------------------------------
    /**
     * Pre: archivo es el nombre de un PNG, por ejemplo "piso.png".
     * Post: devuelve dónde está la imagen, o null si no está (o si el juego corre
     *       desde un .jar, donde las imágenes no son archivos sueltos).
     */
    static Path buscar(String archivo) {
        URL url = Sprites.class.getResource(CARPETA + archivo);
        if (url == null) {
            return null;
        }
        try {
            return Path.of(url.toURI());
        } catch (URISyntaxException | FileSystemNotFoundException | IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Lee un sprite y lo devuelve ya cargado en memoria.
     *
     * <p>A diferencia de buscar, lee el archivo como un recurso (getResourceAsStream),
     * así que anda también cuando el juego corre desde un .jar.</p>
     *
     * @param carpeta carpeta de los sprites, por ejemplo {@link #PNG_16}
     * @param archivo nombre del PNG, por ejemplo "piso.png"
     * @return la imagen, o null si no está o no se puede leer como imagen
     */
    static BufferedImage leer(String carpeta, String archivo) {
        try (InputStream entrada = Sprites.class.getResourceAsStream(carpeta + archivo)) {
            if (entrada == null) {
                return null;
            }
            return ImageIO.read(entrada);   // ImageIO.read devuelve null si no es una imagen
        } catch (IOException e) {
            return null;
        }
    }
}
