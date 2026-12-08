package ar.uba.fi.cb100.runtimeterror.datos;

import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PuntosTest {

    @Test
    void aplicarNoRealizaUnaAccionPropia() {
        ContextoDeJuego contexto = contextoQueFallaSiSeUsa();

        assertDoesNotThrow(() -> new Puntos().aplicar(contexto));
    }

    @Test
    void informaSuTipoParaPoderReconstruirlo() {
        assertEquals("PUNTOS", new Puntos().tipo());
    }

    private ContextoDeJuego contextoQueFallaSiSeUsa() {
        return (ContextoDeJuego) Proxy.newProxyInstance(
                ContextoDeJuego.class.getClassLoader(),
                new Class<?>[]{ContextoDeJuego.class},
                (proxy, metodo, argumentos) -> {
                    throw new AssertionError("Puntos no debe usar el contexto");
                });
    }
}
