package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.awt.Color;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.CeldaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Efecto;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Monstruo;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;


/**
 * Genera un BMP por paso y muestra el estado en la consola. Las teclas las lee TecladoPorConsola.
 *
 * <p>Dibuja con los sprites de imagenes/png_16, que miden lo mismo que una celda
 * por defecto (16 px). Si falta un sprite, ese elemento se dibuja con su color
 * plano, como hace también {@link VistaGrafica}.</p>
 */
public class VistaBmp implements Vista {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    private static final int TAM_CELDA_POR_DEFECTO = 16;
    private static final String CARPETA_POR_DEFECTO = "salida/";
    private static final String CARPETA_DE_SPRITES_POR_DEFECTO = Sprites.PNG_16;
    private static final int FRACCION_MARGEN_COFRE = 4;

    private static final String SPRITE_COFRE = "cofre.png";
    private static final String SPRITE_HEROE = "heroe.png";
    private static final String SPRITE_DORMIDO = "dormido.png";
    private static final String SPRITE_ESCUDO_ACTIVO = "escudo_activo.png";
    private static final String EXTENSION_DE_SPRITE = ".png";

    private static final Color COLOR_PARED = new Color(67, 62, 86);
    private static final Color COLOR_PISO = new Color(43, 35, 33);
    private static final Color COLOR_AGUA = new Color(31, 101, 133);
    private static final Color COLOR_LAVA = new Color(232, 101, 26);
    private static final Color COLOR_SALIDA = new Color(47, 168, 100);
    private static final Color COLOR_ESCALERA = new Color(160, 140, 216);
    private static final Color COLOR_PASILLO = new Color(94, 58, 28);
    private static final Color COLOR_PASILLO_CERRADO = new Color(62, 72, 98);
    private static final Color COLOR_COFRE = new Color(217, 166, 58);
    private static final Color COLOR_HEROE = new Color(220, 230, 245);
    private static final Color COLOR_MONSTRUO = new Color(198, 40, 40);
    private static final Color COLOR_DESCONOCIDO = Color.MAGENTA;
    private static final Color COLOR_FONDO_ENERGIA = Color.BLACK;
    private static final Color COLOR_TEXTO_ENERGIA = Color.WHITE;
    private static final int MARGEN_TEXTO_ENERGIA = 4;
    private static final Color COLOR_RECTANGULO_ENERGIA = new Color(88, 196, 88);
    private static final int ENERGIA_POR_RECTANGULO = 10;
    private static final int FRACCION_ANCHO_RECTANGULO = 4;
    private static final String FORMATO_DE_PASO = "paso-%04d.bmp";
    private static final String PATRON_DE_PASOS = "paso-*.bmp";

    private static final int LINEAS_DE_BITACORA = 3;

    private static final char CONSOLA_HEROE = '@';
    private static final char CONSOLA_MONSTRUO = 'M';
    private static final char CONSOLA_COFRE = 'C';
    private static final String CONSOLA_REFERENCIAS =
            "@ vos   M monstruo   C cofre   S salida   # pared   ~ agua   ^ lava   H escalera   P/X pasillo abierto/cerrado";

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final int tamCelda;
    private final String carpeta;
    private final TecladoPorConsola teclado;
    private final Map<Character, Color> colores;
    /** La última partida que se mostró, para saber cuándo empieza otra. */
    private PartidaDeMazmorra partidaAnterior;
    /** De dónde se leen los sprites, o null para dibujar todo con colores planos. */
    private final String carpetaDeSprites;
    private final Map<Character, String> spritesDeCeldas;
    /** Los sprites ya leídos (archivo → imagen). Guarda también los que faltan, con null, para no buscarlos otra vez. */
    private final Map<String, BufferedImage> sprites;
    /** Cuántos mensajes de la bitácora ya se mostraron en la consola: solo se muestran los nuevos. */
    private int mensajesMostrados;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Crea la vista con el tamaño de celda, la carpeta de salida y los sprites por defecto.
     */
    public VistaBmp() {
        this(TAM_CELDA_POR_DEFECTO, CARPETA_POR_DEFECTO, CARPETA_DE_SPRITES_POR_DEFECTO);
    }

    /**
     * Crea la vista con un tamaño de celda y una carpeta de salida propios, sin sprites:
     * todo se dibuja con colores planos.
     * @param tamCelda lado de cada celda en píxeles, mayor que cero
     * @param carpeta carpeta donde se guardan los BMP, no nula ni vacía
     */
    public VistaBmp(int tamCelda, String carpeta) {
        this(tamCelda, carpeta, null);
    }

    /**
     * Crea la vista con un tamaño de celda, una carpeta de salida y una carpeta de sprites propios.
     * @param tamCelda lado de cada celda en píxeles, mayor que cero
     * @param carpeta carpeta donde se guardan los BMP, no nula ni vacía
     * @param carpetaDeSprites carpeta de recursos con los PNG (por ejemplo "/imagenes/png_16/"),
     *                         o null para usar solo colores planos; no puede estar vacía
     */
    public VistaBmp(int tamCelda, String carpeta, String carpetaDeSprites) {
        ValidacionesUtiles.esMayorQueCero(tamCelda, "tamaño de celda");
        ValidacionesUtiles.validarDistintoDeNull(carpeta, "carpeta");
        ValidacionesUtiles.validarFalso(carpeta.isBlank(), "La carpeta no puede estar vacía.");
        ValidacionesUtiles.validarFalso(carpetaDeSprites != null && carpetaDeSprites.isBlank(),
                "La carpeta de sprites no puede estar vacía.");

        this.tamCelda = tamCelda;
        this.carpeta = carpeta;
        this.teclado = new TecladoPorConsola();
        this.colores = new HashMap<>();
        this.partidaAnterior = null;
        this.carpetaDeSprites = carpetaDeSprites;
        this.spritesDeCeldas = new HashMap<>();
        this.sprites = new HashMap<>();
        this.mensajesMostrados = 0;
        cargarColores();
        cargarSpritesDeCeldas();
    }

//METODOS DE VISTA ----------------------------------------------------------------------------------------
    /**
     * Guarda el BMP del plano válido en carpeta/paso-NNNN.bmp. Si la partida no es la que se
     * mostró antes (una nueva, el siguiente nivel de la carrera o una retomada), primero borra
     * los BMP desde su paso en adelante.
     * @param partida estado de la partida a dibujar
     * @throws IllegalArgumentException si la partida es nula
     */
    @Override
    public void mostrar(PartidaDeMazmorra partida) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        BufferedImage imagen = new BufferedImage(partida.planoActual().getColumnas() * tamCelda,
                partida.planoActual().getFilas() * tamCelda + tamCelda, BufferedImage.TYPE_INT_RGB); // +tamCelda para la franja de energía.

        dibujarCeldas(imagen, partida);
        dibujarPersonajes(imagen, partida);
        dibujarEnergia(imagen, partida);

        // El número es el paso de la partida: paso-0000 es el inicio, con el héroe sin moverse.
        String nombreArchivo = String.format(FORMATO_DE_PASO, partida.pasoActual());
        try {
            Files.createDirectories(Path.of(carpeta));
            if (partida != partidaAnterior) {
                borrarPasosDesde(nombreArchivo);
                partidaAnterior = partida;
            }
            ImageIO.write(imagen, "bmp", new File(carpeta, nombreArchivo));
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar " + nombreArchivo, e);
        }
    }

    /**
     * Muestra el estado en la consola y le pide el comando a TecladoPorConsola.
     * @param partida partida activa
     * @return comando ingresado por el jugador
     * @throws IllegalArgumentException si la partida es nula
     */
    @Override
    public Comando leerComando(PartidaDeMazmorra partida) {
        ValidacionesUtiles.validarDistintoDeNull(partida, "partida");
        imprimirEstado(partida);
        return teclado.leerComando(partida.mochila());
    }

    /**
     * Muestra en consola el puntaje final y hasta diez entradas del ranking.
     * @param puntaje puntaje de la partida terminada
     * @param top10 entradas ordenadas del ranking
     * @throws IllegalArgumentException si el puntaje es nulo
     */
    @Override
    public void mostrarFin(Puntaje puntaje, List<EntradaDeRanking> top10) {
        ValidacionesUtiles.validarDistintoDeNull(puntaje, "puntaje");
        imprimirPuntaje(puntaje);

        System.out.println("===== RANKING =====");
        if (top10 == null || top10.isEmpty()) {
            System.out.println("Todavía no hay entradas en el ranking.");
            return;
        }

        List<EntradaDeRanking> entradas = top10.subList(0, Math.min(10, top10.size()));
        String formato = armarFormato(entradas);

        System.out.printf(formato, "#", "Nombre", "Puntaje", "Dificultad", "Fecha");
        imprimirEntradas(entradas, formato);
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Carga el color plano de cada símbolo de celda, según colores_planos.md.
     */
    private void cargarColores() {
        colores.put('#', COLOR_PARED);
        colores.put('.', COLOR_PISO);
        colores.put('~', COLOR_AGUA);
        colores.put('^', COLOR_LAVA);
        colores.put('S', COLOR_SALIDA);
        colores.put('H', COLOR_ESCALERA);
        colores.put('P', COLOR_PASILLO);
        colores.put('X', COLOR_PASILLO_CERRADO);
    }

    /**
     * Carga el nombre del sprite de cada símbolo de celda, según colores_planos.md.
     * Son los mismos símbolos que los de cargarColores.
     */
    private void cargarSpritesDeCeldas() {
        spritesDeCeldas.put('#', "pared.png");
        spritesDeCeldas.put('.', "piso.png");
        spritesDeCeldas.put('~', "agua.png");
        spritesDeCeldas.put('^', "lava.png");
        spritesDeCeldas.put('S', "salida.png");
        spritesDeCeldas.put('H', "escalera.png");
        spritesDeCeldas.put('P', "pasillo.png");
        spritesDeCeldas.put('X', "pasillo_cerrado.png");
    }

    /**
     * Borra el BMP indicado y los de pasos posteriores. Una partida nueva empieza en el paso 0,
     * así que se borran todos. Si la partida se retomó, quedan los de antes de guardarla, que
     * son el comienzo de la película. Los nombres se pueden comparar como texto porque el
     * número tiene ceros a la izquierda.
     * @param primero nombre del primer BMP que se borra
     * @throws IOException si no se puede leer la carpeta o borrar un archivo
     */
    private void borrarPasosDesde(String primero) throws IOException {
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(Path.of(carpeta), PATRON_DE_PASOS)) {
            for (Path archivo : archivos) {
                if (archivo.getFileName().toString().compareTo(primero) >= 0) {
                    Files.delete(archivo);
                }
            }
        }
    }

    /**
     * Devuelve el color asociado al símbolo de una celda.
     * @param simbolo símbolo a representar
     * @return color de la celda, o COLOR_DESCONOCIDO si el símbolo no tiene color cargado
     */
    private Color colorDe(char simbolo) {
        Color color = colores.get(simbolo);
        if (color == null) {
            return COLOR_DESCONOCIDO;
        }
        return color;
    }

    /**
     * Dibuja el terreno de la partida en una imagen con dimensiones suficientes. Cada celda va
     * con su sprite; si no lo hay, con su color plano.
     * @param imagen superficie de dibujo
     * @param partida estado que aporta el terreno
     */
    private void dibujarCeldas(BufferedImage imagen, PartidaDeMazmorra partida) {
        Plano plano = partida.planoActual();
        Graphics2D lapiz = crearLapiz(imagen);

        for (int fila = 0; fila < plano.getFilas(); fila++) {
            for (int columna = 0; columna < plano.getColumnas(); columna++) {
                // Las posiciones del plano empiezan en 1; los píxeles, en 0.
                Posicion posicionActual = new Posicion(fila + 1, columna + 1);
                CeldaDeMazmorra celda = plano.celdaEn(posicionActual);
                int x = columna * tamCelda;
                int y = fila * tamCelda;
                // Si el símbolo no tiene sprite, get da null y spriteDe también: queda el color plano.
                BufferedImage sprite = spriteDe(spritesDeCeldas.get(celda.simbolo()));
                if (sprite != null) {
                    dibujarSprite(lapiz, sprite, x, y);
                } else {
                    lapiz.setColor(colorDe(celda.simbolo()));
                    lapiz.fillRect(x, y, tamCelda, tamCelda);
                }
            }
        }

        lapiz.dispose();
    }

    /**
     * Dibuja los personajes de la partida sobre el terreno, cada uno con su sprite o, si no lo
     * hay, con su forma de color plano. El orden es el de colores_planos.md: cofres, monstruos
     * (con la marca de dormido) y, arriba de todo, el héroe (con el aura del escudo).
     * @param imagen superficie de dibujo
     * @param partida estado que aporta las posiciones
     */
    private void dibujarPersonajes(BufferedImage imagen, PartidaDeMazmorra partida) {
        Plano plano = partida.planoActual();
        Graphics2D lapiz = crearLapiz(imagen);

        for (int fila = 0; fila < plano.getFilas(); fila++) {
            for (int columna = 0; columna < plano.getColumnas(); columna++) {
                // Las posiciones del plano empiezan en 1; los píxeles, en 0.
                Posicion posicionActual = new Posicion(fila + 1, columna + 1);
                int x = columna * tamCelda;
                int y = fila * tamCelda;
                if (plano.cofres().en(posicionActual) != null) {
                    dibujarCofre(lapiz, x, y);
                }
                Monstruo monstruo = plano.monstruos().en(posicionActual);
                if (monstruo != null) {
                    dibujarMonstruo(lapiz, monstruo, x, y);
                }
            }
        }

        Posicion posicionHeroe = partida.ubicacionHeroe().posicion(); //Después de los bucles, para que quede por encima de todo.
        dibujarHeroe(lapiz, partida.heroe(), (posicionHeroe.columna() - 1) * tamCelda,
                (posicionHeroe.fila() - 1) * tamCelda);

        lapiz.dispose();
    }

    /**
     * Dibuja un cofre en la celda que empieza en (x, y).
     * @param lapiz lápiz de la imagen
     * @param x x de la esquina de la celda
     * @param y y de la esquina de la celda
     */
    private void dibujarCofre(Graphics2D lapiz, int x, int y) {
        BufferedImage sprite = spriteDe(SPRITE_COFRE);
        if (sprite != null) {
            dibujarSprite(lapiz, sprite, x, y);
            return;
        }
        int margen = tamCelda / FRACCION_MARGEN_COFRE;
        int lado = tamCelda - (2 * margen);
        lapiz.setColor(COLOR_COFRE);
        // Cuadrado más chico que la celda, centrado: el margen lo corre de la esquina.
        lapiz.fillRect(x + margen, y + margen, lado, lado);
    }

    /**
     * Dibuja un monstruo en la celda que empieza en (x, y), con el sprite de su tipo
     * (ERRANTE → errante.png): no hace falta preguntar de qué clase es. Si está dormido,
     * lleva la marca encima (solo con sprites: en el BMP plano no hay marca).
     * @param lapiz lápiz de la imagen
     * @param monstruo monstruo a dibujar
     * @param x x de la esquina de la celda
     * @param y y de la esquina de la celda
     */
    private void dibujarMonstruo(Graphics2D lapiz, Monstruo monstruo, int x, int y) {
        BufferedImage sprite = spriteDe(monstruo.tipo().toLowerCase() + EXTENSION_DE_SPRITE);
        if (sprite != null) {
            dibujarSprite(lapiz, sprite, x, y);
        } else {
            lapiz.setColor(COLOR_MONSTRUO);
            lapiz.fillOval(x, y, tamCelda, tamCelda);
        }

        BufferedImage marcaDeDormido = spriteDe(SPRITE_DORMIDO);
        if (monstruo.estaDormido() && marcaDeDormido != null) {
            dibujarSprite(lapiz, marcaDeDormido, x, y);
        }
    }

    /**
     * Dibuja al héroe en la celda que empieza en (x, y). Con el Escudo activo lleva el aura
     * (solo con sprites: en el BMP plano no hay aura).
     * @param lapiz lápiz de la imagen
     * @param heroe héroe de la partida
     * @param x x de la esquina de la celda
     * @param y y de la esquina de la celda
     */
    private void dibujarHeroe(Graphics2D lapiz, Heroe heroe, int x, int y) {
        BufferedImage sprite = spriteDe(SPRITE_HEROE);
        if (sprite != null) {
            dibujarSprite(lapiz, sprite, x, y);
        } else {
            lapiz.setColor(COLOR_HEROE);
            lapiz.fillOval(x, y, tamCelda, tamCelda);
        }

        BufferedImage aura = spriteDe(SPRITE_ESCUDO_ACTIVO);
        if (tieneEscudo(heroe) && aura != null) {
            dibujarSprite(lapiz, aura, x, y);
        }
    }

    /**
     * Se pregunta a los efectos qué hacen, no qué clase son: cualquier efecto que absorba
     * el próximo golpe se muestra como escudo.
     * @param heroe héroe de la partida
     * @return true si algún efecto activo absorbe el próximo golpe
     */
    private boolean tieneEscudo(Heroe heroe) {
        for (Efecto efecto : heroe.getEfectos()) {
            if (efecto.absorbeGolpe()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Crea el lápiz de la imagen, configurado para que los sprites se agranden o achiquen
     * sin suavizar: el pixel-art queda nítido con cualquier tamaño de celda.
     * @param imagen superficie de dibujo
     * @return el lápiz; hay que soltarlo con dispose al terminar
     */
    private Graphics2D crearLapiz(BufferedImage imagen) {
        Graphics2D lapiz = imagen.createGraphics();
        lapiz.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        return lapiz;
    }

    /**
     * Dibuja un sprite ocupando la celda que empieza en (x, y). Si el sprite tiene partes
     * transparentes, ahí se sigue viendo lo que ya estaba dibujado (por ejemplo, el piso).
     * @param lapiz lápiz de la imagen
     * @param sprite imagen a dibujar
     * @param x x de la esquina de la celda
     * @param y y de la esquina de la celda
     */
    private void dibujarSprite(Graphics2D lapiz, BufferedImage sprite, int x, int y) {
        lapiz.drawImage(sprite, x, y, tamCelda, tamCelda, null);
    }

    /**
     * Devuelve un sprite, leyéndolo del disco solo la primera vez que se lo pide.
     * @param archivo nombre del PNG, por ejemplo "piso.png", o null si el elemento no tiene sprite
     * @return la imagen, o null si la vista no usa sprites, si archivo es null o si el PNG no está
     */
    private BufferedImage spriteDe(String archivo) {
        if (carpetaDeSprites == null || archivo == null) {
            return null;
        }
        // containsKey y no get: un sprite que falta queda guardado con null y no se busca de nuevo.
        if (!sprites.containsKey(archivo)) {
            sprites.put(archivo, Sprites.leer(carpetaDeSprites, archivo));
        }
        return sprites.get(archivo);
    }

    /**
     * Dibuja la energía de la partida en el espacio reservado de la imagen: el texto
     * "Energía: actual/máxima" y, al lado, los rectángulos.
     * @param imagen superficie de dibujo
     * @param partida estado que aporta la energía
     */
    private void dibujarEnergia(BufferedImage imagen, PartidaDeMazmorra partida) {
        Graphics2D lapiz = imagen.createGraphics();

        // La franja es lo que sobra de la imagen debajo del plano.
        int inicioFranja = partida.planoActual().getFilas() * tamCelda;
        int altoFranja = imagen.getHeight() - inicioFranja;

        lapiz.setColor(COLOR_FONDO_ENERGIA);
        lapiz.fillRect(0, inicioFranja, imagen.getWidth(), altoFranja);

        // drawString toma la y de la base de las letras, no de arriba: por eso se suma el ascent.
        // Con el tope al lado ("70/100") se ve cuánta energía falta, no solo cuánta queda.
        String texto = "Energía: " + partida.heroe().getEnergia() + "/" + partida.heroe().getEnergiaMaxima();
        FontMetrics medidas = lapiz.getFontMetrics();
        int baseTexto = inicioFranja + (altoFranja - medidas.getHeight()) / 2 + medidas.getAscent();

        lapiz.setColor(COLOR_TEXTO_ENERGIA);
        lapiz.drawString(texto, MARGEN_TEXTO_ENERGIA, baseTexto);

        int inicioRectangulos = MARGEN_TEXTO_ENERGIA + medidas.stringWidth(texto) + MARGEN_TEXTO_ENERGIA;
        dibujarRectangulosDeEnergia(lapiz, partida.heroe().getEnergia(), inicioRectangulos, inicioFranja,
                altoFranja, imagen.getWidth());

        lapiz.dispose();
    }

    /**
     * Dibuja un rectángulo por cada ENERGIA_POR_RECTANGULO puntos de energía, de izquierda a derecha.
     * Si queda energía que no llega a completar uno, igual se dibuja. Los que no entran en el ancho
     * de la imagen no se dibujan.
     * @param lapiz lápiz de la imagen
     * @param energia energía del héroe
     * @param inicioX x del primer rectángulo
     * @param inicioFranja y donde empieza la franja de energía
     * @param altoFranja alto de la franja de energía
     * @param anchoImagen ancho total de la imagen
     */
    private void dibujarRectangulosDeEnergia(Graphics2D lapiz, int energia, int inicioX, int inicioFranja,
                                             int altoFranja, int anchoImagen) {
        // Se redondea para arriba: con 87 de energía son 9 rectángulos.
        int cantidad = (energia + ENERGIA_POR_RECTANGULO - 1) / ENERGIA_POR_RECTANGULO;
        int ancho = Math.max(1, tamCelda / FRACCION_ANCHO_RECTANGULO);
        int separacion = Math.max(1, ancho / 2);
        int alto = Math.max(1, altoFranja / 2);
        int y = inicioFranja + (altoFranja - alto) / 2;

        lapiz.setColor(COLOR_RECTANGULO_ENERGIA);
        int x = inicioX;
        for (int i = 0; i < cantidad && x + ancho <= anchoImagen; i++) {
            lapiz.fillRect(x, y, ancho, alto);
            x += ancho + separacion;
        }
    }

    /**
     * Imprime en consola el plano, la energía, el paso, los efectos activos y los mensajes nuevos
     * de la bitácora.
     * @param partida partida activa
     */
    private void imprimirEstado(PartidaDeMazmorra partida) {
        System.out.println();
        imprimirPlano(partida);
        System.out.printf("Energía: %d   Paso: %d%n", partida.heroe().getEnergia(), partida.pasoActual());

        for (Efecto efecto : partida.heroe().getEfectos()) {
            System.out.printf("  %s: %s%n", efecto.tipo(),
                    textoDePasosRestantes(partida.pasosRestantes(efecto)));
        }

        imprimirMensajesNuevos(partida);
    }

    /**
     * Imprime el plano actual con un carácter por celda, para poder jugar mirando la consola.
     * Encima del terreno van los cofres, los monstruos y el héroe, en ese orden. Abajo, las
     * referencias.
     * @param partida partida activa
     */
    private void imprimirPlano(PartidaDeMazmorra partida) {
        Plano plano = partida.planoActual();
        Posicion posicionHeroe = partida.ubicacionHeroe().posicion();

        for (int fila = 1; fila <= plano.getFilas(); fila++) {
            StringBuilder linea = new StringBuilder();
            for (int columna = 1; columna <= plano.getColumnas(); columna++) {
                // Un espacio entre celdas: así el plano se ve más cuadrado en la consola.
                linea.append(caracterDe(plano, new Posicion(fila, columna), posicionHeroe)).append(' ');
            }
            System.out.println(linea.toString().stripTrailing());
        }
        System.out.println(CONSOLA_REFERENCIAS);
    }

    /**
     * Devuelve el carácter de una celda en la consola: lo que esté más arriba (héroe, monstruo,
     * cofre) y, si no hay nada, el símbolo del terreno.
     * @param plano plano actual
     * @param posicion celda a mostrar
     * @param posicionHeroe dónde está el héroe
     * @return el carácter de esa celda
     */
    private char caracterDe(Plano plano, Posicion posicion, Posicion posicionHeroe) {
        if (posicion.equals(posicionHeroe)) {
            return CONSOLA_HEROE;
        }
        if (plano.monstruos().en(posicion) != null) {
            return CONSOLA_MONSTRUO;
        }
        if (plano.cofres().en(posicion) != null) {
            return CONSOLA_COFRE;
        }
        return plano.celdaEn(posicion).simbolo();
    }

    /**
     * Imprime solo los mensajes de la bitácora que todavía no se mostraron (como mucho los
     * últimos LINEAS_DE_BITACORA). Así un aviso aparece una vez, en el paso en que pasó, y no
     * queda repetido en los pasos siguientes.
     * @param partida partida activa
     */
    private void imprimirMensajesNuevos(PartidaDeMazmorra partida) {
        int nuevos = partida.bitacora().cantidad() - mensajesMostrados;
        for (String linea : partida.bitacora().ultimos(Math.min(Math.max(0, nuevos), LINEAS_DE_BITACORA))) {
            System.out.println("  > " + linea);
        }
        mensajesMostrados = partida.bitacora().cantidad();
    }

    /**
     * Devuelve el texto que acompaña a un efecto según los pasos que le quedan.
     * @param pasosRestantes pasos que le quedan al efecto, o null si no tiene fin programado
     * @return "activo" si no vence, o la cantidad de pasos que le quedan
     */
    private String textoDePasosRestantes(Integer pasosRestantes) {
        if (pasosRestantes == null) {
            return "activo";
        }
        return String.valueOf(pasosRestantes) + " pasos";
    }

    /**
     * Imprime en consola los cofres abiertos, la energía restante, los pasos y el puntaje total.
     * @param puntaje puntaje de la partida terminada
     */
    private void imprimirPuntaje(Puntaje puntaje) {
        System.out.println();
        System.out.println("===== FIN DE LA PARTIDA =====");
        System.out.printf("%-18s%d%n", "Cofres abiertos:", puntaje.cofresAbiertos());
        System.out.printf("%-18s%d%n", "Energía restante:", puntaje.energiaRestante());
        System.out.printf("%-18s%d%n", "Pasos dados:", puntaje.pasos());
        System.out.printf("%-18s%d%n", "PUNTAJE TOTAL:", puntaje.total());
        System.out.println();
    }

    /**
     * Arma el formato de fila del ranking para usar con printf. Cada columna mide lo mismo que
     * su texto más largo, encabezado incluido. El texto se alinea a la izquierda y los números a
     * la derecha, con dos espacios entre columnas.
     * @param entradas entradas del ranking que se van a imprimir
     * @return formato con las columnas posición, nombre, puntaje, dificultad y fecha
     */
    private String armarFormato(List<EntradaDeRanking> entradas) {
        int anchoPosicion = String.valueOf(entradas.size()).length();
        int anchoNombre = "Nombre".length();
        int anchoPuntaje = "Puntaje".length();
        int anchoDificultad = "Dificultad".length();
        for (EntradaDeRanking entrada : entradas) {
            anchoNombre = Math.max(anchoNombre, String.valueOf(entrada.nombreParaMostrar()).length());
            anchoPuntaje = Math.max(anchoPuntaje, String.valueOf(entrada.puntaje()).length());
            anchoDificultad = Math.max(anchoDificultad, String.valueOf(entrada.dificultad()).length());
        }

        return "%-" + anchoPosicion + "s  %-" + anchoNombre + "s  %" + anchoPuntaje
                + "s  %-" + anchoDificultad + "s  %s%n";
    }

    /**
     * Imprime en consola una fila por entrada del ranking, numeradas desde 1.
     * @param entradas entradas ordenadas del ranking a imprimir
     * @param formato formato de fila devuelto por armarFormato
     */
    private void imprimirEntradas(List<EntradaDeRanking> entradas, String formato) {
        for (int i = 0; i < entradas.size(); i++) {
            EntradaDeRanking entrada = entradas.get(i);
            System.out.printf(formato, i + 1, entrada.nombreParaMostrar(), entrada.puntaje(),
                    entrada.dificultad(), entrada.fecha());
        }
    }
}
