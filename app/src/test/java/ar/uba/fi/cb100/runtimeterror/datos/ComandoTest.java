package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Direccion;
import org.junit.jupiter.api.Test;

class ComandoTest {

    @Test
    void moverGuardaLaDireccionYNoTieneObjeto() {
        Comando comando = Comando.mover(Direccion.ARRIBA);

        assertEquals(TipoComando.MOVER, comando.tipo());
        assertEquals(Direccion.ARRIBA, comando.direccion());
        assertNull(comando.idObjeto());
    }

    @Test
    void usarGuardaElObjetoYNoTieneDireccion() {
        Comando comando = Comando.usar("llave");

        assertEquals(TipoComando.USAR, comando.tipo());
        assertEquals("llave", comando.idObjeto());
        assertNull(comando.direccion());
    }

    @Test
    void losComandosSinDatosNoTienenDireccionNiObjeto() {
        assertEquals(new Comando(TipoComando.ESPERAR, null, null), Comando.esperar());
        assertEquals(new Comando(TipoComando.GUARDAR, null, null), Comando.guardar());
        assertEquals(new Comando(TipoComando.SALIR, null, null), Comando.salir());
    }

    @Test
    void rechazaTipoNull() {
        assertThrows(IllegalArgumentException.class, () -> new Comando(null, null, null));
    }

    @Test
    void moverSinDireccionEsInvalido() {
        assertThrows(IllegalArgumentException.class, () -> Comando.mover(null));
    }

    @Test
    void usarSinObjetoOConObjetoVacioEsInvalido() {
        assertThrows(IllegalArgumentException.class, () -> Comando.usar(null));
        assertThrows(IllegalArgumentException.class, () -> Comando.usar("  "));
    }

    @Test
    void rechazaDatosQueNoCorrespondenAlTipo() {
        assertThrows(IllegalArgumentException.class,
                () -> new Comando(TipoComando.ESPERAR, Direccion.ABAJO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new Comando(TipoComando.MOVER, Direccion.ABAJO, "llave"));
        assertThrows(IllegalArgumentException.class,
                () -> new Comando(TipoComando.USAR, Direccion.ABAJO, "llave"));
    }
}
