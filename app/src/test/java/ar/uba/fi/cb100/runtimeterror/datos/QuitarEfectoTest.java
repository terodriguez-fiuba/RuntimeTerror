package ar.uba.fi.cb100.runtimeterror.datos;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Proxy;

import org.junit.jupiter.api.Test;


class QuitarEfectoTest {

    @Test
    void rechazaUnEfectoNull() {
        assertThrows(IllegalArgumentException.class, () -> new QuitarEfecto(null));
    }

    @Test
    void identificaLaInstanciaAunqueOtraSeaIgualPorValor() {
        Efecto efecto = new EfectoDePrueba("TEMPORAL");
        Efecto otro = new EfectoDePrueba("TEMPORAL");
        ProgramableEnLaMazmorra accion = new QuitarEfecto(efecto);

        assertEquals(efecto, otro);
        assertTrue(accion.quitaElEfecto(efecto));
        assertFalse(accion.quitaElEfecto(otro));
        assertFalse(accion.quitaElEfecto(null));
        assertEquals("QUITAR_EFECTO", accion.tipo());
    }

    @Test
    void quitaSoloLaActivacionIndicada() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto primero = new AtraviesaParedes();
        Efecto segundo = new AtraviesaParedes();
        heroe.agregarEfecto(primero);
        heroe.agregarEfecto(segundo);

        new QuitarEfecto(segundo).ejecutar(contextoConHeroe(heroe));

        assertEquals(1, heroe.getEfectos().size());
        assertSame(primero, heroe.getEfectos().getFirst());
        assertTrue(heroe.atraviesaParedes());
    }

    @Test
    void ejecutarOtraVezNoQuitaOtrosEfectos() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto agua = new AguaComoPiso(1);
        Efecto paredes = new AtraviesaParedes();
        heroe.agregarEfecto(agua);
        heroe.agregarEfecto(paredes);
        ProgramableEnLaMazmorra accion = new QuitarEfecto(agua);
        ContextoDeJuego contexto = contextoConHeroe(heroe);

        accion.ejecutar(contexto);
        accion.ejecutar(contexto);

        assertEquals(3, heroe.costoEnAgua(3));
        assertEquals(java.util.List.of(paredes), heroe.getEfectos());
    }

    @Test
    void rechazaUnContextoNull() {
        ProgramableEnLaMazmorra accion = new QuitarEfecto(new AtraviesaParedes());

        assertThrows(IllegalArgumentException.class, () -> accion.ejecutar(null));
    }

    @Test
    void laAgendaMuestraElVencimientoYEjecutaEnElPasoProgramado() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto agua = new AguaComoPiso(1);
        heroe.agregarEfecto(agua);
        AgendaDeMazmorra agenda = new AgendaDeMazmorra();
        agenda.programar(25, new QuitarEfecto(agua)); // uso en paso 5, duración 20
        ContextoDeJuego contexto = contextoConHeroe(heroe);

        assertEquals(25, agenda.pasoEnQueSeQuita(agua));
        assertEquals(0, agenda.ejecutarVencidos(24, contexto));
        assertEquals(1, heroe.costoEnAgua(3));

        assertEquals(1, agenda.ejecutarVencidos(25, contexto));
        assertEquals(3, heroe.costoEnAgua(3));
        assertNull(agenda.pasoEnQueSeQuita(agua));
        assertEquals(0, agenda.ejecutarVencidos(26, contexto));
    }

    @Test
    void dosActivacionesDelMismoTipoVencenPorSeparado() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto primero = new AtraviesaParedes();
        Efecto segundo = new AtraviesaParedes();
        heroe.agregarEfecto(primero);
        heroe.agregarEfecto(segundo);
        AgendaDeMazmorra agenda = new AgendaDeMazmorra();
        agenda.programar(8, new QuitarEfecto(segundo));
        agenda.programar(5, new QuitarEfecto(primero));
        ContextoDeJuego contexto = contextoConHeroe(heroe);

        assertEquals(5, agenda.pasoEnQueSeQuita(primero));
        assertEquals(8, agenda.pasoEnQueSeQuita(segundo));

        agenda.ejecutarVencidos(5, contexto);
        assertEquals(java.util.List.of(segundo), heroe.getEfectos());
        assertTrue(heroe.atraviesaParedes());
        assertEquals(8, agenda.pasoEnQueSeQuita(segundo));

        agenda.ejecutarVencidos(8, contexto);
        assertFalse(heroe.atraviesaParedes());
        assertTrue(agenda.estaVacia());
    }

    @Test
    void unEscudoSinEventoNoTieneVencimiento() {
        Heroe heroe = new Heroe("Manu", 100);
        Efecto escudo = new Escudo();
        heroe.agregarEfecto(escudo);
        AgendaDeMazmorra agenda = new AgendaDeMazmorra();

        assertNull(agenda.pasoEnQueSeQuita(escudo));
        agenda.ejecutarVencidos(100, contextoConHeroe(heroe));
        assertSame(escudo, heroe.getEfectos().getFirst());
    }

    // Solo se sustituye el acceso al contexto; el héroe, la agenda y los efectos son reales.
    private static ContextoDeJuego contextoConHeroe(Heroe heroe) {
        return (ContextoDeJuego) Proxy.newProxyInstance(
                ContextoDeJuego.class.getClassLoader(),
                new Class<?>[]{ContextoDeJuego.class},
                (proxy, metodo, argumentos) -> {
                    if (metodo.getName().equals("heroe")) {
                        return heroe;
                    }
                    throw new AssertionError("Acceso inesperado al contexto: " + metodo.getName());
                });
    }

    private static final class EfectoDePrueba extends Efecto {
        private final String tipo;

        EfectoDePrueba(String tipo) {
            this.tipo = tipo;
        }

        @Override
        public String tipo() {
            return tipo;
        }

        /** Iguales por valor (mismo tipo), para probar que QuitarEfecto igual distingue cuál es cuál. */
        @Override
        public boolean equals(Object otro) {
            return otro instanceof EfectoDePrueba efecto && tipo.equals(efecto.tipo);
        }

        @Override
        public int hashCode() {
            return tipo.hashCode();
        }
    }
}
