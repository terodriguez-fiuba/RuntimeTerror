package ar.uba.fi.cb100.runtimeterror.presentacion;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import ar.uba.fi.cb100.runtimeterror.commons.ValidacionesUtiles;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;

/**
 * Los efectos de sonido y la música del juego. Cada mp3 está en resources/sonidos,
 * se carga una sola vez al crear el objeto y después se reproduce sin frenar el
 * juego. Si la máquina no tiene audio, no suena nada y el juego sigue igual.
 */
public class SonidosDelJuego {

//ATRIBUTOS DE CLASE --------------------------------------------------------------------------------------
    private static final String CARPETA = "/sonidos/";

    /**
     * Las primeras muestras de cada música son el silencio que agrega el
     * codificador mp3: el bucle vuelve a este punto y no al cero, así no se nota
     * el corte.
     */
    private static final int INICIO_DEL_BUCLE = 1105;

    /** Cuántos decibeles más baja suena la música, para que se escuchen los efectos. */
    private static final float MUSICA_MAS_BAJA = -10f;

//ATRIBUTOS -----------------------------------------------------------------------------------------------
    private final Map<String, Clip> efectos;
    private final Map<Dificultad, Clip> musicas;
    private final boolean hayAudio;
    private boolean tocaElSegundoPaso;
    private Clip musicaSonando;

//CONSTRUCTORES -------------------------------------------------------------------------------------------
    /**
     * Carga todos los efectos y las dos músicas: una tranquila para Fácil y Medio,
     * y una más cargada para Difícil. Si falta un archivo, avisa aunque la máquina
     * no tenga audio, así el error se ve en todas las máquinas.
     *
     * @throws IllegalStateException si falta un archivo o no se puede leer
     */
    public SonidosDelJuego() {
        this(hayAudioEnLaMaquina());
    }

    /**
     * Con conAudio en false solo revisa que estén todos los archivos, sin
     * decodificar ni abrir nada. Lo usan los tests que no necesitan que suene.
     */
    SonidosDelJuego(boolean conAudio) {
        this.efectos = new HashMap<>();
        this.musicas = new HashMap<>();
        this.hayAudio = conAudio;
        this.tocaElSegundoPaso = false;
        this.musicaSonando = null;
        cargar("paso");
        cargar("paso-2");
        cargar("cofre");
        cargar("golpe");
        cargar("victoria");
        cargar("derrota");
        // El número es dónde termina el bucle de cada música (sale del README de los sonidos).
        // Fácil y Medio comparten la música tranquila; Difícil tiene la más cargada.
        Clip musicaTranquila = cargarMusica("musica-1", 2470992);
        Clip musicaCargada = cargarMusica("musica-2", 2420304);
        musicas.put(Dificultad.FACIL, musicaTranquila);
        musicas.put(Dificultad.MEDIO, musicaTranquila);
        musicas.put(Dificultad.DIFICIL, musicaCargada);
    }

//METODOS DE COMPORTAMIENTO -------------------------------------------------------------------------------
    /**
     * Pone la música de esa dificultad, en bucle. Si ya está sonando esa, la deja
     * seguir; si sonaba otra, la corta.
     *
     * @param dificultad la dificultad del nivel que se está jugando
     * @throws IllegalArgumentException si la dificultad es nula
     */
    public void musica(Dificultad dificultad) {
        ValidacionesUtiles.validarDistintoDeNull(dificultad, "dificultad");
        Clip nueva = musicas.get(dificultad);
        if (nueva == musicaSonando) {
            return;
        }
        pararMusica();
        if (nueva == null) {
            return;
        }
        nueva.setFramePosition(0);
        nueva.loop(Clip.LOOP_CONTINUOUSLY);
        musicaSonando = nueva;
    }

    /** Corta la música que esté sonando (si no suena ninguna, no hace nada). */
    public void pararMusica() {
        if (musicaSonando != null) {
            musicaSonando.stop();
            musicaSonando = null;
        }
    }

    /** Un paso del héroe. Alterna entre los dos sonidos de paso para que no suene siempre igual. */
    public void paso() {
        reproducir(siguientePaso());
    }

    /** Se abrió un cofre. */
    public void cofre() {
        reproducir("cofre");
    }

    /** Un monstruo alcanzó al héroe. */
    public void golpe() {
        reproducir("golpe");
    }

    /** El héroe llegó a la salida. */
    public void ganar() {
        reproducir("victoria");
    }

    /** El héroe se quedó sin energía. */
    public void perder() {
        reproducir("derrota");
    }

    /**
     * Devuelve el nombre del sonido de paso que toca ahora y cambia al otro para
     * la próxima vez.
     */
    String siguientePaso() {
        String nombre = "paso";
        if (tocaElSegundoPaso) {
            nombre = "paso-2";
        }
        tocaElSegundoPaso = !tocaElSegundoPaso;
        return nombre;
    }

//METODOS PRIVADOS ----------------------------------------------------------------------------------------
    /**
     * Vuelve el sonido al principio y lo reproduce. Si ya estaba sonando, lo corta
     * y arranca de nuevo. Sin audio en la máquina, no hace nada.
     */
    private void reproducir(String nombre) {
        Clip clip = efectos.get(nombre);
        if (clip == null) {
            return;
        }
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    /**
     * Prueba si se puede abrir una línea de audio. En una máquina sin placa de
     * sonido (o en una terminal remota) no se puede, y el juego sigue en silencio.
     */
    private static boolean hayAudioEnLaMaquina() {
        try {
            Clip prueba = AudioSystem.getClip();
            prueba.close();
            return true;
        } catch (LineUnavailableException | IllegalArgumentException | SecurityException e) {
            System.err.println("No hay dispositivo de audio: el juego sigue sin sonido.");
            return false;
        }
    }

    /** Carga un efecto y lo guarda con su nombre. Sin audio no guarda nada. */
    private void cargar(String nombre) {
        Clip clip = abrir(nombre);
        if (clip != null) {
            efectos.put(nombre, clip);
        }
    }

    /**
     * Carga una música, le marca de dónde a dónde va el bucle y la baja de volumen.
     *
     * @param finDelBucle la última muestra del bucle; si el mp3 dio menos muestras, se usa la última que haya
     * @return la música lista para sonar, o null si la máquina no tiene audio
     */
    private Clip cargarMusica(String nombre, int finDelBucle) {
        Clip clip = abrir(nombre);
        if (clip == null) {
            return null;
        }
        clip.setLoopPoints(INICIO_DEL_BUCLE, Math.min(finDelBucle, clip.getFrameLength() - 1));
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl volumen = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            volumen.setValue(MUSICA_MAS_BAJA);
        }
        return clip;
    }

    /**
     * Busca el mp3 en resources/sonidos y, si hay audio, lo devuelve decodificado
     * en un Clip listo para sonar. Sin audio devuelve null.
     */
    private Clip abrir(String nombre) {
        InputStream archivo = SonidosDelJuego.class.getResourceAsStream(CARPETA + nombre + ".mp3");
        ValidacionesUtiles.validarEstadoFalso(archivo == null,
                "Falta el sonido " + nombre + ".mp3 en resources/sonidos");
        if (!hayAudio) {
            return null;
        }
        // El BufferedInputStream hace falta para que AudioSystem pueda mirar el principio
        // del archivo y reconocer que es un mp3.
        try (AudioInputStream mp3 = AudioSystem.getAudioInputStream(new BufferedInputStream(archivo))) {
            AudioInputStream pcm = AudioSystem.getAudioInputStream(formatoPcm(mp3.getFormat()), mp3);
            Clip clip = AudioSystem.getClip();
            clip.open(pcm);
            return clip;
        } catch (UnsupportedAudioFileException | IOException e) {
            throw new IllegalStateException("No se pudo leer el sonido " + nombre + ".mp3", e);
        } catch (LineUnavailableException e) {
            System.err.println("No se pudo abrir el sonido " + nombre + ": el juego sigue sin él.");
            return null;
        }
    }

    /**
     * El mp3 viene comprimido y la placa solo entiende PCM (las muestras sin
     * comprimir), así que se pide ese formato: 16 bits por muestra, con la misma
     * frecuencia y la misma cantidad de canales que el mp3.
     */
    private static AudioFormat formatoPcm(AudioFormat delMp3) {
        int canales = delMp3.getChannels();
        return new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, delMp3.getSampleRate(), 16,
                canales, canales * 2, delMp3.getSampleRate(), false);
    }
}
