package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.contenidos.Llave;

class TecladoPorConsolaTest {

    private final InputStream entradaOriginal = System.in;
    private final PrintStream salidaOriginal = System.out;
    private ByteArrayOutputStream consola;

    @BeforeEach
    void capturarLaConsola() {
        consola = new ByteArrayOutputStream();
        System.setOut(new PrintStream(consola, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restaurarLaConsola() {
        System.setIn(entradaOriginal);
        System.setOut(salidaOriginal);
    }

    private String textoDeConsola() {
        return consola.toString(StandardCharsets.UTF_8);
    }

    /**
     * Crea el teclado después de cargar las líneas: el Scanner se arma en el constructor.
     */
    private TecladoPorConsola tecladoCon(String lineas) {
        System.setIn(new ByteArrayInputStream(lineas.getBytes(StandardCharsets.UTF_8)));
        return new TecladoPorConsola();
    }

    @Test
    void cadaTeclaDeMovimientoSeTraduceASuDireccion() {
        TecladoPorConsola teclado = tecladoCon("w\ns\na\nd\n");
        Mochila mochila = new Mochila();

        assertEquals(Comando.mover(Direccion.ARRIBA), teclado.leerComando(mochila));
        assertEquals(Comando.mover(Direccion.ABAJO), teclado.leerComando(mochila));
        assertEquals(Comando.mover(Direccion.IZQUIERDA), teclado.leerComando(mochila));
        assertEquals(Comando.mover(Direccion.DERECHA), teclado.leerComando(mochila));
    }

    @Test
    void esperarGuardarYSalirTienenSuTecla() {
        TecladoPorConsola teclado = tecladoCon("e\ng\nq\n");
        Mochila mochila = new Mochila();

        assertEquals(Comando.esperar(), teclado.leerComando(mochila));
        assertEquals(Comando.guardar(), teclado.leerComando(mochila));
        assertEquals(Comando.salir(), teclado.leerComando(mochila));
    }

    @Test
    void losTrucosVanConUnSignoDeExclamacionAdelante() {
        TecladoPorConsola teclado = tecladoCon("!e\n!m\n!f\n");
        Mochila mochila = new Mochila();

        assertEquals(Comando.trucoDeEnergia(), teclado.leerComando(mochila));
        assertEquals(Comando.trucoDeMonstruos(), teclado.leerComando(mochila));
        assertEquals(Comando.trucoDeAgua(), teclado.leerComando(mochila));
    }

    @Test
    void laTeclaSeAceptaEnMayusculaYConEspacios() {
        TecladoPorConsola teclado = tecladoCon("  W \n");

        assertEquals(Comando.mover(Direccion.ARRIBA), teclado.leerComando(new Mochila()));
    }

    @Test
    void unaTeclaNoValidaAvisaYVuelveAPedir() {
        TecladoPorConsola teclado = tecladoCon("x\nq\n");

        Comando comando = teclado.leerComando(new Mochila());

        assertEquals(Comando.salir(), comando);
        assertTrue(textoDeConsola().contains("Tecla no válida: x"));
    }

    @Test
    void usarConLaMochilaVaciaAvisaYVuelveAPedir() {
        TecladoPorConsola teclado = tecladoCon("u\ne\n");

        Comando comando = teclado.leerComando(new Mochila());

        assertEquals(Comando.esperar(), comando);
        assertTrue(textoDeConsola().contains("La mochila está vacía."));
        assertFalse(textoDeConsola().contains("Tecla no válida"));
    }

    @Test
    void usarMuestraLaMochilaYDevuelveElObjetoElegido() {
        TecladoPorConsola teclado = tecladoCon("u\nLLAVE\n");
        Mochila mochila = new Mochila();
        mochila.agregar(new Llave());

        Comando comando = teclado.leerComando(mochila);

        assertEquals(Comando.usar("LLAVE"), comando);
        assertTrue(textoDeConsola().contains("Mochila: [LLAVE]"));
    }

    @Test
    void usarSinElegirObjetoVuelveAPedirLaTecla() {
        TecladoPorConsola teclado = tecladoCon("u\n\nq\n");
        Mochila mochila = new Mochila();
        mochila.agregar(new Llave());

        assertEquals(Comando.salir(), teclado.leerComando(mochila));
    }

    @Test
    void noSePuedeLeerSinMochila() {
        TecladoPorConsola teclado = tecladoCon("q\n");

        assertThrows(IllegalArgumentException.class, () -> teclado.leerComando(null));
    }
}
