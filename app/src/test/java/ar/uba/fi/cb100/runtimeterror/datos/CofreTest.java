package ar.uba.fi.cb100.runtimeterror.datos;

import java.lang.reflect.Proxy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CofreTest {

    @Test
    void conservaElContenidoSinNecesitarUnaPosicion() {
        ContenidoEspia contenido = new ContenidoEspia();

        Cofre cofre = new Cofre(contenido);

        assertSame(contenido, cofre.getContenido());
    }

    @Test
    void abrirDelegaUnaVezEnElContenidoConElMismoContexto() {
        ContenidoEspia contenido = new ContenidoEspia();
        Cofre cofre = new Cofre(contenido);
        ContextoDeJuego contexto = contextoSinComportamiento();

        cofre.abrir(contexto);

        assertEquals(1, contenido.aplicaciones);
        assertSame(contexto, contenido.ultimoContexto);
    }

    @Test
    void rechazaContenidoNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Cofre(null));
    }

    private ContextoDeJuego contextoSinComportamiento() {
        return (ContextoDeJuego) Proxy.newProxyInstance(
                ContextoDeJuego.class.getClassLoader(),
                new Class<?>[]{ContextoDeJuego.class},
                (proxy, metodo, argumentos) -> null);
    }

    private static class ContenidoEspia implements Aplicable {
        private int aplicaciones;
        private ContextoDeJuego ultimoContexto;

        @Override
        public void aplicar(ContextoDeJuego contexto) {
            aplicaciones++;
            ultimoContexto = contexto;
        }

        @Override
        public String tipo() {
            return "CONTENIDO_DE_PRUEBA";
        }
    }
}
