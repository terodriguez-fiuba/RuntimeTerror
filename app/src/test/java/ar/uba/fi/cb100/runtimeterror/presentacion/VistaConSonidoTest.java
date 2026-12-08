package ar.uba.fi.cb100.runtimeterror.presentacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.runtimeterror.commons.datos.Posicion;
import ar.uba.fi.cb100.runtimeterror.datos.Comando;
import ar.uba.fi.cb100.runtimeterror.datos.Dificultad;
import ar.uba.fi.cb100.runtimeterror.datos.EntradaDeRanking;
import ar.uba.fi.cb100.runtimeterror.datos.Heroe;
import ar.uba.fi.cb100.runtimeterror.datos.Mazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Mochila;
import ar.uba.fi.cb100.runtimeterror.datos.PartidaDeMazmorra;
import ar.uba.fi.cb100.runtimeterror.datos.Piso;
import ar.uba.fi.cb100.runtimeterror.datos.Plano;
import ar.uba.fi.cb100.runtimeterror.datos.Puntaje;
import ar.uba.fi.cb100.runtimeterror.datos.Ubicacion;

class VistaConSonidoTest {

    /**
     * Anota qué sonidos se pidieron, en orden, sin reproducir nada. La música va
     * en otra lista, así los tests de los efectos no la tienen que nombrar.
     */
    private static class SonidosAnotados extends SonidosDelJuego {
        private final List<String> sonaron = new ArrayList<>();
        private final List<String> musica = new ArrayList<>();

        SonidosAnotados() {
            super(false);
        }

        @Override
        public void musica(Dificultad dificultad) {
            musica.add(dificultad.name());
        }

        @Override
        public void pararMusica() {
            musica.add("parar");
        }

        @Override
        public void paso() {
            sonaron.add("paso");
        }

        @Override
        public void cofre() {
            sonaron.add("cofre");
        }

        @Override
        public void golpe() {
            sonaron.add("golpe");
        }

        @Override
        public void ganar() {
            sonaron.add("ganar");
        }

        @Override
        public void perder() {
            sonaron.add("perder");
        }
    }

    /** Una vista que solo cuenta cuántas veces le llegó cada llamado. */
    private static class VistaQueCuenta implements Vista {
        private int mostradas = 0;
        private int finales = 0;

        @Override
        public void mostrar(PartidaDeMazmorra partida) {
            mostradas++;
        }

        @Override
        public Comando leerComando(PartidaDeMazmorra partida) {
            return Comando.esperar();
        }

        @Override
        public void mostrarFin(Puntaje puntaje, List<EntradaDeRanking> top10) {
            finales++;
        }
    }

    private final SonidosAnotados sonidos = new SonidosAnotados();
    private final VistaQueCuenta vistaDeVerdad = new VistaQueCuenta();
    private final VistaConSonido vista = new VistaConSonido(vistaDeVerdad, sonidos);

    private static PartidaDeMazmorra partidaNueva() {
        return partidaNueva(Dificultad.FACIL);
    }

    private static PartidaDeMazmorra partidaNueva(Dificultad dificultad) {
        Plano plano = new Plano(3, 3, 0, 0, new Posicion(1, 1));
        for (int fila = 1; fila <= 3; fila++) {
            for (int columna = 1; columna <= 3; columna++) {
                plano.poner(new Posicion(fila, columna), new Piso(1));
            }
        }
        Mazmorra mazmorra = new Mazmorra(new Plano[][]{{plano}}, new Ubicacion(0, 0, new Posicion(3, 3)));
        return PartidaDeMazmorra.nueva(new Heroe("Dan", 100), dificultad, mazmorra,
                new Ubicacion(0, 0, new Posicion(2, 2)), new Mochila(), new Random(42));
    }

    @Test
    void laPrimeraVezQueSeMuestraUnaPartidaNoSuenaNada() {
        PartidaDeMazmorra partida = partidaNueva();
        partida.contarMovimiento();

        vista.mostrar(partida);

        assertEquals(List.of(), sonidos.sonaron);
    }

    @Test
    void unMovimientoSuenaComoPaso() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.contarMovimiento();
        vista.mostrar(partida);

        assertEquals(List.of("paso"), sonidos.sonaron);
    }

    @Test
    void esperarNoSuenaNada() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.avanzarPaso();
        vista.mostrar(partida);

        assertEquals(List.of(), sonidos.sonaron);
    }

    @Test
    void abrirUnCofreSuenaJuntoConElPaso() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.contarMovimiento();
        partida.sumarCofreAbierto();
        vista.mostrar(partida);

        assertEquals(List.of("paso", "cofre"), sonidos.sonaron);
    }

    @Test
    void perderLaEnergiaDeUnGolpeSuenaComoGolpe() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.heroe().recibirGolpe(VistaConSonido.ENERGIA_DE_UN_GOLPE);
        vista.mostrar(partida);

        assertEquals(List.of("golpe"), sonidos.sonaron);
    }

    @Test
    void perderMenosQueUnGolpeNoSuenaComoGolpe() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.heroe().gastarEnergia(8);
        vista.mostrar(partida);

        assertEquals(List.of(), sonidos.sonaron);
    }

    @Test
    void llegarALaSalidaSuenaSoloComoGanar() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.contarMovimiento();
        partida.ganar();
        partida.finalizarConGanador(partida.heroe());
        vista.mostrar(partida);

        assertEquals(List.of("ganar"), sonidos.sonaron);
    }

    @Test
    void quedarseSinEnergiaSuenaComoPerder() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.heroe().recibirGolpe(100);
        partida.finalizarPerdida();
        vista.mostrar(partida);

        assertEquals(List.of("perder"), sonidos.sonaron);
    }

    @Test
    void elFinalSuenaUnaSolaVez() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);
        partida.finalizarPerdida();

        vista.mostrar(partida);
        vista.mostrar(partida);

        assertEquals(List.of("perder"), sonidos.sonaron);
    }

    @Test
    void conUnaPartidaNuevaNoComparaConLaAnterior() {
        PartidaDeMazmorra primera = partidaNueva();
        primera.contarMovimiento();
        primera.contarMovimiento();
        vista.mostrar(primera);

        PartidaDeMazmorra segunda = partidaNueva();
        segunda.contarMovimiento();
        vista.mostrar(segunda);

        assertEquals(List.of(), sonidos.sonaron);
    }

    @Test
    void lePasaCadaLlamadoALaOtraVista() {
        PartidaDeMazmorra partida = partidaNueva();

        vista.mostrar(partida);
        Comando comando = vista.leerComando(partida);
        vista.mostrarFin(new Puntaje(0, 100, 0), List.of());

        assertEquals(1, vistaDeVerdad.mostradas);
        assertSame(Comando.esperar().tipo(), comando.tipo());
        assertEquals(1, vistaDeVerdad.finales);
    }

    @Test
    void noSeCreaSinVistaNiSinSonidos() {
        assertThrows(IllegalArgumentException.class, () -> new VistaConSonido(null, sonidos));
        assertThrows(IllegalArgumentException.class, () -> new VistaConSonido(vistaDeVerdad, null));
    }

    @Test
    void unaPartidaNuevaPoneLaMusicaDeSuDificultad() {
        vista.mostrar(partidaNueva(Dificultad.MEDIO));

        assertEquals(List.of("MEDIO"), sonidos.musica);
    }

    @Test
    void conLaMismaPartidaLaMusicaSigueSinVolverAEmpezar() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.contarMovimiento();
        vista.mostrar(partida);

        assertEquals(List.of("FACIL"), sonidos.musica);
    }

    @Test
    void elSiguienteNivelPoneSuPropiaMusica() {
        vista.mostrar(partidaNueva(Dificultad.FACIL));
        vista.mostrar(partidaNueva(Dificultad.DIFICIL));

        assertEquals(List.of("FACIL", "DIFICIL"), sonidos.musica);
    }

    @Test
    void alTerminarLaPartidaSeCortaLaMusica() {
        PartidaDeMazmorra partida = partidaNueva();
        vista.mostrar(partida);

        partida.finalizarPerdida();
        vista.mostrar(partida);

        assertEquals(List.of("FACIL", "parar"), sonidos.musica);
    }

    @Test
    void noSeMuestraUnaPartidaNula() {
        assertThrows(IllegalArgumentException.class, () -> vista.mostrar(null));
    }
}
